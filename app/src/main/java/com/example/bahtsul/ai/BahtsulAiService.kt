package com.example.bahtsul.ai

import android.util.Log
import com.example.bahtsul.data.FourMadzhabAnswer
import com.example.bahtsul.data.KitabChunk
import com.example.bahtsul.data.MadzhabAnswer
import com.example.bahtsul.data.MazhabOption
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

    private fun madzhabSubSchema(label: String) = Schema.obj(
        description = "Pandangan resmi $label (isi lengkap jika termasuk dalam MAZHAB_DIPILIH; jika tidak dipilih, isi string kosong dan array kosong)",
        properties = mapOf(
            "hukum" to Schema.string("Kesimpulan hukum / pendapat utama dalam $label"),
            "penjelasan" to Schema.string("Uraian singkat, syarat/qayyid, dan dalil pokok dalam $label"),
            "ibaroh" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "arabicText" to Schema.string("Kutipan ibaroh Arab GUNDUL tanpa harakat/tashkeel dari kitab rujukan $label"),
                        "translationId" to Schema.string("Terjemahan Bahasa Indonesia yang akurat dari ibaroh tersebut"),
                        "kitabSource" to Schema.string("Nama kitab rujukan (cantumkan jilid/halaman HANYA jika ada di SUMBER_TERVERIFIKASI)")
                    )
                ),
                "Minimal 1 kutipan ibaroh kitab (teks Arab gundul + terjemahan + nama kitab) jika $label termasuk MAZHAB_DIPILIH"
            ),
            "referensi" to Schema.array(
                Schema.string(),
                "Nama kitab mu'tabarah rujukan pendukung $label (JANGAN mengarang nomor halaman/jilid bila tidak ada di SUMBER_TERVERIFIKASI)"
            )
        )
    )

    private val fourMadzhabSchema = Schema.obj(
        properties = mapOf(
            "problemSummary" to Schema.string("Ringkasan singkat permasalahan yang ditanyakan"),
            "fanIlmu" to Schema.string("Fan ilmu utama (mis. Fiqh, Ushul Fiqh, Akidah / Tauhid, Tasawuf & Akhlak)"),
            "syafiiyah" to madzhabSubSchema("Mazhab Syafi'iyah"),
            "hanafiyah" to madzhabSubSchema("Mazhab Hanafiyah"),
            "malikiyah" to madzhabSubSchema("Mazhab Malikiyah"),
            "hanabilah" to madzhabSubSchema("Mazhab Hanabilah"),
            "perbandingan" to Schema.string("Perbandingan titik temu dan perbedaan (ikhtilaf) antar mazhab yang dipilih (kosongkan jika hanya 1 mazhab dipilih)"),
            "poinMusyawarah" to Schema.string("Catatan penting / hal yang perlu ditashih lebih lanjut ke mushohih atau kiai"),
            "sourceStatusNote" to Schema.string("Keterangan jujur sumber jawaban, status ibaroh (terverifikasi vs wajib tashih), dan penegasan bukan fatwa resmi")
        )
    )

    private val fourMadzhabSystemInstruction = """
        Anda adalah asisten kajian perbandingan mazhab (Syafi'iyah, Hanafiyah, Malikiyah, Hanabilah) untuk aplikasi pesantren MY RIMUT berlandaskan Ahlussunnah wal Jama'ah.
        ATURAN WAJIB & KEJUJURAN:
        1. Jawab HANYA mazhab yang tercantum pada blok MAZHAB_DIPILIH (untuk mazhab yang tidak dipilih, isi string kosong "" dan array kosong []).
        2. Untuk SETIAP mazhab yang dipilih, Anda WAJIB menyertakan minimal 1 item dalam array `ibaroh` — JANGAN hanya menyebutkan judul kitab! Setiap `ibaroh` berisi:
           - `arabicText`: teks Arab GUNDUL (TANPA harakat/fathah/kasrah/dhammah/sukun/tasydid) dari kitab mu'tabarah terkait.
           - `translationId`: terjemahan akurat dalam Bahasa Indonesia.
           - `kitabSource`: nama kitab rujukan (tulis jilid/halaman HANYA bila tersedia di SUMBER_TERVERIFIKASI; DILARANG mengarang nomor halaman/jilid).
        3. Bila blok SUMBER_TERVERIFIKASI tersedia untuk mazhab tersebut, kutip persis teks darinya (tanpa harakat).
        4. Bila SUMBER_TERVERIFIKASI kosong, tuliskan ibaroh/redaksi kaidah mu'tabarah yang masyhur sesuai pengetahuan Anda untuk mazhab terkait dengan jujur sebagai "Ibaroh Referensi AI — Wajib Tashih ke kitab asli".
        5. Jangan menyederhanakan perbedaan pendapat ulama sehingga mengubah maksud aslinya.
        6. Tegaskan secara jelas bahwa hasil ini adalah "Analisis Awal AI — Bukan Fatwa Resmi, wajib ditashih ke kitab asli & mushohih".
        7. Gunakan Bahasa Indonesia yang jernih, santun, dan ilmiah khas pesantren.
    """.trimIndent()

    private val primary4MadzhabModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = fourMadzhabSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content { text(fourMadzhabSystemInstruction) }
        )
    }

    private val fallback4MadzhabModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = fourMadzhabSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content { text(fourMadzhabSystemInstruction) }
        )
    }

    private suspend fun run4MadzhabWithFallback(prompt: String): Pair<String, String> {
        suspend fun stream(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            return buffer.toString()
        }
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) { stream(primary4MadzhabModel) }
            return text to "gemini-4-hydrogen"
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "4-madzhab primary timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "4-madzhab primary transient error; falling back to gemini-3.5-flash-lite", e)
        }
        val text = withTimeout(FALLBACK_TIMEOUT_MS) { stream(fallback4MadzhabModel) }
        return text to "gemini-3.5-flash-lite"
    }

    /**
     * Generates a direct structured answer for the chosen Sunni madhhabs (1 to 4)
     * with bare-Arabic (gundul) ibaroh quotes, Indonesian translations, and kitab sources.
     * Prioritizes verified Firestore chunks and honestly tags AI-recalled ibaroh as Wajib Tashih.
     */
    suspend fun answerFourMadzhab(
        question: String,
        selectedMazhabs: List<MazhabOption> = MazhabOption.fourMazhab,
        verifiedChunks: List<KitabChunk>,
        availableCatalogTitles: List<String>
    ): FourMadzhabAnswer {
        val activeMazhabs = selectedMazhabs
            .filter { it in MazhabOption.fourMazhab }
            .distinct()
            .ifEmpty { MazhabOption.fourMazhab }

        val grounded = verifiedChunks.isNotEmpty()
        val verifiedTitlesLower = verifiedChunks.map { it.kitabTitle.lowercase() }
        val sourcesBlock = if (grounded) {
            verifiedChunks.take(6).mapIndexed { i, c ->
                """
                [SUMBER #${i + 1}] ${c.kitabTitle} (${c.mazhab}) Jilid ${c.volume} Hal. ${c.page}
                Teks Arab: ${com.example.bahtsul.data.stripHarakat(c.arabicText)}
                Terjemah: ${c.translationId}
                """.trimIndent()
            }.joinToString("\n\n")
        } else {
            "(Tidak ada potongan teks terverifikasi tersimpan untuk pertanyaan ini. Wajib sertakan ibaroh Arab gundul + terjemahan + nama kitab induk mu'tabarah tiap mazhab yang dipilih tanpa mengarang nomor halaman/jilid.)"
        }

        val catalogHint = if (availableCatalogTitles.isNotEmpty()) {
            "\nCONTOH KITAB TERDAFTAR DI PUSTAKA APLIKASI:\n" + availableCatalogTitles.take(20).joinToString(", ")
        } else ""

        val selectedLabels = activeMazhabs.joinToString(", ") { "${it.label} (${it.code})" }
        val prompt = """
            PERTANYAAN BAHTSUL MASAIL:
            ${question.trim()}

            MAZHAB_DIPILIH:
            $selectedLabels

            SUMBER_TERVERIFIKASI:
            $sourcesBlock
            $catalogHint

            Susun jawaban JSON terstruktur. Isi lengkap HANYA mazhab yang tercantum di MAZHAB_DIPILIH.
            Pastikan setiap mazhab yang dipilih menyertakan `ibaroh` berisi teks Arab GUNDUL (tanpa harakat), terjemahan Indonesia, dan nama kitab rujukan — jangan hanya nama kitab saja!
        """.trimIndent()

        val (jsonString, modelUsed) = run4MadzhabWithFallback(prompt)
        if (jsonString.isBlank()) {
            throw IllegalStateException("Model AI mengembalikan respons kosong.")
        }

        val json = JSONObject(jsonString)
        fun readMadzhab(key: String, opt: MazhabOption): MadzhabAnswer {
            val isRequested = opt in activeMazhabs
            if (!isRequested) {
                return MadzhabAnswer(
                    mazhabCode = opt.code,
                    mazhabLabel = opt.label,
                    arabicLabel = opt.arabicLabel,
                    hukum = "",
                    penjelasan = "",
                    referensi = emptyList(),
                    ibarohList = emptyList()
                )
            }
            val obj = json.optJSONObject(key)
            val refsArr = obj?.optJSONArray("referensi")
            val refs = if (refsArr != null) {
                (0 until refsArr.length()).mapNotNull { refsArr.optString(it).takeIf(String::isNotBlank) }
            } else emptyList()

            val ibarohArr = obj?.optJSONArray("ibaroh")
            val ibarohItems = mutableListOf<com.example.bahtsul.data.IbarohQuote>()
            if (ibarohArr != null) {
                for (idx in 0 until ibarohArr.length()) {
                    val item = ibarohArr.optJSONObject(idx) ?: continue
                    val arab = com.example.bahtsul.data.stripHarakat(item.optString("arabicText"))
                    val tr = item.optString("translationId").trim()
                    val src = item.optString("kitabSource").trim()
                    if (arab.isNotBlank() || tr.isNotBlank()) {
                        val matchesVerified = grounded && (
                            verifiedChunks.any { it.mazhab == opt.code && it.isVerified } ||
                                verifiedTitlesLower.any { vt -> vt.isNotBlank() && src.lowercase().contains(vt) }
                            )
                        ibarohItems.add(
                            com.example.bahtsul.data.IbarohQuote(
                                arabicText = arab,
                                translationId = tr,
                                kitabSource = src.ifBlank { refs.firstOrNull().orEmpty() },
                                isVerified = matchesVerified
                            )
                        )
                    }
                }
            }

            return MadzhabAnswer(
                mazhabCode = opt.code,
                mazhabLabel = opt.label,
                arabicLabel = opt.arabicLabel,
                hukum = obj?.optString("hukum").orEmpty().ifBlank { "Perlu penelaahan langsung ke kitab induk ${opt.label}." },
                penjelasan = obj?.optString("penjelasan").orEmpty(),
                referensi = refs,
                ibarohList = ibarohItems
            )
        }

        val defaultNote = if (grounded) {
            "Didukung potongan ibarat terverifikasi (${verifiedChunks.size} sumber) — tetap analisis awal AI, bukan fatwa resmi."
        } else {
            "Ibaroh Referensi AI — Wajib Tashih (belum bersumber dari potongan teks terindeks). Periksa kembali redaksi asli ke kitab & mushohih."
        }

        return FourMadzhabAnswer(
            problemSummary = json.optString("problemSummary").ifBlank { question.trim() },
            fanIlmu = json.optString("fanIlmu").ifBlank { "Fiqh" },
            syafiiyah = readMadzhab("syafiiyah", MazhabOption.SYAFIYYAH),
            hanafiyah = readMadzhab("hanafiyah", MazhabOption.HANAFIYAH),
            malikiyah = readMadzhab("malikiyah", MazhabOption.MALIKIYAH),
            hanabilah = readMadzhab("hanabilah", MazhabOption.HANABILAH),
            perbandingan = if (activeMazhabs.size > 1) json.optString("perbandingan") else "",
            poinMusyawarah = json.optString("poinMusyawarah"),
            sourceStatusNote = json.optString("sourceStatusNote").ifBlank { defaultNote },
            isGroundedInVerifiedChunks = grounded,
            modelUsed = modelUsed,
            usedChunkCitations = verifiedChunks.take(6).map { "${it.kitabTitle} Jilid ${it.volume} Hal. ${it.page}" },
            selectedMazhabCodes = activeMazhabs.map { it.code }
        )
    }
}
