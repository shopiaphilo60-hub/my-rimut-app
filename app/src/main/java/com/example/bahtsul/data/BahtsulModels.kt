package com.example.bahtsul.data

import androidx.annotation.Keep
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest

/**
 * Normalizes Arabic text by removing tashkeel/harakat, tatweel, and unifying
 * hamza/alif/ya variants so searches match both berharakat and gundul queries.
 */
fun normalizeArabic(input: String): String {
    if (input.isBlank()) return ""
    return input
        // Remove tashkeel / harakat / Quranic annotation marks
        .replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
        // Normalize alif variants
        .replace(Regex("[\\u0622\\u0623\\u0625\\u0671]"), "\u0627")
        // Normalize ya / alif maqsurah
        .replace('\u0649', '\u064A')
        // Normalize ta marbuta to ha for forgiving search
        .replace('\u0629', '\u0647')
        // Normalize hamza seats
        .replace('\u0624', '\u0648')
        .replace('\u0626', '\u064A')
        // Collapse whitespace
        .replace(Regex("\\s+"), " ")
        .trim()
        .lowercase()
}

fun sha256Short(raw: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }.take(32)
}

enum class MazhabOption(val code: String, val label: String, val arabicLabel: String) {
    SYAFIYYAH("SYAFIYYAH", "Syafi'iyah", "الشافعية"),
    HANAFIYAH("HANAFIYAH", "Hanafiyah", "الحنفية"),
    MALIKIYAH("MALIKIYAH", "Malikiyah", "المالكية"),
    HANABILAH("HANABILAH", "Hanabilah", "الحنابلة"),
    LINTAS_MAZHAB("LINTAS_MAZHAB", "Lintas Mazhab", "مقارنة المذاهب"),
    UMUM("UMUM", "Umum / Alat", "عام");

    companion object {
        val fourMazhab = listOf(SYAFIYYAH, HANAFIYAH, MALIKIYAH, HANABILAH)
        fun fromCode(code: String): MazhabOption =
            entries.firstOrNull { it.code == code } ?: SYAFIYYAH
    }
}

enum class KitabSourceStatus(val code: String, val label: String, val isAiReadable: Boolean) {
    METADATA_ONLY("METADATA_ONLY", "Metadata Katalog", false),
    SOURCE_LINKED("SOURCE_LINKED", "Tautan Sumber Tersedia", false),
    OCR_PENDING("OCR_PENDING", "Menunggu OCR / Teks", false),
    TEXT_IMPORTED("TEXT_IMPORTED", "Teks Diimpor", true),
    VERIFIED_INDEXED("VERIFIED_INDEXED", "Terverifikasi & Terindeks AI", true);

    companion object {
        fun fromCode(code: String): KitabSourceStatus =
            entries.firstOrNull { it.code == code } ?: METADATA_ONLY
    }
}

enum class DecisionStatus(val step: Int, val code: String, val label: String, val requiresRatifier: Boolean = false) {
    DRAFT(1, "DRAFT", "Draft"),
    VERIFIKASI_MASALAH(2, "VERIFIKASI_MASALAH", "Verifikasi Masalah"),
    KAJIAN_KITAB(3, "KAJIAN_KITAB", "Kajian Kitab"),
    MUSYAWARAH(4, "MUSYAWARAH", "Musyawarah"),
    PERUMUSAN_AWAL(5, "PERUMUSAN_AWAL", "Perumusan Awal"),
    TINJAUAN_PERUMUS(6, "TINJAUAN_PERUMUS", "Tinjauan Perumus"),
    TINJAUAN_MUSHOHIH(7, "TINJAUAN_MUSHOHIH", "Tinjauan Mushohih"),
    KOREKSI(8, "KOREKSI", "Koreksi & Arahan"),
    MENUNGGU_PENGESAHAN(9, "MENUNGGU_PENGESAHAN", "Menunggu Pengesahan"),
    REVISI(10, "REVISI", "Perlu Revisi"),
    DITOLAK(11, "DITOLAK", "Ditolak", requiresRatifier = true),
    DISAHKAN(12, "DISAHKAN", "Disahkan Resmi", requiresRatifier = true),
    DIARSIPKAN(13, "DIARSIPKAN", "Diarsipkan", requiresRatifier = true);

    companion object {
        fun fromCode(code: String): DecisionStatus =
            entries.firstOrNull { it.code == code } ?: DRAFT
    }
}

enum class BahtsulMenu(val label: String, val shortLabel: String) {
    DASHBOARD("Dashboard Bahtsul Masail", "Ringkasan"),
    ROOM_3D("Ruang Musyawarah 3D", "Ruang 3D"),
    TANYA_AI("Tanya AI Bahtsul Masail", "Tanya AI"),
    TANYA_SATU_KITAB("Tanya Satu Kitab", "Satu Kitab"),
    CARI_IBARAT("Pencarian Ibarat Kitab", "Ibarat"),
    EMPAT_MAZHAB("Kajian Empat Mazhab", "4 Mazhab"),
    PERPUSTAKAAN("Perpustakaan Kitab Kuning", "Pustaka"),
    FORUM("Forum Musyawarah", "Forum"),
    PENGAJUAN("Pengajuan Masalah", "Masalah"),
    KEPUTUSAN("Perumusan Keputusan", "Keputusan"),
    ARSIP("Arsip & Laporan", "Arsip"),
    PENGATURAN_AI("Pengaturan AI & Pustaka", "Pengaturan")
}

object BahtsulFanIlmu {
    val all: List<String> = listOf(
        "Fiqh",
        "Ushul Fiqh",
        "Qawaid Fiqhiyyah",
        "Tafsir",
        "Ulumul Qur'an",
        "Hadis",
        "Ulumul Hadis",
        "Akidah / Tauhid",
        "Tasawuf",
        "Akhlak",
        "Nahwu",
        "Sharaf",
        "Balaghah",
        "Mantiq",
        "Tarikh / Siroh"
    )
}

object BahtsulAccessPolicy {
    fun canAccess(role: UserRole, profile: CloudUserProfile?): Boolean {
        if (profile != null && profile.status != "APPROVED") return false
        return when (role) {
            UserRole.SUPER_ADMIN,
            UserRole.ADMIN,
            UserRole.PIMPINAN,
            UserRole.USTAZ,
            UserRole.ALUMNI -> true
            UserRole.WALI_SANTRI -> profile?.isAlsoAlumni == true || profile?.isAlsoUstaz == true
            UserRole.JAMAAH -> profile?.isAlsoUstaz == true
            else -> false
        }
    }

    fun canManageLibrary(role: UserRole): Boolean =
        role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN

    fun canProposeReference(role: UserRole, profile: CloudUserProfile?): Boolean =
        canManageLibrary(role) || role == UserRole.USTAZ || profile?.isAlsoUstaz == true

    fun canCreateSessionOrDraft(role: UserRole, profile: CloudUserProfile?): Boolean =
        role in setOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.PIMPINAN, UserRole.USTAZ) ||
            profile?.isAlsoUstaz == true

    fun canRatifyDecision(role: UserRole): Boolean =
        role == UserRole.SUPER_ADMIN || role == UserRole.PIMPINAN

    fun canManageAiSettings(role: UserRole): Boolean =
        role == UserRole.SUPER_ADMIN

    fun effectiveRoleLabel(role: UserRole, profile: CloudUserProfile?): String {
        return when {
            role == UserRole.WALI_SANTRI && profile?.isAlsoUstaz == true -> "Wali Santri (Akses Ustaz)"
            role == UserRole.WALI_SANTRI && profile?.isAlsoAlumni == true -> "Wali Santri (Akses Alumni)"
            role == UserRole.JAMAAH && profile?.isAlsoUstaz == true -> "Jama'ah (Akses Ustaz)"
            else -> role.label
        }
    }
}

@Keep
@IgnoreExtraProperties
data class KitabEntry(
    @DocumentId val id: String = "",
    val titleLatin: String = "",
    val titleArabic: String = "",
    val authorName: String = "",
    val fanIlmu: String = "Fiqh",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val publisher: String = "",
    val edition: String = "",
    val totalVolumes: Int = 1,
    val sourceUrl: String = "",
    val sourceStatus: String = KitabSourceStatus.METADATA_ONLY.code,
    val chunkCount: Int = 0,
    val checksumHash: String = "",
    val notes: String = "",
    val addedByUid: String = "",
    val addedByName: String = "",
    val verifiedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KitabChunk(
    @DocumentId val id: String = "",
    val kitabId: String = "",
    val kitabTitle: String = "",
    val authorName: String = "",
    val fanIlmu: String = "Fiqh",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val edition: String = "",
    val volume: String = "1",
    val page: String = "1",
    val chapter: String = "",
    val arabicText: String = "",
    val arabicNormalized: String = "",
    val translationId: String = "",
    val contextBefore: String = "",
    val contextAfter: String = "",
    val isVerified: Boolean = false,
    val verifiedByName: String = "",
    val uploadedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IngestionJob(
    @DocumentId val id: String = "",
    val jobType: String = "BATCH_CSV",
    val status: String = "COMPLETED",
    val totalItems: Int = 0,
    val succeededItems: Int = 0,
    val skippedDuplicates: Int = 0,
    val failedItems: Int = 0,
    val summary: String = "",
    val createdByName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulProblem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val fanIlmu: String = "Fiqh",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val urgency: String = "Sedang",
    val status: String = "BARU",
    val initialReference: String = "",
    val submittedByUid: String = "",
    val submittedByName: String = "",
    val submittedByRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulSeat(
    val uid: String = "",
    val name: String = "",
    val roleLabel: String = "Peserta",
    val seatCode: String = "P1",
    val avatarColorHex: String = "#146C51"
)

@Keep
@IgnoreExtraProperties
data class BahtsulSession(
    @DocumentId val id: String = "",
    val title: String = "",
    val problemId: String = "",
    val problemTitle: String = "",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val scheduleLabel: String = "",
    val status: String = "TERJADWAL",
    val activeSpeakerUid: String = "",
    val activeSpeakerName: String = "",
    val participantSeats: List<Map<String, String>> = emptyList(),
    val hostName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulMessage(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val problemId: String = "",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val messageType: String = "PENDAPAT", // MASALAH, PENDAPAT, IBARAT, SANGGAHAN, KLARIFIKASI
    val content: String = "",
    val linkedChunkId: String = "",
    val linkedCitation: String = "",
    val linkedArabicQuote: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulDecision(
    @DocumentId val id: String = "",
    val documentNumber: String = "",
    val title: String = "",
    val problemId: String = "",
    val problemSummary: String = "",
    val mazhab: String = MazhabOption.SYAFIYYAH.code,
    val status: String = DecisionStatus.DRAFT.code,
    val conclusionText: String = "",
    val ibaratReferences: String = "",
    val discussionNotes: String = "",
    val pimpinanDirection: String = "",
    val ratifiedByUid: String = "",
    val ratifiedByName: String = "",
    val ratifiedAtLabel: String = "",
    val updatedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulAiSettings(
    @DocumentId val id: String = "global",
    val dailyGlobalLimit: Int = 100,
    val dailyPerUserLimit: Int = 15,
    val paidModeEnabled: Boolean = false,
    val primaryModel: String = "gemini-4-hydrogen",
    val fallbackModel: String = "gemini-3.5-flash-lite",
    val paidApprovalNote: String = "Mode gratis aktif (tidak ada fallback otomatis ke layanan berbayar).",
    val updatedByName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BahtsulAiUsageLog(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val userRole: String = "",
    val mode: String = "TANYA_AI",
    val modelUsed: String = "",
    val retrievedChunks: Int = 0,
    val status: String = "SUCCESS",
    val createdAtLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class Structured11PartAnswer(
    val modeLabel: String,
    val problemSummary: String,           // 1. Ringkasan Permasalahan
    val classificationAndMazhab: String,  // 2. Klasifikasi Fan Ilmu & Mazhab
    val primaryArabicQuotes: List<String>,// 3. Kutipan Ibarat Arab Asli (dari sumber)
    val translations: List<String>,       // 4. Terjemahan Kutipan
    val exactCitations: List<String>,     // 5. Rujukan Lengkap (Kitab, Jilid, Halaman, Edisi)
    val aiExplanation: String,            // 6. Penjelasan AI (Non-Otoritatif)
    val mazhabComparison: String,         // 7. Perbandingan Pendapat Antarmazhab
    val temporaryAnalysis: String,        // 8. Analisis & Rumusan Sementara
    val pointsForDeliberation: String,    // 9. Poin Untuk Musyawarah Manusia
    val sourceLimitations: String,        // 10. Keterbatasan Sumber / Verifikasi
    val officialStatusNotice: String,     // 11. Status (Bukan Fatwa / Belum Keputusan Resmi)
    val modelUsed: String,
    val usedChunks: List<KitabChunk>
)

sealed interface AiQueryUiState {
    data object Idle : AiQueryUiState
    data object CheckingQuota : AiQueryUiState
    data object RetrievingSources : AiQueryUiState
    data object Generating : AiQueryUiState
    data class QuotaExhausted(val message: String) : AiQueryUiState
    data class NoSourceFound(val message: String, val searchedScope: String) : AiQueryUiState
    data class Success(val answer: Structured11PartAnswer) : AiQueryUiState
    data class Error(val message: String) : AiQueryUiState
}

enum class RoomViewMode(val label: String) {
    VIRTUAL_3D("3D Virtual"),
    FALLBACK_2D("2D Ringan")
}
