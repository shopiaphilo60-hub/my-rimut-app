package com.example.bahtsul.ai

import android.util.Log
import com.example.bahtsul.data.KitabChunk
import com.example.bahtsul.data.Structured11PartAnswer
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "BahtsulAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val SYSTEM_INSTRUCTION_TEXT = """
Anda adalah asisten riset ilmiah untuk modul MY RIMUT BAHTSUL MASAIL AI 3D berlandaskan Ahlussunnah wal Jama'ah.
ATURAN KEJUJURAN MUTLAK (WAJIB DIPATUHI):
1. Anda HANYA boleh mengutip ibarat Arab, terjemahan, nama kitab, jilid, halaman, dan edisi yang BENAR-BENAR ada di dalam blok SUMBER_TERSEDIA pada prompt.
2. DILARANG KERAS mengarang teks Arab, nomor halaman, jilid, nama pengarang, fatwa, atau referensi di luar SUMBER_TERSEDIA.
3. Pisahkan dengan tegas antara: kutipan ibarat asli, terjemahan, penjelasan AI, analisis sementara, dan hal yang harus dimusyawarahkan manusia.
4. Anda BUKAN ulama, BUKAN mufti, dan BUKAN pemutus hukum resmi. Setiap keluaran wajib menegaskan status "ANALISIS AWAL AI — BUKAN KEPUTUSAN RESMI / FATWA".
5. Jawab dalam Bahasa Indonesia yang ilmiah, santun, sistematis, dan sesuai tradisi pesantren.
"""

/**
 * Firebase AI Logic RAG service for Bahtsul Masail.
 * Uses ZERO client-side API keys (attested via App Check).
 * Strictly enforces grounding against retrieved Firestore chunks and 11-part structured JSON.
 */
class BahtsulAiService {

    private val elevenPartSchema = Schema.obj(
        properties = mapOf(
            "problemSummary" to Schema.string("1. Ringkasan permasalahan yang diajukan"),
            "classificationAndMazhab" to Schema.string("2. Klasifikasi fan ilmu dan fokus mazhab"),
            "primaryArabicQuotes" to Schema.array(
                Schema.string(),
                "3. Kutipan ibarat Arab asli PERSIS dari SUMBER_TERSEDIA (jangan mengarang)"
            ),
            "translations" to Schema.array(
                Schema.string(),
                "4. Terjemahan akurat Bahasa Indonesia untuk setiap kutipan"
            ),
            "exactCitations" to Schema.array(
                Schema.string(),
                "5. Rujukan lengkap: Judul Kitab, Pengarang, Jilid, Halaman, Edisi dari SUMBER_TERSEDIA"
            ),
            "aiExplanation" to Schema.string("6. Penjelasan AI atas ibarat yang ditemukan"),
            "mazhabComparison" to Schema.string("7. Perbandingan antarmazhab jika tersedia pada sumber"),
            "temporaryAnalysis" to Schema.string("8. Analisis & rumusan sementara (bukan keputusan final)"),
            "pointsForDeliberation" to Schema.string("9. Poin kritis untuk dimusyawarahkan Mushohih, Perumus, & Pimpinan"),
            "sourceLimitations" to Schema.string("10. Keterbatasan sumber & status verifikasi kitab yang dipakai"),
            "officialStatusNotice" to Schema.string("11. Pernyataan status tegas bahwa hasil ini analisis AI dan bukan keputusan resmi")
        )
    )

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = elevenPartSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = content { text(SYSTEM_INSTRUCTION_TEXT) }
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content { text(SYSTEM_INSTRUCTION_TEXT) }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun runWithFallback(
        block: suspend (GenerativeModel, String) -> String
    ): Pair<String, String> {
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel, "gemini-4-hydrogen") }
            return text to "gemini-4-hydrogen"
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }
        val text = withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, "gemini-3.5-flash-lite") }
        return text to "gemini-3.5-flash-lite"
    }

    /**
     * Generates a strictly grounded 11-part structured answer using only the retrieved [chunks].
     * Caller must verify quota and non-empty [chunks] before invoking.
     */
    suspend fun analyzeWithSources(
        question: String,
        modeLabel: String,
        mazhabFocus: String,
        chunks: List<KitabChunk>
    ): Structured11PartAnswer {
        require(chunks.isNotEmpty()) { "Tidak ada sumber terindeks untuk dianalisis." }

        val formattedSources = chunks.take(6).mapIndexed { index, c ->
            """
            [SUMBER #${index + 1}]
            Judul Kitab: ${c.kitabTitle}
            Pengarang: ${c.authorName.ifBlank { "Tidak tercatat" }}
            Fan Ilmu: ${c.fanIlmu} | Mazhab: ${c.mazhab}
            Edisi: ${c.edition.ifBlank { "Tidak tercatat" }} | Jilid: ${c.volume} | Halaman: ${c.page}
            Bab/Fasal: ${c.chapter.ifBlank { "-" }}
            Status Verifikasi: ${if (c.isVerified) "Terverifikasi (${c.verifiedByName.ifBlank { "Admin" }})" else "Teks diimpor (menunggu verifikasi admin)"}
            Teks Arab:
            ${c.arabicText}
            Terjemahan Tersedia:
            ${c.translationId.ifBlank { "(Belum tersedia terjemahan tersimpan — terjemahkan setia dari teks Arab di atas)" }}
            """.trimIndent()
        }.joinToString("\n\n")

        val prompt = """
        MODE KAJIAN: $modeLabel
        FOKUS MAZHAB: $mazhabFocus
        PERTANYAAN / PERMASALAHAN:
        ${question.trim()}

        SUMBER_TERSEDIA:
        $formattedSources

        Instruksi: Susun jawaban terstruktur JSON lengkap 11 bagian hanya berdasarkan SUMBER_TERSEDIA di atas.
        Bila sebagian aspek pertanyaan tidak tercakup dalam SUMBER_TERSEDIA, nyatakan secara eksplisit pada bagian sourceLimitations.
        """.trimIndent()

        val (jsonString, modelUsed) = runWithFallback { model, _ ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model AI mengembalikan respons kosong.")
        }

        val json = JSONObject(jsonString)
        fun readStringList(key: String): List<String> {
            val arr = json.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        }

        return Structured11PartAnswer(
            modeLabel = modeLabel,
            problemSummary = json.optString("problemSummary").ifBlank { question.trim() },
            classificationAndMazhab = json.optString("classificationAndMazhab").ifBlank { mazhabFocus },
            primaryArabicQuotes = readStringList("primaryArabicQuotes"),
            translations = readStringList("translations"),
            exactCitations = readStringList("exactCitations"),
            aiExplanation = json.optString("aiExplanation"),
            mazhabComparison = json.optString("mazhabComparison"),
            temporaryAnalysis = json.optString("temporaryAnalysis"),
            pointsForDeliberation = json.optString("pointsForDeliberation"),
            sourceLimitations = json.optString("sourceLimitations"),
            officialStatusNotice = json.optString("officialStatusNotice")
                .ifBlank { "Analisis Awal AI — Bukan Fatwa dan Bukan Keputusan Resmi Pesantren." },
            modelUsed = modelUsed,
            usedChunks = chunks.take(6)
        )
    }
}
