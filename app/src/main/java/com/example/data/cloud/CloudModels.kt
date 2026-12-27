package com.example.data.cloud

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

const val BOOTSTRAP_SUPER_ADMIN_EMAIL = "khobarmubtada0901@gmail.com"
const val FIREBASE_PROJECT_ID = "gen-lang-client-0567440513"

object AccountStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

fun normalizePhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.startsWith("62") -> "0" + digits.removePrefix("62")
        digits.startsWith("8") && digits.length >= 9 -> "0$digits"
        else -> digits
    }.take(24)
}

fun sanitizeFirestoreId(raw: String): String {
    return raw.trim()
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        .take(120)
        .ifBlank { "item" }
}

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val googleName: String = "",
    val email: String = "",
    val phone: String = "",
    val phoneNormalized: String = "",
    val roleCode: String = "WALI_SANTRI",
    val status: String = AccountStatus.PENDING,
    val linkedSantriNis: String = "",
    val linkedSantriNames: String = "",
    val approvalNote: String = "",
    val approvedBy: String = "",
    val authProvider: String = "google.com",
    @get:com.google.firebase.firestore.PropertyName("isAlsoAlumni")
    @com.google.firebase.firestore.PropertyName("isAlsoAlumni")
    val isAlsoAlumni: Boolean = false,
    @get:com.google.firebase.firestore.PropertyName("isAlsoJamaah")
    @com.google.firebase.firestore.PropertyName("isAlsoJamaah")
    val isAlsoJamaah: Boolean = false,
    @get:com.google.firebase.firestore.PropertyName("isAlsoUstaz")
    @com.google.firebase.firestore.PropertyName("isAlsoUstaz")
    val isAlsoUstaz: Boolean = false,
    val alumniTahunLulus: String = "",
    val alumniAngkatan: String = "",
    val alumniKota: String = "",
    val jamaahMajelis: String = "",
    val jamaahTahunBergabung: String = "",
    val jamaahKota: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAlumniProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nis: String = "",
    val namaLengkap: String = "",
    val jenisKelamin: String = "L",
    val tahunMasuk: String = "",
    val tahunLulus: String = "",
    val angkatan: String = "",
    val kelasTerakhir: String = "",
    val pekerjaan: String = "",
    val instansi: String = "",
    val kotaDomisili: String = "",
    val pesanTestimoni: String = "",
    val primaryRoleCode: String = "",
    val visibility: String = "ALUMNI_NETWORK",
    val verified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudJamaahProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kodeJamaah: String = "",
    val namaLengkap: String = "",
    val jenisKelamin: String = "L",
    val kelompokMajelis: String = "Majelis Umum",
    val tahunBergabung: String = "2026",
    val pekerjaan: String = "",
    val instansi: String = "",
    val kotaDomisili: String = "",
    val pesanTestimoni: String = "",
    val statusKeaktifan: String = "Aktif",
    val primaryRoleCode: String = "",
    val visibility: String = "JAMAAH_NETWORK",
    val verified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPrayerPreferences(
    @DocumentId val id: String = "",
    val uid: String = "",
    val province: String = "Jawa Barat",
    val city: String = "Kab. Sumedang",
    val district: String = "Sumedang Utara",
    val latitude: Double = -6.8586,
    val longitude: Double = 107.9207,
    val timezoneId: String = "Asia/Jakarta",
    val calculationMethod: String = "KEMENAG",
    val asrMethod: String = "SHAFII",
    val hijriAdjustment: Int = 0,
    val hijriAutoMaghrib: Boolean = true,
    val alarmSubuh: Boolean = true,
    val alarmDzuhur: Boolean = true,
    val alarmAshar: Boolean = true,
    val alarmMaghrib: Boolean = true,
    val alarmIsya: Boolean = true,
    val reminderMinutes: Int = 10,
    val soundMode: String = "ADZAN_DEFAULT",
    val customAdzanName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SantriLookup(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val nis: String = "",
    val namaLengkap: String = "",
    val kelas: String = "",
    val kelompokKajian: String = "",
    val ustazPengampuNama: String = "",
    val waliPhoneNormalized: String = "",
    val status: String = "Aktif",
    val waliUids: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUstazProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kodeUstaz: String = "",
    val namaLengkap: String = "",
    val jenisKelamin: String = "L",
    val noHp: String = "",
    val email: String = "",
    val alamat: String = "",
    val keahlian: String = "",
    val kelompokKajian: String = "",
    @get:com.google.firebase.firestore.PropertyName("isActive")
    @com.google.firebase.firestore.PropertyName("isActive")
    val isActive: Boolean = true,
    val visibility: String = "PESANTREN_STAFF",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WaliPhoneIndex(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val phoneNormalized: String = "",
    val santriNisList: List<String> = emptyList(),
    val santriNamesList: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "",
    val modul: String = "",
    val aksi: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppMetaConfig(
    @DocumentId val id: String = "",
    val developerEmail: String = BOOTSTRAP_SUPER_ADMIN_EMAIL,
    val projectId: String = FIREBASE_PROJECT_ID,
    val databaseId: String = "",
    val appName: String = "MY RIMUT",
    val syncNote: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppReleaseConfig(
    @DocumentId val id: String = "",
    val latestVersionName: String = "1.0",
    val latestVersionCode: Int = 1,
    val apkDownloadUrl: String = "",
    val webPageUrl: String = "",
    val versionJsonUrl: String = "",
    val releaseNotes: String = "",
    val publishedDate: String = "",
    @get:com.google.firebase.firestore.PropertyName("isForceUpdate")
    @com.google.firebase.firestore.PropertyName("isForceUpdate")
    val isForceUpdate: Boolean = false,
    @get:com.google.firebase.firestore.PropertyName("isSharedToUsers")
    @com.google.firebase.firestore.PropertyName("isSharedToUsers")
    val isSharedToUsers: Boolean = false,
    val sharedAtLabel: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudQuranPreferences(
    @DocumentId val id: String = "",
    val uid: String = "",
    val lastSurahNomor: Int = 1,
    val lastSurahName: String = "Al-Fatihah",
    val lastAyatNomor: Int = 1,
    val qariId: String = "05",
    val arabicFontSp: Int = 28,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val bookmarksRaw: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWorkspaceConfig(
    @DocumentId val id: String = "",
    val webAppUrl: String = "",
    val syncToken: String = "",
    val autoSyncSheets: Boolean = true,
    val emailTransaksiEnabled: Boolean = true,
    val emailPerkembanganWaliEnabled: Boolean = true,
    val emailAktivitasUstazEnabled: Boolean = true,
    val emailKomunitasEnabled: Boolean = true,
    val lastPushLabel: String = "",
    val lastPullLabel: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudOperationalRecord(
    @DocumentId val id: String = "",
    val docKey: String = "",
    val collectionType: String = "",
    val ownerUid: String = "",
    val ownerEmail: String = "",
    val santriNis: String = "",
    val title: String = "",
    val status: String = "",
    val category: String = "",
    val nominal: Long = 0L,
    val dateIso: String = "",
    val payloadJson: String = "{}",
    val targetAudience: String = "",
    val recipientUids: List<String> = emptyList(),
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class DispatchKind(val label: String) {
    SHEETS_UPSERT("Sheets"),
    SHEETS_DELETE("Hapus Sheets"),
    GMAIL_ACTIVITY("Gmail")
}

data class DispatchLogItem(
    val id: String,
    val kind: DispatchKind,
    val targetLabel: String,
    val summary: String,
    val status: String, // "Terkirim", "Antre", "Gagal"
    val timeLabel: String,
    val errorNote: String = ""
)

object CloudCollections {
    const val SANTRI = "santri_cloud"
    const val KIRIMAN_UANG = "kiriman_uang_cloud"
    const val BILLS = "student_bills_cloud"
    const val TRANSACTIONS = "finance_tx_cloud"
    const val ZAKAT_RECEIPTS = "zakat_receipts_cloud"
    const val ZAKAT_DISTRIBUTIONS = "zakat_distributions_cloud"
    const val SHODAQOH_RECEIPTS = "shodaqoh_receipts_cloud"
    const val DEV_PROJECTS = "dev_projects_cloud"
    const val DEV_DONATIONS = "dev_donations_cloud"
    const val DEV_EXPENSES = "dev_expenses_cloud"
    const val ABSENSI = "absensi_cloud"
    const val PERIZINAN = "perizinan_cloud"
    const val PEMBINAAN = "pembinaan_cloud"
    const val KITAB = "kitab_cloud"
    const val MATERI = "materi_cloud"
    const val HAFALAN = "hafalan_cloud"
    const val PENILAIAN = "penilaian_cloud"
    const val PENGUMUMAN = "pengumuman_cloud"
    const val KEGIATAN = "kegiatan_cloud"
    const val QUOTES = "quotes_cloud"
    const val ARTICLES = "articles_cloud"
    const val REKENING = "rekening_cloud"
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}
