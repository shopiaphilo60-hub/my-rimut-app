package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MyRimutApp
import com.example.data.cloud.*
import com.example.data.local.AppConfigPrefs
import com.example.data.local.MyRimutDatabase
import com.example.data.local.PersonalPrayerSettings
import com.example.data.model.*
import com.example.data.prayer.OnlineTimeAndPrayerService
import com.example.receiver.AdzanAlarmReceiver
import com.example.receiver.PerizinanReminderReceiver
import com.example.util.AppUpdateHelper
import com.example.util.Formatters
import com.example.util.NotificationHelper
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

data class ReceiptPreviewData(
    val title: String,
    val nomorKuitansi: String,
    val namaPihak: String,
    val tanggal: String,
    val nominal: Long,
    val tujuan: String,
    val metode: String,
    val petugas: String,
    val note: String = ""
)

data class ChildKirimanAllocation(
    val santri: Santri,
    val jenis: String,
    val nominal: Long,
    val nominalBulanan: Long = 0L,
    val nominalUangMakan: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MyRimutApp
    private val repo = app.repository
    private val cloudRepo = app.cloudRepository
    private val prefs = app.prefsManager

    private val _cloudProfile = MutableStateFlow<CloudUserProfile?>(null)
    val cloudProfile: StateFlow<CloudUserProfile?> = _cloudProfile.asStateFlow()

    private val _cloudUsers = MutableStateFlow<List<CloudUserProfile>>(emptyList())
    val cloudUsers: StateFlow<List<CloudUserProfile>> = _cloudUsers.asStateFlow()

    private val _cloudAlumni = MutableStateFlow<List<CloudAlumniProfile>>(emptyList())
    val cloudAlumni: StateFlow<List<CloudAlumniProfile>> = _cloudAlumni.asStateFlow()

    private val _cloudJamaah = MutableStateFlow<List<CloudJamaahProfile>>(emptyList())
    val cloudJamaah: StateFlow<List<CloudJamaahProfile>> = _cloudJamaah.asStateFlow()

    private val _cloudUstaz = MutableStateFlow<List<CloudUstazProfile>>(emptyList())
    val cloudUstaz: StateFlow<List<CloudUstazProfile>> = _cloudUstaz.asStateFlow()

    private val _cloudSantriLookups = MutableStateFlow<List<SantriLookup>>(emptyList())
    val cloudSantriLookups: StateFlow<List<SantriLookup>> = _cloudSantriLookups.asStateFlow()

    private val _cloudAuditLogs = MutableStateFlow<List<CloudAuditLog>>(emptyList())
    val cloudAuditLogs: StateFlow<List<CloudAuditLog>> = _cloudAuditLogs.asStateFlow()

    private val _cloudAppMeta = MutableStateFlow<AppMetaConfig?>(null)
    val cloudAppMeta: StateFlow<AppMetaConfig?> = _cloudAppMeta.asStateFlow()

    private val _appReleaseConfig = MutableStateFlow<AppReleaseConfig?>(null)
    val appReleaseConfig: StateFlow<AppReleaseConfig?> = _appReleaseConfig.asStateFlow()

    private val _updateDialogRelease = MutableStateFlow<AppReleaseConfig?>(null)
    val updateDialogRelease: StateFlow<AppReleaseConfig?> = _updateDialogRelease.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _updateStatusNote = MutableStateFlow("")
    val updateStatusNote: StateFlow<String> = _updateStatusNote.asStateFlow()

    private var dismissedUpdateVersionCode: Int = 0
    private var lastNotifiedUpdateVersionCode: Int = 0
    private var lastRemoteCheckedUrl: String = ""

    private val _isSyncingCloud = MutableStateFlow(false)
    val isSyncingCloud: StateFlow<Boolean> = _isSyncingCloud.asStateFlow()

    private val _isSyncingTimePrayer = MutableStateFlow(false)
    val isSyncingTimePrayer: StateFlow<Boolean> = _isSyncingTimePrayer.asStateFlow()

    private val _workspaceConfig = MutableStateFlow(CloudWorkspaceConfig())
    val workspaceConfig: StateFlow<CloudWorkspaceConfig> = _workspaceConfig.asStateFlow()

    private val _isSyncingWorkspace = MutableStateFlow(false)
    val isSyncingWorkspace: StateFlow<Boolean> = _isSyncingWorkspace.asStateFlow()

    private val _dispatchLogs = MutableStateFlow<List<DispatchLogItem>>(emptyList())
    val dispatchLogs: StateFlow<List<DispatchLogItem>> = _dispatchLogs.asStateFlow()

    private val hydrator = CloudHydrator(app.database)
    private var cloudListenersJob: Job? = null
    private var attachedCloudUid: String = ""
    private val notifBaselineCollections: MutableSet<String> = mutableSetOf()
    private var seenNotifKeys: MutableSet<String> = mutableSetOf()
    private val kirimanOwnerUidByKey: MutableMap<String, String> = mutableMapOf()
    private var lastWaliLinkSignature: String = ""
    private var currentAttachedUser: FirebaseUser? = null

    private val _inAppNotifications = MutableStateFlow<List<InAppNotificationItem>>(emptyList())
    val inAppNotifications: StateFlow<List<InAppNotificationItem>> = _inAppNotifications.asStateFlow()

    val unreadNotifCount: StateFlow<Int> = _inAppNotifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    val currentRole: StateFlow<UserRole> = _currentUser.map {
        UserRole.fromCode(it?.roleCode ?: UserRole.WALI_SANTRI.code)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserRole.WALI_SANTRI)

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isLoggingIn = MutableStateFlow(false)
    val isLoggingIn: StateFlow<Boolean> = _isLoggingIn.asStateFlow()

    private val _messageEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messageEvent: SharedFlow<String> = _messageEvent.asSharedFlow()

    private val _receiptDialog = MutableStateFlow<ReceiptPreviewData?>(null)
    val receiptDialog: StateFlow<ReceiptPreviewData?> = _receiptDialog.asStateFlow()

    val appConfig: StateFlow<AppConfigPrefs> = prefs.appConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppConfigPrefs())

    val prayerSettings: StateFlow<PersonalPrayerSettings> = _currentUser
        .flatMapLatest { user -> prefs.observePrayerSettings(user?.id ?: 0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PersonalPrayerSettings())

    // Database StateFlows
    val users: StateFlow<List<UserAccount>> = repo.users.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val santriList: StateFlow<List<Santri>> = repo.santri.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ustazList: StateFlow<List<Ustaz>> = repo.ustaz.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val absensiList: StateFlow<List<Absensi>> = repo.absensi.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val perizinanList: StateFlow<List<Perizinan>> = repo.perizinan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pembinaanList: StateFlow<List<Pembinaan>> = repo.pembinaan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kitabList: StateFlow<List<Kitab>> = repo.kitab.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val materiList: StateFlow<List<MateriKajian>> = repo.materiKajian.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val hafalanList: StateFlow<List<HafalanKitab>> = repo.hafalanKitab.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions: StateFlow<List<FinanceTransaction>> = repo.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val bills: StateFlow<List<StudentBill>> = repo.bills.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val journals: StateFlow<List<JournalEntry>> = repo.journals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val zakatReceipts: StateFlow<List<ZakatReceipt>> = repo.zakatReceipts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val mustahikList: StateFlow<List<Mustahik>> = repo.mustahik.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val zakatDistributions: StateFlow<List<ZakatDistribution>> = repo.zakatDistributions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val shodaqohReceipts: StateFlow<List<ShodaqohReceipt>> = repo.shodaqohReceipts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val devProjects: StateFlow<List<DevelopmentProject>> = repo.devProjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val devDonations: StateFlow<List<DevelopmentDonation>> = repo.devDonations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val devExpenses: StateFlow<List<DevelopmentExpense>> = repo.devExpenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val quotes: StateFlow<List<DailyQuote>> = repo.quotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val articles: StateFlow<List<IslamicArticle>> = repo.articles.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val mediaList: StateFlow<List<IslamicMedia>> = repo.media.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kegiatanList: StateFlow<List<Kegiatan>> = repo.kegiatan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pengumumanList: StateFlow<List<Pengumuman>> = repo.pengumuman.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = repo.auditLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kirimanUangList: StateFlow<List<KirimanUang>> = repo.kirimanUang.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val rekeningList: StateFlow<List<RekeningPesantren>> = repo.rekeningPesantren.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val mutasiList: StateFlow<List<MutasiRekening>> = repo.mutasiRekening.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val alumniList: StateFlow<List<Alumni>> = repo.alumni.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jamaahList: StateFlow<List<Jamaah>> = repo.jamaah.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val penilaianList: StateFlow<List<PenilaianSantri>> = repo.penilaianSantri.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Offline demo init disabled when cloud auth gate is active; session attached via attachCloudSession.
    init {
        viewModelScope.launch {
            val savedOffset = prefs.googleTimeOffsetMs.first()
            Formatters.setServerTimeOffsetMs(savedOffset)
            // Automatically synchronize Google time, Hijri date, and online prayer times on launch
            val currentSettings = prefs.observePrayerSettings(_currentUser.value?.id ?: 0).first()
            syncOnlineTimeAndPrayer(silent = true, overrideSettings = currentSettings)
        }
    }

    fun showMessage(msg: String) {
        _messageEvent.tryEmit(msg)
    }

    fun showReceipt(data: ReceiptPreviewData) {
        _receiptDialog.value = data
    }

    fun dismissReceipt() {
        _receiptDialog.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun login(identifier: String, password: String) {
        if (identifier.isBlank() || password.isBlank()) {
            _authError.value = "Masukkan email/username dan password."
            return
        }
        viewModelScope.launch {
            _isLoggingIn.value = true
            _authError.value = null
            repo.authenticate(identifier, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    prefs.setActiveUserId(user.id)
                    showMessage("Selamat datang, ${user.fullName}")
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Gagal masuk."
                }
            _isLoggingIn.value = false
        }
    }

    fun attachCloudSession(firebaseUser: FirebaseUser, profile: CloudUserProfile) {
        val uid = firebaseUser.uid
        if (uid.isBlank()) return
        val prevProfile = _cloudProfile.value
        _cloudProfile.value = profile

        if (attachedCloudUid != uid || prevProfile != profile || _currentUser.value == null) {
            viewModelScope.launch {
                val lookups = if (profile.roleCode == UserRole.WALI_SANTRI.code && profile.linkedSantriNis.isNotBlank()) {
                    cloudRepo.fetchSantriLookupsByNis(profile.linkedSantriNis).getOrDefault(emptyList())
                } else emptyList()
                val syncedLocal = repo.syncCloudUserToLocal(profile, lookups)
                _currentUser.value = syncedLocal
                prefs.setActiveUserId(syncedLocal.id)
            }
        }

        if (attachedCloudUid == uid && prevProfile?.roleCode == profile.roleCode && cloudListenersJob?.isActive == true) return
        attachedCloudUid = uid
        currentAttachedUser = firebaseUser
        cloudListenersJob?.cancel()
        cloudListenersJob = viewModelScope.launch {
            seenNotifKeys = prefs.observeNotifSeenKeys(uid).first().toMutableSet()
            _inAppNotifications.value = prefs.observeInAppNotifications(uid).first()
            if (seenNotifKeys.isNotEmpty()) {
                notifBaselineCollections.addAll(
                    listOf(
                        CloudCollections.KIRIMAN_UANG,
                        CloudCollections.BILLS,
                        CloudCollections.PENGUMUMAN,
                        CloudCollections.KEGIATAN,
                        CloudCollections.QUOTES,
                        CloudCollections.KITAB,
                        CloudCollections.MATERI,
                        CloudCollections.PENILAIAN,
                        CloudCollections.HAFALAN
                    )
                )
            }

            // Observe alumni directory (safe non-PII query matching visibility == ALUMNI_NETWORK)
            launch {
                cloudRepo.observeAlumniDirectory(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { items ->
                        _cloudAlumni.value = items
                        repo.syncCloudAlumniListToLocal(items)
                    }
            }
            // Observe Jama'ah directory (safe non-PII query matching visibility == JAMAAH_NETWORK)
            launch {
                cloudRepo.observeJamaahDirectory(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { items ->
                        _cloudJamaah.value = items
                        repo.syncCloudJamaahListToLocal(items)
                    }
            }
            // Observe per-user prayer & adzan preferences synced across devices
            launch {
                cloudRepo.observePrayerPreferences(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { remote ->
                        if (remote != null) {
                            val localUserId = _currentUser.value?.id ?: 0
                            val cur = prefs.observePrayerSettings(localUserId).first()
                            val merged = cur.copy(
                                province = remote.province.ifBlank { cur.province },
                                city = remote.city.ifBlank { cur.city },
                                district = remote.district.ifBlank { cur.district },
                                latitude = remote.latitude,
                                longitude = remote.longitude,
                                timezoneId = remote.timezoneId.ifBlank { cur.timezoneId },
                                calculationMethod = remote.calculationMethod.ifBlank { cur.calculationMethod },
                                asrMethod = remote.asrMethod.ifBlank { cur.asrMethod },
                                hijriAdjustment = remote.hijriAdjustment.coerceIn(-2, 2),
                                hijriAutoMaghrib = remote.hijriAutoMaghrib,
                                alarmSubuh = remote.alarmSubuh,
                                alarmDzuhur = remote.alarmDzuhur,
                                alarmAshar = remote.alarmAshar,
                                alarmMaghrib = remote.alarmMaghrib,
                                alarmIsya = remote.alarmIsya,
                                reminderMinutes = remote.reminderMinutes.coerceIn(0, 60),
                                soundMode = remote.soundMode.ifBlank { cur.soundMode },
                                customAdzanName = remote.customAdzanName.ifBlank { cur.customAdzanName },
                                lastCloudPrayerSync = Formatters.nowTimestampLabel()
                            )
                            if (merged.city != cur.city || merged.soundMode != cur.soundMode || merged.calculationMethod != cur.calculationMethod || merged.reminderMinutes != cur.reminderMinutes || merged.alarmSubuh != cur.alarmSubuh || merged.alarmDzuhur != cur.alarmDzuhur || merged.alarmAshar != cur.alarmAshar || merged.alarmMaghrib != cur.alarmMaghrib || merged.alarmIsya != cur.alarmIsya || merged.customAdzanName != cur.customAdzanName) {
                                prefs.savePrayerSettings(localUserId, merged)
                                AdzanAlarmReceiver.scheduleForUser(app, merged)
                            }
                        }
                    }
            }
            // Observe Ustaz directory synced across all shared devices
            launch {
                cloudRepo.observeUstazDirectory(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { items ->
                        _cloudUstaz.value = items
                        repo.syncCloudUstazListToLocal(items)
                    }
            }
            // Observe developer / AI Studio sync metadata
            launch {
                cloudRepo.observeAppMeta(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { _cloudAppMeta.value = it }
            }
            // Observe APK release info & auto-sync with GitHub Pages version.json
            launch {
                cloudRepo.observeAppReleaseConfig(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { cloudRel ->
                        if (cloudRel != null) {
                            val merged = AppUpdateHelper.mergeLatestRelease(cloudRel, _appReleaseConfig.value)
                            _appReleaseConfig.value = merged
                            if (merged != null && merged.isSharedToUsers && AppUpdateHelper.isUpdateAvailable(merged)) {
                                if (merged.latestVersionCode > dismissedUpdateVersionCode) {
                                    _updateDialogRelease.value = merged
                                }
                                if (merged.latestVersionCode > lastNotifiedUpdateVersionCode) {
                                    lastNotifiedUpdateVersionCode = merged.latestVersionCode
                                    notifySharedAppUpdate(uid, merged)
                                }
                            } else {
                                _updateDialogRelease.value = null
                            }
                            val jsonUrl = merged?.versionJsonUrl?.trim().orEmpty().ifBlank {
                                val web = merged?.webPageUrl?.trim().orEmpty()
                                if (AppUpdateHelper.isSafeHttpsUrl(web)) web.trimEnd('/') + "/version.json" else ""
                            }
                            if (AppUpdateHelper.isSafeHttpsUrl(jsonUrl) && jsonUrl != lastRemoteCheckedUrl) {
                                lastRemoteCheckedUrl = jsonUrl
                                checkForAppUpdate(manual = false)
                            }
                        }
                    }
            }
            // Super Admin, approved Admin Terpadu, and approved Pimpinan (read-only) live stats, Santri sync & cloud audit logs
            val isStaffAdmin = cloudRepo.isBootstrapSuperAdmin(firebaseUser) ||
                profile.roleCode == UserRole.ADMIN.code ||
                profile.roleCode == UserRole.SUPER_ADMIN.code
            val isPimpinanApproved = profile.roleCode == UserRole.PIMPINAN.code &&
                profile.status == AccountStatus.APPROVED
            val isUstazApproved = profile.roleCode == UserRole.USTAZ.code &&
                profile.status == AccountStatus.APPROVED

            if (isStaffAdmin || isPimpinanApproved) {
                launch {
                    cloudRepo.observeAllUsersForSuperAdmin(uid)
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                            showMessage("Gagal memuat daftar akun online: ${(fsErr ?: error).message}")
                        }
                        .collect { users ->
                            _cloudUsers.value = users
                            if (isStaffAdmin) {
                                launch { syncWaliRecipientLinks(users, _cloudSantriLookups.value) }
                            }
                        }
                }
                launch {
                    cloudRepo.observeCloudAuditLogs(uid)
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                        }
                        .collect { _cloudAuditLogs.value = it }
                }
                launch {
                    cloudRepo.observeAllSantriLookups(uid)
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                        }
                        .collect { items ->
                            _cloudSantriLookups.value = items
                            repo.syncCloudSantriLookupsToLocal(items)
                            if (isStaffAdmin) {
                                launch { syncWaliRecipientLinks(_cloudUsers.value, items) }
                            }
                        }
                }
            } else if (isUstazApproved) {
                launch {
                    cloudRepo.observeAllSantriLookups(uid)
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                        }
                        .collect { items ->
                            _cloudSantriLookups.value = items
                            repo.syncCloudSantriLookupsToLocal(items)
                        }
                }
            }
            if (isStaffAdmin) {
                launch {
                    cloudRepo.observeWorkspaceConfig(uid)
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                        }
                        .collect { cfg ->
                            if (cfg != null) _workspaceConfig.value = cfg
                        }
                }
            }

            // --- Real-time cross-account hydration & notifications ---
            val ownerFilter = if (isStaffAdmin || isPimpinanApproved) null else uid

            // 1. Pengumuman (all approved users, category-filtered notifications)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.PENGUMUMAN)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncPengumuman(records)
                        val targeted = records.filter { rec ->
                            audienceMatchesCurrent(rec.targetAudience.ifBlank { rec.category })
                        }
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.PENGUMUMAN,
                            categoryLabel = "Pengumuman",
                            routeName = AppRoute.PENGUMUMAN.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = targeted,
                            keyFn = { "ann_${it.docKey}" },
                            titleFn = { "Pengumuman: ${it.title}" },
                            bodyFn = {
                                val mapped = CloudPayloadMapper.toPengumuman(it)
                                mapped?.isi?.take(120) ?: "Pengumuman resmi (${it.targetAudience.ifBlank { it.category }})."
                            }
                        )
                    }
            }

            // 2. Jadwal / Agenda Kegiatan (all approved users, category-filtered notifications)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.KEGIATAN)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncKegiatan(records)
                        val targeted = records.filter { rec ->
                            audienceMatchesCurrent(rec.targetAudience.ifBlank { rec.category })
                        }
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.KEGIATAN,
                            categoryLabel = "Jadwal",
                            routeName = AppRoute.KEGIATAN.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = targeted,
                            keyFn = { "keg_${it.docKey}" },
                            titleFn = { "Agenda Pondok: ${it.title}" },
                            bodyFn = { "Jadwal: ${it.dateIso} • ${it.targetAudience.ifBlank { it.category }}" }
                        )
                    }
            }

            // 3. Quotes Harian (all approved users)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.QUOTES)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncQuotes(records)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.QUOTES,
                            categoryLabel = "Quotes",
                            routeName = AppRoute.QUOTES.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = records,
                            keyFn = { "qt_${it.docKey}" },
                            titleFn = { "Quote Islami Baru: ${it.title}" },
                            bodyFn = {
                                CloudPayloadMapper.toQuote(it)?.kutipan?.take(120) ?: "Hikmah harian terbaru dari MY RIMUT."
                            }
                        )
                    }
            }

            // 3b. Artikel Mini Islami (all approved users)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.ARTICLES)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncArticles(records)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.ARTICLES,
                            categoryLabel = "Kajian",
                            routeName = AppRoute.KAJIAN_ISLAMI.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = records,
                            keyFn = { "art_${it.docKey}" },
                            titleFn = { "Artikel Mini Baru: ${it.title}" },
                            bodyFn = {
                                CloudPayloadMapper.toArticle(it)?.isi?.take(120) ?: "Artikel Islami terbaru dari MY RIMUT."
                            }
                        )
                    }
            }

            // 4. Kajian Kitab Kuning (all approved users)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.KITAB)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncKitab(records)
                        val targeted = records.filter { rec ->
                            audienceMatchesCurrent(rec.targetAudience.ifBlank { "Semua Pengguna" })
                        }
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.KITAB,
                            categoryLabel = "Kajian",
                            routeName = AppRoute.KITAB_KUNING.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = targeted,
                            keyFn = { "ktb_${it.docKey}" },
                            titleFn = { "Kajian Kitab: ${it.title}" },
                            bodyFn = { "Bidang ${it.category} • Kelompok ${it.targetAudience.ifBlank { "Umum" }}" }
                        )
                    }
            }

            // 5. Materi Kajian (all approved users)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.MATERI)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncMateri(records)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.MATERI,
                            categoryLabel = "Kajian",
                            routeName = AppRoute.KITAB_KUNING.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = records,
                            keyFn = { "mat_${it.docKey}" },
                            titleFn = { "Materi Kajian Baru: ${it.title}" },
                            bodyFn = { "Diperbarui pada ${it.dateIso} • Progres ${it.status}" }
                        )
                    }
            }

            // 6. Rekening Resmi Pesantren (all approved users read, Staff Admin manages)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.REKENING)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncRekening(records)
                    }
            }

            // 7. Kiriman Uang (Staff Admin & Pimpinan read all; others read own)
            launch {
                cloudRepo.observeOperationalCollection(uid, CloudCollections.KIRIMAN_UANG, ownerUidFilter = ownerFilter)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        records.forEach { rec ->
                            if (rec.ownerUid.isNotBlank()) kirimanOwnerUidByKey[rec.docKey] = rec.ownerUid
                        }
                        hydrator.syncKirimanUang(records, santriList.value)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.KIRIMAN_UANG,
                            categoryLabel = "Kiriman",
                            routeName = AppRoute.KIRIMAN_UANG.name,
                            channelId = NotificationHelper.CHANNEL_FINANCE,
                            records = records,
                            keyFn = { "kir_${it.docKey}_${it.status}" },
                            titleFn = { "Transaksi Kiriman: ${it.status}" },
                            bodyFn = { "${it.title.ifBlank { it.category }} (${Formatters.formatRupiah(it.nominal)})" }
                        )
                    }
            }

            // 8. Tagihan Santri (Staff Admin & Pimpinan read all; Wali reads via recipientUids; Ustaz skipped per rules)
            if (!isUstazApproved) {
                launch {
                    val billRecipientFilter = if (isStaffAdmin || isPimpinanApproved) null else uid
                    cloudRepo.observeOperationalCollection(
                        uid = uid,
                        collectionName = CloudCollections.BILLS,
                        recipientUidFilter = billRecipientFilter
                    )
                        .catch { error ->
                            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                            if (fsErr == null && error is CancellationException) throw error
                        }
                        .collect { records ->
                            hydrator.syncBills(records, santriList.value)
                            handleOperationalNotifications(
                                uid = uid,
                                collectionKey = CloudCollections.BILLS,
                                categoryLabel = "Tagihan",
                                routeName = AppRoute.KEUANGAN.name,
                                channelId = NotificationHelper.CHANNEL_FINANCE,
                                records = records.filter { it.status != "Lunas" },
                                keyFn = { "bill_${it.docKey}_${it.status}" },
                                titleFn = { "Tagihan Santri: ${it.status}" },
                                bodyFn = { "${it.title} • ${Formatters.formatRupiah(it.nominal)}" }
                            )
                        }
                }
            }

            // 9. Penilaian Santri (Staff/Pimpinan/Ustaz read all; Wali reads via recipientUids)
            val eduRecipientFilter = if (isStaffAdmin || isPimpinanApproved || isUstazApproved) null else uid
            launch {
                cloudRepo.observeOperationalCollection(
                    uid = uid,
                    collectionName = CloudCollections.PENILAIAN,
                    recipientUidFilter = eduRecipientFilter
                )
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncPenilaian(records, santriList.value)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.PENILAIAN,
                            categoryLabel = "Penilaian",
                            routeName = AppRoute.PENILAIAN.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = records,
                            keyFn = { "nil_${it.docKey}_${it.nominal}" },
                            titleFn = { "Penilaian Baru: ${it.title}" },
                            bodyFn = { "Rata-rata ${it.nominal} • Predikat ${it.status}" }
                        )
                    }
            }

            // 10. Hafalan Kitab (Staff/Pimpinan/Ustaz read all; Wali reads via recipientUids)
            launch {
                cloudRepo.observeOperationalCollection(
                    uid = uid,
                    collectionName = CloudCollections.HAFALAN,
                    recipientUidFilter = eduRecipientFilter
                )
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { records ->
                        hydrator.syncHafalan(records, santriList.value)
                        handleOperationalNotifications(
                            uid = uid,
                            collectionKey = CloudCollections.HAFALAN,
                            categoryLabel = "Penilaian",
                            routeName = AppRoute.KITAB_KUNING.name,
                            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
                            records = records,
                            keyFn = { "haf_${it.docKey}_${it.status}" },
                            titleFn = { "Setoran Hafalan: ${it.title}" },
                            bodyFn = { "Nilai ${it.nominal} (${it.category}) • Status ${it.status}" }
                        )
                    }
            }
        }
    }

    fun matchesPengumumanAudience(target: String): Boolean = audienceMatchesCurrent(target)

    private fun audienceMatchesCurrent(target: String): Boolean {
        val cp = _cloudProfile.value
        val role = UserRole.fromCode(cp?.roleCode ?: currentRole.value.code)
        val linkedIds = linkedSantriIdsForCurrent()
        val linkedSantri = santriList.value.filter { it.id in linkedIds }
        return CloudPayloadMapper.matchesAudience(
            target = target,
            role = role,
            isAlsoAlumni = cp?.isAlsoAlumni == true,
            isAlsoJamaah = cp?.isAlsoJamaah == true,
            santriClasses = linkedSantri.map { it.kelas }.toSet(),
            santriGroups = linkedSantri.map { it.kelompokKajian }.toSet()
        )
    }

    fun markAllNotificationsRead() {
        val uid = attachedCloudUid.ifBlank { return }
        val updated = _inAppNotifications.value.map { it.copy(isRead = true) }
        _inAppNotifications.value = updated
        viewModelScope.launch { prefs.saveInAppNotifications(uid, updated) }
    }

    fun markNotificationRead(id: String) {
        val uid = attachedCloudUid.ifBlank { return }
        val updated = _inAppNotifications.value.map { if (it.id == id) it.copy(isRead = true) else it }
        _inAppNotifications.value = updated
        viewModelScope.launch { prefs.saveInAppNotifications(uid, updated) }
    }

    private suspend fun resolveWaliUidsForSantri(nis: String, noHpWali: String = ""): List<String> {
        val cleanNis = nis.trim()
        if (cleanNis.isBlank()) return emptyList()
        val fromUsers = _cloudUsers.value.filter { u ->
            if (u.roleCode != UserRole.WALI_SANTRI.code) return@filter false
            val linked = u.linkedSantriNis.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val matchNis = linked.any { it.equals(cleanNis, ignoreCase = true) }
            val normalizedHp = normalizePhone(noHpWali)
            val matchPhone = normalizedHp.length >= 8 && u.phoneNormalized == normalizedHp
            matchNis || matchPhone
        }.map { it.uid }

        val fromLookup = if (fromUsers.isEmpty()) {
            cloudRepo.fetchSantriLookupWaliUids(cleanNis)
        } else {
            val existingLookup = _cloudSantriLookups.value.firstOrNull { it.nis.equals(cleanNis, ignoreCase = true) }
            existingLookup?.waliUids.orEmpty()
        }
        return (fromUsers + fromLookup).filter { it.isNotBlank() }.distinct().take(20)
    }

    private suspend fun syncWaliRecipientLinks(users: List<CloudUserProfile>, lookups: List<SantriLookup>) {
        if (users.isEmpty() || lookups.isEmpty()) return
        val signature = "${users.size}:${users.sumOf { it.linkedSantriNis.length + it.phoneNormalized.length }}:${lookups.size}:${lookups.sumOf { it.waliUids.size }}"
        if (signature == lastWaliLinkSignature) return
        lastWaliLinkSignature = signature

        val cp = _cloudProfile.value ?: return
        val localBills = bills.value
        val localPenilaian = penilaianList.value
        val localHafalan = hafalanList.value

        lookups.forEach { lookup ->
            val matchedUids = users.filter { u ->
                if (u.roleCode != UserRole.WALI_SANTRI.code) return@filter false
                val linkedNis = u.linkedSantriNis.split(",").map { it.trim() }.filter { it.isNotBlank() }
                linkedNis.any { it.equals(lookup.nis, ignoreCase = true) } ||
                    (lookup.waliPhoneNormalized.length >= 8 && u.phoneNormalized == lookup.waliPhoneNormalized)
            }.map { it.uid }.distinct().take(20)

            val prevSorted = lookup.waliUids.distinct().sorted()
            if (matchedUids.sorted() != prevSorted) {
                cloudRepo.updateSantriLookupWaliUids(lookup.nis, matchedUids)
                if (matchedUids.isNotEmpty()) {
                    localBills.filter { it.nis.equals(lookup.nis, ignoreCase = true) }.forEach { b ->
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.BILLS,
                            CloudPayloadMapper.toRecord(b, cp.uid, matchedUids, cp.fullName)
                        )
                    }
                    localPenilaian.filter { it.nis.equals(lookup.nis, ignoreCase = true) }.forEach { p ->
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.PENILAIAN,
                            CloudPayloadMapper.toRecord(p, cp.uid, matchedUids, cp.fullName)
                        )
                    }
                    localHafalan.filter { it.nis.equals(lookup.nis, ignoreCase = true) }.forEach { h ->
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.HAFALAN,
                            CloudPayloadMapper.toRecord(h, cp.uid, matchedUids, cp.fullName)
                        )
                    }
                }
            }
        }
    }

    private suspend fun handleOperationalNotifications(
        uid: String,
        collectionKey: String,
        categoryLabel: String,
        routeName: String,
        channelId: String,
        records: List<CloudOperationalRecord>,
        keyFn: (CloudOperationalRecord) -> String,
        titleFn: (CloudOperationalRecord) -> String,
        bodyFn: (CloudOperationalRecord) -> String
    ) {
        if (records.isEmpty()) {
            notifBaselineCollections.add(collectionKey)
            return
        }
        val newKeys = records.map(keyFn)
        if (collectionKey !in notifBaselineCollections) {
            seenNotifKeys.addAll(newKeys)
            notifBaselineCollections.add(collectionKey)
            prefs.saveNotifSeenKeys(uid, seenNotifKeys)
            return
        }
        val unseen = records.filter { keyFn(it) !in seenNotifKeys }
        if (unseen.isEmpty()) return
        val cfg = appConfig.value
        val enabled = when (channelId) {
            NotificationHelper.CHANNEL_ANNOUNCEMENT -> cfg.notifPengumuman
            else -> true
        }
        val newInAppItems = mutableListOf<InAppNotificationItem>()
        val nowMs = System.currentTimeMillis()
        val timeLabel = Formatters.nowTimestampLabel()
        unseen.take(5).forEachIndexed { idx, rec ->
            val key = keyFn(rec)
            seenNotifKeys.add(key)
            val title = titleFn(rec)
            val body = bodyFn(rec)
            newInAppItems.add(
                InAppNotificationItem(
                    id = key,
                    category = categoryLabel,
                    title = title,
                    body = body,
                    targetAudience = rec.targetAudience.ifBlank { rec.category.ifBlank { "Semua Pengguna" } },
                    routeName = routeName,
                    dateLabel = timeLabel,
                    timestampMs = nowMs + idx,
                    isRead = false
                )
            )
            if (enabled && idx < 3) {
                NotificationHelper.postNotification(
                    context = app,
                    channelId = channelId,
                    notificationId = key.hashCode(),
                    title = title,
                    body = body
                )
            }
        }
        if (newInAppItems.isNotEmpty()) {
            val existingIds = newInAppItems.map { it.id }.toSet()
            val merged = (newInAppItems + _inAppNotifications.value.filter { it.id !in existingIds }).take(80)
            _inAppNotifications.value = merged
            prefs.saveInAppNotifications(uid, merged)
        }
        seenNotifKeys.addAll(newKeys)
        prefs.saveNotifSeenKeys(uid, seenNotifKeys)
    }

    fun approveCloudAccount(target: CloudUserProfile, roleOverride: UserRole? = null, note: String = "") {
        val actorRole = currentRole.value
        val actorName = _currentUser.value?.fullName.orEmpty()
        val finalRole = roleOverride ?: UserRole.fromCode(target.roleCode)
        if (!RoleAccess.canManageUsers(actorRole)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat menyetujui akun.")
            return
        }
        if (!RoleAccess.canPromoteAdmin(actorRole) && (target.roleCode in setOf(UserRole.ADMIN.code, UserRole.SUPER_ADMIN.code) || finalRole in setOf(UserRole.ADMIN, UserRole.SUPER_ADMIN))) {
            showMessage("Hanya Super Admin yang dapat menyetujui peran Admin.")
            return
        }
        viewModelScope.launch {
            cloudRepo.approveOrRejectAccount(
                target = target,
                approve = true,
                actorRole = actorRole,
                actorName = actorName,
                roleOverride = roleOverride,
                note = note
            ).onSuccess {
                val msg = if (finalRole == UserRole.USTAZ) {
                    "Ustaz ${target.fullName} disetujui & otomatis masuk ke Data Ustaz."
                } else {
                    "Akun ${target.fullName} disetujui sebagai ${finalRole.label}."
                }
                showMessage(msg)
            }.onFailure { showMessage("Gagal menyetujui akun: ${it.message}") }
        }
    }

    fun rejectCloudAccount(target: CloudUserProfile, reason: String) {
        val actorRole = currentRole.value
        val actorName = _currentUser.value?.fullName.orEmpty()
        if (!RoleAccess.canManageUsers(actorRole)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat menolak akun.")
            return
        }
        if (!RoleAccess.canPromoteAdmin(actorRole) && target.roleCode in setOf(UserRole.ADMIN.code, UserRole.SUPER_ADMIN.code)) {
            showMessage("Hanya Super Admin yang dapat mengelola akun Admin.")
            return
        }
        viewModelScope.launch {
            cloudRepo.approveOrRejectAccount(
                target = target,
                approve = false,
                actorRole = actorRole,
                actorName = actorName,
                note = reason
            )
                .onSuccess { showMessage("Akun ${target.fullName} ditolak.") }
                .onFailure { showMessage("Gagal menolak akun: ${it.message}") }
        }
    }

    fun syncSantriLookupsToCloud() {
        viewModelScope.launch {
            _isSyncingCloud.value = true
            val list = santriList.value.ifEmpty { repo.santri.first() }
            cloudRepo.syncSantriLookupsToCloud(list)
                .onSuccess { count -> showMessage("$count data santri tersinkron ke cloud untuk pencocokan Wali Santri.") }
                .onFailure { showMessage("Gagal sinkron santri ke cloud: ${it.message}") }
            _isSyncingCloud.value = false
        }
    }

    fun refreshWaliSantriLink(phoneInput: String, nisInput: String) {
        val profile = _cloudProfile.value ?: return
        viewModelScope.launch {
            _isSyncingCloud.value = true
            cloudRepo.lookupSantriForWali(phoneInput, nisInput)
                .onSuccess { (nisList, namesList) ->
                    val typedNis = nisInput.split(",").map { it.trim() }.filter { it.length >= 2 }
                    val mergedNis = (profile.linkedSantriNis.split(",").map { it.trim() }.filter { it.isNotBlank() } + nisList + typedNis)
                        .distinct().joinToString(",")
                    val mergedNames = (profile.linkedSantriNames.split(",").map { it.trim() }.filter { it.isNotBlank() } + namesList)
                        .distinct().joinToString(", ")
                    cloudRepo.updateOwnWaliLink(profile.fullName, phoneInput.ifBlank { profile.phone }, mergedNis, mergedNames)
                        .onSuccess {
                            val updatedProfile = profile.copy(
                                phone = phoneInput.ifBlank { profile.phone },
                                linkedSantriNis = mergedNis,
                                linkedSantriNames = mergedNames
                            )
                            val lookups = if (mergedNis.isNotBlank()) {
                                cloudRepo.fetchSantriLookupsByNis(mergedNis).getOrDefault(emptyList())
                            } else emptyList()
                            _cloudProfile.value = updatedProfile
                            _currentUser.value = repo.syncCloudUserToLocal(updatedProfile, lookups)
                            currentAttachedUser?.let { fbUser ->
                                cloudListenersJob?.cancel()
                                attachedCloudUid = ""
                                attachCloudSession(fbUser, updatedProfile)
                            }
                            showMessage(
                                if (nisList.isNotEmpty()) "Tersinkron dengan ${namesList.joinToString(", ")}."
                                else "NIS tersimpan. Data anak akan otomatis tersinkron saat tersedia di cloud."
                            )
                        }
                        .onFailure { showMessage("Gagal menyimpan sinkronisasi: ${it.message}") }
                }
                .onFailure { showMessage("Gagal mencari data santri: ${it.message}") }
            _isSyncingCloud.value = false
        }
    }

    fun detachListenersBeforeSignOut() {
        cloudListenersJob?.cancel()
        cloudListenersJob = null
        attachedCloudUid = ""
        currentAttachedUser = null
        lastWaliLinkSignature = ""
        kirimanOwnerUidByKey.clear()
        _cloudProfile.value = null
        _cloudUsers.value = emptyList()
        _cloudAlumni.value = emptyList()
        _cloudJamaah.value = emptyList()
        _cloudUstaz.value = emptyList()
        _cloudSantriLookups.value = emptyList()
        _cloudAuditLogs.value = emptyList()
        _cloudAppMeta.value = null
        _appReleaseConfig.value = null
        _updateDialogRelease.value = null
        _updateStatusNote.value = ""
        dismissedUpdateVersionCode = 0
        lastNotifiedUpdateVersionCode = 0
        lastRemoteCheckedUrl = ""
        _workspaceConfig.value = CloudWorkspaceConfig()
        _dispatchLogs.value = emptyList()
        _inAppNotifications.value = emptyList()
        notifBaselineCollections.clear()
        seenNotifKeys.clear()
        _selectedChildId.value = null
        _currentUser.value = null
        _authError.value = null
    }

    fun logout() {
        viewModelScope.launch {
            detachListenersBeforeSignOut()
            prefs.setActiveUserId(-1)
        }
    }

    // Active child selector for multi-child Wali Santri separation
    private val _selectedChildId = MutableStateFlow<Int?>(null)
    val selectedChildId: StateFlow<Int?> = _selectedChildId.asStateFlow()

    fun selectActiveChild(santriId: Int?) {
        _selectedChildId.value = santriId
    }

    // Filtered children for Wali Santri
    fun linkedSantriIdsForCurrent(): Set<Int> {
        val raw = _currentUser.value?.linkedSantriIds.orEmpty()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    /**
     * Returns strictly the active child ID if selected (and still linked),
     * or defaults to the first linked child when allowAll=false.
     */
    fun scopedSantriIdsForWali(allSantri: List<Santri> = santriList.value, allowAll: Boolean = false): Set<Int> {
        val linkedIds = linkedSantriIdsForCurrent()
        if (linkedIds.isEmpty()) return emptySet()
        val selected = _selectedChildId.value
        return when {
            selected != null && selected in linkedIds -> setOf(selected)
            allowAll && selected == null -> linkedIds
            else -> {
                val firstId = allSantri.firstOrNull { it.id in linkedIds }?.id ?: linkedIds.first()
                setOf(firstId)
            }
        }
    }

    fun activeChildForWali(allSantri: List<Santri> = santriList.value): Santri? {
        val linked = allSantri.filter { it.id in linkedSantriIdsForCurrent() }
        val selected = _selectedChildId.value
        return linked.firstOrNull { it.id == selected } ?: linked.firstOrNull()
    }

    // Resolve current Ustaz record (matches linkedUstazName or fullName)
    fun currentUstazProfile(ustazAll: List<Ustaz>): Ustaz? {
        val u = _currentUser.value ?: return null
        val target = u.linkedUstazName.ifBlank { u.fullName }
        return ustazAll.firstOrNull {
            it.namaLengkap.equals(target, ignoreCase = true) ||
                it.namaLengkap.contains(target, ignoreCase = true) ||
                target.contains(it.namaLengkap, ignoreCase = true)
        }
    }

    // Returns Santri visible & manageable by current user role
    fun santriForCurrentRole(allSantri: List<Santri>, allUstaz: List<Ustaz>): List<Santri> {
        val role = currentRole.value
        return when (role) {
            UserRole.WALI_SANTRI -> {
                val ids = linkedSantriIdsForCurrent()
                allSantri.filter { it.id in ids }
            }
            UserRole.USTAZ -> {
                val uProfile = currentUstazProfile(allUstaz)
                val uName = _currentUser.value?.linkedUstazName?.ifBlank { _currentUser.value?.fullName.orEmpty() }.orEmpty()
                allSantri.filter { s ->
                    (uProfile != null && (s.ustazPengampuId == uProfile.id || s.kelompokKajian.equals(uProfile.kelompokKajian, ignoreCase = true))) ||
                        (uName.isNotBlank() && s.ustazPengampuNama.equals(uName, ignoreCase = true))
                }
            }
            UserRole.ALUMNI, UserRole.JAMAAH -> emptyList()
            else -> allSantri
        }
    }

    // Actions — Education
    fun addSantri(item: Santri) = runAction { actor ->
        repo.addSantri(actor, item).onSuccess {
            if (RoleAccess.canManageUsers(UserRole.fromCode(actor.roleCode))) {
                viewModelScope.launch { cloudRepo.upsertSingleSantriLookup(item) }
            }
        }.map { "Santri ${item.namaLengkap} ditambahkan & disinkronkan." }
    }
    fun updateSantri(item: Santri) = runAction { actor ->
        repo.updateSantri(actor, item).onSuccess {
            if (RoleAccess.canManageUsers(UserRole.fromCode(actor.roleCode))) {
                viewModelScope.launch { cloudRepo.upsertSingleSantriLookup(item) }
            }
        }.map { "Data santri diperbarui & disinkronkan." }
    }
    fun deactivateSantri(item: Santri) = runAction { actor ->
        repo.deactivateSantri(actor, item).onSuccess {
            if (RoleAccess.canManageUsers(UserRole.fromCode(actor.roleCode))) {
                viewModelScope.launch { cloudRepo.upsertSingleSantriLookup(item.copy(status = "Tidak Aktif")) }
            }
        }.map { "Status santri dinonaktifkan." }
    }
    fun graduateSantriToAlumni(santri: Santri, tahunLulus: String, pekerjaan: String, kota: String) = runAction { actor ->
        repo.graduateSantriToAlumni(actor, santri, tahunLulus, pekerjaan, kota)
            .map { "${santri.namaLengkap} berhasil diluluskan ke data Alumni." }
    }

    fun addUstaz(item: Ustaz) = runAction { actor ->
        repo.addUstaz(actor, item).onSuccess {
            if (RoleAccess.canManageUsers(UserRole.fromCode(actor.roleCode))) {
                viewModelScope.launch { cloudRepo.upsertUstazToCloud(item) }
            }
        }.map { "Data ustaz ditambahkan & disinkronkan." }
    }
    fun toggleUstazActive(item: Ustaz) = runAction { actor ->
        repo.toggleUstazActive(actor, item).onSuccess {
            if (RoleAccess.canManageUsers(UserRole.fromCode(actor.roleCode))) {
                viewModelScope.launch { cloudRepo.upsertUstazToCloud(item.copy(isActive = !item.isActive)) }
            }
        }.map { "Status ustaz diperbarui." }
    }

    fun recordAbsensi(santri: Santri, tanggal: String, sesi: String, status: String, catatan: String) = runAction { actor ->
        repo.recordAbsensi(
            actor,
            Absensi(
                santriId = santri.id, santriNama = santri.namaLengkap, nis = santri.nis,
                kelas = santri.kelas, kelompokKajian = santri.kelompokKajian,
                tanggal = tanggal, sesi = sesi, status = status, keterangan = catatan, pencatat = actor.fullName
            )
        ).onSuccess {
            val docKey = sanitizeFirestoreId("abs_${tanggal}_${sesi}_${santri.nis}")
            val details = listOf(
                "Santri" to "${santri.namaLengkap} (${santri.nis})",
                "Kelas / Kajian" to "${santri.kelas} • ${santri.kelompokKajian}",
                "Tanggal / Sesi" to "$tanggal • $sesi",
                "Status" to status,
                "Catatan" to catatan.ifBlank { "-" },
                "Pencatat" to actor.fullName
            )
            pushOperationalAndDispatch(
                collection = CloudCollections.ABSENSI,
                docKey = docKey,
                santriNis = santri.nis,
                title = "Absensi ${santri.namaLengkap}",
                status = status,
                category = sesi,
                dateIso = tanggal,
                tabName = "Absensi",
                keyField = "Kunci",
                headers = WorkspaceDirectoryMapper.absensiHeaders,
                row = listOf(docKey, tanggal, sesi, santri.nis, santri.namaLengkap, santri.kelas, status, catatan, actor.fullName),
                emailCategory = "WALI",
                waliNisForEmail = santri.nis,
                ustazEmailCopy = actor.email.takeIf { actor.roleCode == UserRole.USTAZ.code },
                subject = "Absensi $status: ${santri.namaLengkap} ($sesi)",
                details = details
            )
        }.map { "Absensi ${santri.namaLengkap} tercatat ($status)." }
    }

    fun addPerizinan(santri: Santri, tglKeluar: String, jamKeluar: String, tglKembali: String, jamKembali: String, alasan: String, pj: String) = runAction { actor ->
        repo.addPerizinan(
            actor,
            Perizinan(
                santriId = santri.id, santriNama = santri.namaLengkap, nis = santri.nis,
                tanggalPengajuan = Formatters.todayIso(), tanggalKeluar = tglKeluar, jamKeluar = jamKeluar,
                tanggalKembali = tglKembali, jamKembali = jamKembali, alasan = alasan, penanggungJawab = pj
            )
        ).onSuccess {
            val docKey = sanitizeFirestoreId("iz_${Formatters.todayIso()}_${santri.nis}_${System.currentTimeMillis() % 10000}")
            pushOperationalAndDispatch(
                collection = CloudCollections.PERIZINAN,
                docKey = docKey,
                santriNis = santri.nis,
                title = "Izin ${santri.namaLengkap}",
                status = "Menunggu",
                category = "Perizinan",
                dateIso = tglKeluar,
                emailCategory = "WALI",
                waliNisForEmail = santri.nis,
                subject = "Pengajuan Izin: ${santri.namaLengkap}",
                details = listOf(
                    "Santri" to "${santri.namaLengkap} (${santri.nis})",
                    "Keluar" to "$tglKeluar $jamKeluar",
                    "Kembali" to "$tglKembali $jamKembali",
                    "Alasan" to alasan,
                    "Status" to "Menunggu"
                )
            )
        }.map { "Pengajuan izin tersimpan." }
    }

    fun updatePerizinanStatus(item: Perizinan, newStatus: String) = runAction { actor ->
        repo.updatePerizinanStatus(actor, item, newStatus).onSuccess {
            when (newStatus) {
                "Disetujui" -> PerizinanReminderReceiver.scheduleForPerizinan(app, item.copy(status = newStatus))
                "Sudah Kembali", "Ditolak" -> PerizinanReminderReceiver.cancelForPerizinan(app, item.id)
            }
            pushOperationalAndDispatch(
                collection = CloudCollections.PERIZINAN,
                docKey = sanitizeFirestoreId("iz_${item.tanggalPengajuan}_${item.nis}_${item.id}"),
                santriNis = item.nis,
                title = "Izin ${item.santriNama}",
                status = newStatus,
                category = "Perizinan",
                dateIso = item.tanggalKeluar,
                emailCategory = "WALI",
                waliNisForEmail = item.nis,
                subject = "Keputusan Izin $newStatus: ${item.santriNama}",
                details = listOf(
                    "Santri" to "${item.santriNama} (${item.nis})",
                    "Status Baru" to newStatus,
                    "Alasan" to item.alasan,
                    "Diputuskan Oleh" to actor.fullName
                )
            )
        }.map { "Status izin diperbarui: $newStatus." }
    }

    fun addPembinaan(santri: Santri, jenis: String, tingkat: String, kronologi: String, tindakan: String) = runAction { actor ->
        repo.addPembinaan(
            actor,
            Pembinaan(
                santriId = santri.id, santriNama = santri.namaLengkap,
                jenisPelanggaran = jenis, tingkat = tingkat, tanggal = Formatters.todayIso(),
                kronologi = kronologi, tindakan = tindakan, petugas = actor.fullName
            )
        ).map { "Catatan pembinaan disimpan." }
    }

    fun completePembinaan(item: Pembinaan, tindakLanjut: String) = runAction { actor ->
        repo.completePembinaan(actor, item, tindakLanjut).map { "Pembinaan ditandai selesai." }
    }

    // Kajian Kitab Kuning
    fun addKitab(
        nama: String,
        pengarang: String,
        bidang: String,
        tingkatan: String,
        ustaz: String,
        kelompok: String,
        jadwal: String,
        jenisPembelajaran: String = "Dikaji & Dihafal",
        sourceUrl: String = "",
        judulArab: String = "",
        mazhab: String = "SYAFIYYAH",
        syncToBahtsul: Boolean = true
    ) = runAction { actor ->
        val cleanUrl = sourceUrl.trim().takeIf { it.startsWith("https://") }.orEmpty()
        val entity = Kitab(
            namaKitab = nama,
            pengarang = pengarang,
            bidang = bidang,
            tingkatan = tingkatan,
            ustazPengampu = ustaz,
            kelompokKajian = kelompok,
            jadwal = jadwal,
            jenisPembelajaran = jenisPembelajaran,
            sourceUrl = cleanUrl,
            judulArab = judulArab.trim(),
            mazhab = mazhab.ifBlank { "SYAFIYYAH" }
        )
        repo.addKitab(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.KITAB,
                        CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                    )
                    if (syncToBahtsul && RoleAccess.canManageKitab(UserRole.fromCode(actor.roleCode))) {
                        runCatching {
                            com.example.bahtsul.data.BahtsulRepository(app).syncFromKajianKitab(
                                actor = cp,
                                namaKitab = nama,
                                judulArab = judulArab,
                                pengarang = pengarang,
                                bidang = bidang,
                                mazhab = entity.mazhab,
                                sourceUrl = cleanUrl
                            )
                        }
                    }
                }
            }
        }.map { "Kitab $nama ($jenisPembelajaran) ditambahkan & disinkronkan." }
    }

    fun addMateri(kitab: Kitab, bab: String, judul: String, halaman: String, bait: String, ringkasan: String, progres: Int) = runAction { actor ->
        val entity = MateriKajian(
            kitabId = kitab.id,
            kitabNama = kitab.namaKitab,
            bab = bab,
            judulMateri = judul,
            halaman = halaman,
            baitBagian = bait,
            tanggal = Formatters.todayIso(),
            ustazNama = actor.fullName,
            ringkasan = ringkasan,
            progresPersen = progres.coerceIn(0, 100)
        )
        repo.addMateri(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.MATERI,
                        CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "Materi kajian disimpan & disinkronkan." }
    }

    fun addHafalan(
        santri: Santri,
        kitab: Kitab,
        bab: String,
        target: String,
        hasil: String,
        kelancaran: Int,
        bacaan: Int,
        matan: Int,
        pemahaman: Int,
        menjelaskan: Int,
        status: String,
        catatan: String
    ) = runAction { actor ->
        val avg = (kelancaran + bacaan + matan + pemahaman + menjelaskan) / 5
        val predikat = Formatters.predikatNilai(avg)
        val entity = HafalanKitab(
            santriId = santri.id, santriNama = santri.namaLengkap, nis = santri.nis,
            kitabId = kitab.id, kitabNama = kitab.namaKitab, babBagian = bab,
            targetHafalan = target, hasilHafalan = hasil, tanggalSetoran = Formatters.todayIso(),
            ustazPemeriksa = actor.fullName, nilai = avg, catatan = catatan, status = status,
            kelancaran = kelancaran, ketepatanBacaan = bacaan, ketepatanMatan = matan,
            pemahaman = pemahaman, kemampuanMenjelaskan = menjelaskan, predikat = predikat
        )
        repo.addHafalan(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    val recipients = resolveWaliUidsForSantri(santri.nis, santri.noHpWali)
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.HAFALAN,
                        CloudPayloadMapper.toRecord(entity, cp.uid, recipients, actor.fullName)
                    )
                }
            }
            pushOperationalAndDispatch(
                collection = CloudCollections.HAFALAN,
                docKey = CloudPayloadMapper.hafalanKey(entity),
                santriNis = santri.nis,
                title = "${kitab.namaKitab} - ${santri.namaLengkap}",
                status = status,
                category = predikat,
                nominal = avg.toLong(),
                dateIso = Formatters.todayIso(),
                skipCloudUpsert = true,
                emailCategory = "WALI",
                waliNisForEmail = santri.nis,
                ustazEmailCopy = actor.email.takeIf { actor.roleCode == UserRole.USTAZ.code },
                subject = "Setoran Hafalan: ${santri.namaLengkap} ($predikat)",
                details = listOf(
                    "Santri" to "${santri.namaLengkap} (${santri.nis})",
                    "Kitab / Bab" to "${kitab.namaKitab} • $bab",
                    "Target" to target,
                    "Nilai / Predikat" to "$avg ($predikat)",
                    "Ustaz Pemeriksa" to actor.fullName,
                    "Catatan" to catatan.ifBlank { "-" }
                )
            )
        }.map { "Setoran hafalan tercatat • Nilai $avg ($predikat)." }
    }

    // Finance
    fun addOperationalTx(tipe: String, kategori: String, keterangan: String, nominal: Long, metode: String) = runAction { actor ->
        repo.addOperationalTx(actor, tipe, kategori, keterangan, nominal, metode).map { trxNo ->
            "Transaksi $trxNo tercatat di Kas Operasional."
        }
    }

    fun voidTransaction(tx: FinanceTransaction, reason: String) = runAction { actor ->
        repo.voidTransaction(actor, tx, reason).map { "Transaksi ${tx.nomorTransaksi} dibatalkan (audit tercatat)." }
    }

    fun generateBulkBills(
        judul: String,
        jenis: String,
        periode: String,
        nominal: Long,
        komponenBulanan: Long = 0,
        komponenUangMakan: Long = 0,
        komponenUangJajan: Long = 0
    ) = runAction { actor ->
        val actives = santriList.value.filter { it.status == "Aktif" }
        val today = Formatters.todayIso()
        repo.generateBulkBills(actor, judul, jenis, periode, nominal, komponenBulanan, komponenUangMakan, komponenUangJajan)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        actives.forEach { s ->
                            val bill = StudentBill(
                                santriId = s.id, santriNama = s.namaLengkap, nis = s.nis,
                                judulTagihan = judul, jenis = jenis, bulanPeriode = periode,
                                nominal = nominal,
                                komponenBulanan = komponenBulanan,
                                komponenUangMakan = komponenUangMakan,
                                komponenUangJajan = komponenUangJajan,
                                terbayar = 0, status = "Belum Lunas", jatuhTempo = today,
                                statusVerifikasi = "BELUM_BAYAR"
                            )
                            val recipients = resolveWaliUidsForSantri(s.nis, s.noHpWali)
                            cloudRepo.upsertOperationalRecord(
                                CloudCollections.BILLS,
                                CloudPayloadMapper.toRecord(bill, cp.uid, recipients, actor.fullName)
                            )
                        }
                    }
                }
            }
            .map { count ->
                "Berhasil membuat $count tagihan & mengirimkan ke akun Wali Santri."
            }
    }

    fun createSingleBill(
        santri: Santri,
        judul: String,
        periode: String,
        komponenBulanan: Long,
        komponenUangMakan: Long,
        komponenUangJajan: Long
    ) = runAction { actor ->
        val total = komponenBulanan + komponenUangMakan + komponenUangJajan
        val entity = StudentBill(
            santriId = santri.id, santriNama = santri.namaLengkap, nis = santri.nis,
            judulTagihan = judul, jenis = "Bulanan", bulanPeriode = periode,
            nominal = total,
            komponenBulanan = komponenBulanan,
            komponenUangMakan = komponenUangMakan,
            komponenUangJajan = komponenUangJajan,
            terbayar = 0, status = "Belum Lunas", jatuhTempo = Formatters.todayIso(),
            statusVerifikasi = "BELUM_BAYAR"
        )
        repo.createSingleBill(actor, santri, judul, periode, komponenBulanan, komponenUangMakan, komponenUangJajan)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        val recipients = resolveWaliUidsForSantri(santri.nis, santri.noHpWali)
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.BILLS,
                            CloudPayloadMapper.toRecord(entity, cp.uid, recipients, actor.fullName)
                        )
                    }
                }
            }
            .map { "Tagihan bulanan ${santri.namaLengkap} dibuat & dikirim ke Wali Santri." }
    }

    fun submitBillProof(bill: StudentBill, buktiUri: String, catatan: String) = runAction { actor ->
        repo.submitBillProof(actor, bill, buktiUri, catatan)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        val updated = bill.copy(
                            buktiBayarUri = buktiUri,
                            statusVerifikasi = "MENUNGGU",
                            tanggalKirimBukti = Formatters.todayIso(),
                            catatanPembayaran = catatan
                        )
                        val recipients = resolveWaliUidsForSantri(bill.nis).ifEmpty { listOf(cp.uid) }
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.BILLS,
                            CloudPayloadMapper.toRecord(updated, cp.uid, recipients, actor.fullName)
                        )
                    }
                }
            }
            .map { "Bukti pembayaran terkirim. Menunggu verifikasi Admin Terpadu." }
    }

    fun rejectBillProof(bill: StudentBill, alasan: String) = runAction { actor ->
        repo.rejectBillProof(actor, bill, alasan)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        val updated = bill.copy(
                            statusVerifikasi = "DITOLAK",
                            verifikasiOleh = actor.fullName,
                            catatanPembayaran = alasan
                        )
                        val recipients = resolveWaliUidsForSantri(bill.nis)
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.BILLS,
                            CloudPayloadMapper.toRecord(updated, cp.uid, recipients, actor.fullName)
                        )
                    }
                }
            }
            .map { "Bukti pembayaran ditolak." }
    }

    fun payBill(bill: StudentBill, amount: Long, metode: String) = runAction { actor ->
        repo.payStudentBill(actor, bill, amount, metode)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        val newPaid = bill.terbayar + amount
                        val newStatus = if (newPaid >= bill.nominal) "Lunas" else "Sebagian"
                        val updated = bill.copy(
                            terbayar = newPaid,
                            status = newStatus,
                            statusVerifikasi = "TERVERIFIKASI",
                            verifikasiOleh = actor.fullName
                        )
                        val recipients = resolveWaliUidsForSantri(bill.nis)
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.BILLS,
                            CloudPayloadMapper.toRecord(updated, cp.uid, recipients, actor.fullName)
                        )
                    }
                }
            }
            .map { trxNo ->
                showReceipt(
                    ReceiptPreviewData(
                        title = "Kuitansi Pembayaran Santri",
                        nomorKuitansi = trxNo,
                        namaPihak = "${bill.santriNama} (${bill.nis})",
                        tanggal = Formatters.formatDateId(Formatters.todayIso()),
                        nominal = amount,
                        tujuan = bill.judulTagihan,
                        metode = metode,
                        petugas = actor.fullName
                    )
                )
                "Pembayaran berhasil • Kuitansi $trxNo."
            }
    }

    // Zakat
    fun addZakatReceipt(nama: String, hp: String, kategoriUtama: String, jenis: String, bentuk: String, nominal: Long, metode: String, catatan: String) = runAction { actor ->
        val trxNo = Formatters.generateTrxNumber("ZKT")
        val today = Formatters.todayIso()
        val receipt = ZakatReceipt(
            nomorTransaksi = trxNo, namaMuzaki = nama, noHp = hp, kategoriUtama = kategoriUtama,
            jenisZakat = jenis, bentuk = bentuk, nominal = nominal, tahunPeriode = today.take(4),
            tanggal = today, metode = metode, petugas = actor.fullName, catatan = catatan
        )
        repo.addZakatReceipt(actor, receipt).map {
            showReceipt(
                ReceiptPreviewData(
                    title = "Kuitansi Penerimaan $kategoriUtama",
                    nomorKuitansi = trxNo,
                    namaPihak = nama,
                    tanggal = Formatters.formatDateId(today),
                    nominal = nominal,
                    tujuan = "$jenis (Dana Terpisah Zakat)",
                    metode = metode,
                    petugas = actor.fullName,
                    note = catatan
                )
            )
            "Zakat diterima dari $nama."
        }
    }

    fun addMustahik(nama: String, alamat: String, hp: String, asnaf: String, kondisi: String) = runAction { actor ->
        repo.addMustahik(actor, Mustahik(nama = nama, alamat = alamat, noHp = hp, asnaf = asnaf, kondisi = kondisi, tanggalPendataan = Formatters.todayIso(), petugas = actor.fullName))
            .map { "Mustahik $nama ($asnaf) ditambahkan." }
    }

    fun addZakatDistribution(penerima: String, asnaf: String, jenis: String, nominal: Long, tujuan: String) = runAction { actor ->
        repo.addZakatDistribution(
            actor,
            ZakatDistribution(
                nomorPenyaluran = Formatters.generateTrxNumber("SZK"), tanggal = Formatters.todayIso(),
                penerimaNama = penerima, asnaf = asnaf, jenisZakat = jenis, nominal = nominal,
                tujuan = tujuan, petugas = actor.fullName
            )
        ).map { "Penyaluran zakat kepada $penerima tercatat." }
    }

    // Shodaqoh
    fun addShodaqohReceipt(nama: String, isAnonim: Boolean, hp: String, kategori: String, nominal: Long, metode: String, peruntukan: String) = runAction { actor ->
        val trxNo = Formatters.generateTrxNumber("SDQ")
        val today = Formatters.todayIso()
        val displayName = if (isAnonim) "Hamba Allah" else nama.ifBlank { "Hamba Allah" }
        val receipt = ShodaqohReceipt(
            nomorTransaksi = trxNo, namaDonatur = displayName, isAnonim = isAnonim,
            noHp = if (isAnonim) "" else hp, kategori = kategori, nominal = nominal,
            tanggal = today, metode = metode, petugas = actor.fullName, peruntukan = peruntukan
        )
        repo.addShodaqohReceipt(actor, receipt).map {
            showReceipt(
                ReceiptPreviewData(
                    title = "Kuitansi Penerimaan Shodaqoh",
                    nomorKuitansi = trxNo,
                    namaPihak = displayName,
                    tanggal = Formatters.formatDateId(today),
                    nominal = nominal,
                    tujuan = "$kategori — $peruntukan",
                    metode = metode,
                    petugas = actor.fullName
                )
            )
            "Shodaqoh tercatat (Dana Terpisah)."
        }
    }

    // Dana Pembangunan
    fun addDevProject(nama: String, kategori: String, deskripsi: String, target: Long, targetSelesai: String) = runAction { actor ->
        repo.addDevProject(
            actor,
            DevelopmentProject(
                namaProgram = nama, kategori = kategori, deskripsi = deskripsi,
                targetAnggaran = target, tanggalMulai = Formatters.todayIso(), targetSelesai = targetSelesai
            )
        ).map { "Program pembangunan $nama ditambahkan." }
    }

    fun updateProjectProgress(project: DevelopmentProject, progress: Int, status: String) = runAction { actor ->
        repo.updateProjectProgress(actor, project, progress, status).map { "Progres pembangunan diperbarui." }
    }

    fun addDevDonation(project: DevelopmentProject, nama: String, jenisDonatur: String, hp: String, nominal: Long, metode: String, peruntukan: String) = runAction { actor ->
        val trxNo = Formatters.generateTrxNumber("PMB")
        val today = Formatters.todayIso()
        val displayDonor = if (jenisDonatur == "Anonim") "Hamba Allah" else nama.ifBlank { "Hamba Allah" }
        repo.addDevDonation(
            actor,
            DevelopmentDonation(
                nomorTransaksi = trxNo, projectId = project.id, projectNama = project.namaProgram,
                namaDonatur = displayDonor, jenisDonatur = jenisDonatur,
                noHp = if (jenisDonatur == "Anonim") "" else hp, tanggal = today,
                nominal = nominal, metode = metode, petugas = actor.fullName, peruntukan = peruntukan
            )
        ).map {
            showReceipt(
                ReceiptPreviewData(
                    title = "Kuitansi Donasi Pembangunan",
                    nomorKuitansi = trxNo,
                    namaPihak = displayDonor,
                    tanggal = Formatters.formatDateId(today),
                    nominal = nominal,
                    tujuan = "${project.namaProgram} — $peruntukan",
                    metode = metode,
                    petugas = actor.fullName,
                    note = "Dana terikat khusus program ${project.namaProgram}"
                )
            )
            "Donasi pembangunan tercatat."
        }
    }

    fun addDevExpense(project: DevelopmentProject, kategori: String, uraian: String, vendor: String, nominal: Long, metode: String) = runAction { actor ->
        val trxNo = Formatters.generateTrxNumber("KMB")
        repo.addDevExpense(
            actor,
            DevelopmentExpense(
                nomorTransaksi = trxNo, projectId = project.id, projectNama = project.namaProgram,
                kategori = kategori, uraian = uraian, vendor = vendor, nominal = nominal,
                tanggal = Formatters.todayIso(), metode = metode, petugas = actor.fullName,
                disetujuiPimpinan = actor.roleCode == UserRole.PIMPINAN.code || actor.roleCode == UserRole.SUPER_ADMIN.code
            )
        ).map { "Pengeluaran pembangunan dicatat." }
    }

    fun approveDevExpense(expense: DevelopmentExpense) = runAction { actor ->
        repo.approveDevExpense(actor, expense).map { "Pengeluaran disetujui Pimpinan." }
    }

    // Prayer Personal Settings (strictly per userId + optional Cloud Firestore sync!)
    fun updatePrayerSettings(newSettings: PersonalPrayerSettings, autoSyncOnline: Boolean = false, syncToCloud: Boolean = true) {
        viewModelScope.launch {
            val uid = _currentUser.value?.id ?: 0
            val stamped = newSettings.copy(lastUpdatedLabel = Formatters.nowTimestampLabel())
            prefs.savePrayerSettings(uid, stamped)
            AdzanAlarmReceiver.scheduleForUser(app, stamped)
            if (syncToCloud && _cloudProfile.value != null) {
                pushPrayerSettingsToCloudInternal(uid, stamped, showToast = false)
            }
            if (autoSyncOnline) {
                syncOnlineTimeAndPrayer(silent = false, overrideSettings = stamped)
            } else {
                showMessage("Jadwal sholat & alarm diperbarui untuk ${stamped.city}.")
            }
        }
    }

    fun syncPrayerSettingsToCloud() {
        viewModelScope.launch {
            val uid = _currentUser.value?.id ?: 0
            val cur = prefs.observePrayerSettings(uid).first()
            pushPrayerSettingsToCloudInternal(uid, cur, showToast = true)
        }
    }

    private suspend fun pushPrayerSettingsToCloudInternal(localUserId: Int, s: PersonalPrayerSettings, showToast: Boolean) {
        val cp = _cloudProfile.value
        if (cp == null) {
            if (showToast) showMessage("Masuk dengan akun Google untuk menyinkronkan pengaturan adzan.")
            return
        }
        cloudRepo.savePrayerPreferences(
            CloudPrayerPreferences(
                uid = cp.uid,
                province = s.province,
                city = s.city,
                district = s.district,
                latitude = s.latitude,
                longitude = s.longitude,
                timezoneId = s.timezoneId,
                calculationMethod = s.calculationMethod,
                asrMethod = s.asrMethod,
                hijriAdjustment = s.hijriAdjustment,
                hijriAutoMaghrib = s.hijriAutoMaghrib,
                alarmSubuh = s.alarmSubuh,
                alarmDzuhur = s.alarmDzuhur,
                alarmAshar = s.alarmAshar,
                alarmMaghrib = s.alarmMaghrib,
                alarmIsya = s.alarmIsya,
                reminderMinutes = s.reminderMinutes,
                soundMode = s.soundMode,
                customAdzanName = s.customAdzanName
            )
        ).onSuccess {
            val stamped = s.copy(lastCloudPrayerSync = Formatters.nowTimestampLabel())
            prefs.savePrayerSettings(localUserId, stamped)
            if (showToast) showMessage("Pengaturan adzan & kota tersinkron ke akun Google.")
        }.onFailure { err ->
            if (showToast) showMessage("Gagal sinkron pengaturan ke cloud: ${err.message}")
        }
    }

    fun markCalendarSynced(prayerLabel: String) {
        viewModelScope.launch {
            val uid = _currentUser.value?.id ?: 0
            val cur = prefs.observePrayerSettings(uid).first()
            val stamped = cur.copy(lastCalendarSyncLabel = "$prayerLabel • ${Formatters.nowTimestampLabel()}")
            prefs.savePrayerSettings(uid, stamped)
        }
    }

    fun syncOnlineTimeAndPrayer(
        silent: Boolean = false,
        overrideSettings: PersonalPrayerSettings? = null
    ) {
        if (_isSyncingTimePrayer.value) return
        viewModelScope.launch {
            _isSyncingTimePrayer.value = true
            try {
                val uid = _currentUser.value?.id ?: 0
                val base = overrideSettings ?: prefs.observePrayerSettings(uid).first()
                val prevOffset = Formatters.getServerTimeOffsetMs()
                val result = OnlineTimeAndPrayerService.syncAll(base, prevOffset)

                Formatters.setServerTimeOffsetMs(result.timeOffsetMs)
                prefs.saveGoogleTimeSync(result.timeOffsetMs, result.googleTimeSynced)

                val timings = result.prayerTimings
                val hijri = result.hijri
                val updated = base.copy(
                    googleTimeSynced = result.googleTimeSynced,
                    syncedHijriDate = hijri?.formatted ?: base.syncedHijriDate,
                    syncedHijriBaseIso = if (hijri != null) result.hijriBaseIso else base.syncedHijriBaseIso,
                    hijriSource = hijri?.source ?: base.hijriSource,
                    syncedPrayerDateIso = timings?.dateIso ?: base.syncedPrayerDateIso,
                    syncedImsak = timings?.imsak ?: base.syncedImsak,
                    syncedSubuh = timings?.subuh ?: base.syncedSubuh,
                    syncedTerbit = timings?.terbit ?: base.syncedTerbit,
                    syncedDzuhur = timings?.dzuhur ?: base.syncedDzuhur,
                    syncedAshar = timings?.ashar ?: base.syncedAshar,
                    syncedMaghrib = timings?.maghrib ?: base.syncedMaghrib,
                    syncedIsya = timings?.isya ?: base.syncedIsya,
                    prayerSource = if (timings != null) result.prayerSource else base.prayerSource,
                    lastUpdatedLabel = result.syncedAtLabel
                )
                prefs.savePrayerSettings(uid, updated)
                AdzanAlarmReceiver.scheduleForUser(app, updated)

                if (!silent) {
                    if (result.errorSummary == null) {
                        val hijriLabel = hijri?.formatted?.let { " • $it" }.orEmpty()
                        showMessage("Sinkron berhasil: ${Formatters.formatDateId(result.todayIso)}$hijriLabel (${updated.city}).")
                    } else {
                        showMessage(result.errorSummary)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (!silent) showMessage("Gagal sinkron online. Menggunakan waktu & jadwal lokal.")
            } finally {
                _isSyncingTimePrayer.value = false
            }
        }
    }

    // Dakwah
    fun addQuote(
        judul: String,
        kutipan: String,
        sumber: String,
        ref: String,
        penjelasan: String,
        imageUri: String = "",
        templateId: String = "EMERALD"
    ) = runAction { actor ->
        val entity = DailyQuote(
            judul = judul,
            kutipan = kutipan,
            sumber = sumber,
            referensi = ref,
            penjelasan = penjelasan,
            tanggal = Formatters.todayIso(),
            imageUri = imageUri,
            templateId = templateId
        )
        repo.addQuote(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.QUOTES,
                        CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "Quote Islami diterbitkan & dikirim ke seluruh akun." }
    }

    fun updateQuote(
        existing: DailyQuote,
        judul: String,
        kutipan: String,
        sumber: String,
        ref: String,
        penjelasan: String,
        imageUri: String = "",
        templateId: String = "EMERALD"
    ) = runAction { actor ->
        val updated = existing.copy(
            judul = judul,
            kutipan = kutipan,
            sumber = sumber,
            referensi = ref,
            penjelasan = penjelasan,
            imageUri = imageUri,
            templateId = templateId
        )
        repo.updateQuote(actor, updated).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    val oldKey = CloudPayloadMapper.quoteKey(existing)
                    val newKey = CloudPayloadMapper.quoteKey(updated)
                    if (oldKey != newKey) {
                        cloudRepo.deleteOperationalRecord(CloudCollections.QUOTES, oldKey)
                    }
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.QUOTES,
                        CloudPayloadMapper.toRecord(updated, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "Quote Islami berhasil diperbarui & disinkronkan." }
    }
    fun toggleQuoteFav(q: DailyQuote) = viewModelScope.launch { repo.toggleQuoteFav(q) }

    fun addArticle(judul: String, kategori: String, isi: String, referensi: String, isWeekly: Boolean) = runAction { actor ->
        val est = (isi.split(Regex("\\s+")).size / 180).coerceAtLeast(2)
        val entity = IslamicArticle(
            judul = judul,
            kategori = kategori,
            isi = isi,
            penulis = actor.fullName,
            referensi = referensi,
            tanggalPublikasi = Formatters.todayIso(),
            estimasiMenit = est,
            isWeekly = isWeekly
        )
        repo.addArticle(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.ARTICLES,
                        CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "Artikel mini diterbitkan & dibagikan ke seluruh akun." }
    }
    fun toggleArticleFav(a: IslamicArticle) = viewModelScope.launch { repo.toggleArticleFav(a) }

    fun addMedia(judul: String, penceramah: String, jenis: String, kategori: String, durasi: String, url: String, deskripsi: String) = runAction { actor ->
        repo.addMedia(actor, IslamicMedia(judul = judul, penceramah = penceramah, tema = kategori, jenis = jenis, kategori = kategori, durasi = durasi, mediaUrl = url, deskripsi = deskripsi, tanggalPublikasi = Formatters.todayIso()))
            .map { "Konten $jenis ditambahkan." }
    }
    fun toggleMediaFav(m: IslamicMedia) = viewModelScope.launch { repo.toggleMediaFav(m) }

    // Events, Announcements, Users, Settings
    fun addKegiatan(nama: String, tanggal: String, waktu: String, lokasi: String, pj: String, deskripsi: String, peserta: String) = runAction { actor ->
        val entity = Kegiatan(
            namaKegiatan = nama,
            tanggal = tanggal,
            waktu = waktu,
            lokasi = lokasi,
            penanggungJawab = pj,
            deskripsi = deskripsi,
            peserta = peserta
        )
        repo.addKegiatan(actor, entity)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.KEGIATAN,
                            CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                        )
                    }
                }
                pushOperationalAndDispatch(
                    collection = CloudCollections.KEGIATAN,
                    docKey = CloudPayloadMapper.kegiatanKey(entity),
                    title = nama,
                    status = "Terjadwal",
                    category = peserta,
                    dateIso = tanggal,
                    skipCloudUpsert = true,
                    details = listOf("Kegiatan" to nama, "Tanggal / Waktu" to "$tanggal • $waktu", "Lokasi" to lokasi, "Peserta" to peserta)
                )
            }
            .map { "Kegiatan ditambahkan & dikirim ke seluruh akun." }
    }

    fun addPengumuman(judul: String, isi: String, target: String) = runAction { actor ->
        val entity = Pengumuman(
            judul = judul,
            isi = isi,
            tanggal = Formatters.todayIso(),
            pembuat = actor.fullName,
            targetPenerima = target
        )
        repo.addPengumuman(actor, entity)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.PENGUMUMAN,
                            CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                        )
                    }
                }
                pushOperationalAndDispatch(
                    collection = CloudCollections.PENGUMUMAN,
                    docKey = CloudPayloadMapper.pengumumanKey(entity),
                    title = judul,
                    status = "Diterbitkan",
                    category = target,
                    dateIso = Formatters.todayIso(),
                    skipCloudUpsert = true,
                    emailCategory = "KOMUNITAS",
                    subject = "Pengumuman Baru: $judul",
                    details = listOf("Judul" to judul, "Target" to target, "Isi" to isi.take(240), "Penerbit" to actor.fullName)
                )
            }
            .map { "Pengumuman diterbitkan & dikirim ke $target." }
    }

    private val _kirimanPresetKeperluan = MutableStateFlow<String?>(null)
    val kirimanPresetKeperluan: StateFlow<String?> = _kirimanPresetKeperluan.asStateFlow()

    fun requestKirimanPreset(keperluan: String?) {
        _kirimanPresetKeperluan.value = keperluan
    }

    // Rekening Pesantren & Mutasi Auto-Sync
    fun addRekening(
        namaBank: String,
        nomorRekening: String,
        atasNama: String,
        peruntukan: String,
        catatan: String,
        tipeAkun: String = RekeningChannels.TIPE_BANK
    ) = runAction { actor ->
        val resolvedType = RekeningChannels.resolveTipeAkun(namaBank, tipeAkun)
        val entity = RekeningPesantren(
            namaBank = namaBank.trim(),
            nomorRekening = nomorRekening.trim(),
            atasNama = atasNama.trim(),
            peruntukan = peruntukan,
            catatan = catatan.trim(),
            tipeAkun = resolvedType
        )
        repo.addRekening(actor, entity).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.REKENING,
                        CloudPayloadMapper.toRecord(entity, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "$resolvedType $namaBank ($nomorRekening) ditambahkan & disinkronkan." }
    }

    fun updateRekening(
        existing: RekeningPesantren,
        namaBank: String,
        nomorRekening: String,
        atasNama: String,
        peruntukan: String,
        catatan: String,
        tipeAkun: String = existing.tipeAkun
    ) = runAction { actor ->
        val resolvedType = RekeningChannels.resolveTipeAkun(namaBank, tipeAkun)
        val updated = existing.copy(
            namaBank = namaBank.trim(),
            nomorRekening = nomorRekening.trim(),
            atasNama = atasNama.trim(),
            peruntukan = peruntukan,
            catatan = catatan.trim(),
            tipeAkun = resolvedType
        )
        repo.updateRekening(actor, existing, namaBank, nomorRekening, atasNama, peruntukan, catatan, resolvedType)
            .onSuccess {
                val cp = _cloudProfile.value
                if (cp != null) {
                    viewModelScope.launch {
                        if (CloudPayloadMapper.rekeningKey(existing) != CloudPayloadMapper.rekeningKey(updated)) {
                            cloudRepo.deleteOperationalRecord(CloudCollections.REKENING, CloudPayloadMapper.rekeningKey(existing))
                        }
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.REKENING,
                            CloudPayloadMapper.toRecord(updated, cp.uid, actor.fullName)
                        )
                    }
                }
            }
            .map { "$resolvedType ${namaBank.trim()} (${nomorRekening.trim()}) berhasil diperbarui." }
    }

    fun toggleRekeningActive(item: RekeningPesantren) = runAction { actor ->
        val updated = item.copy(isActive = !item.isActive)
        repo.toggleRekeningActive(actor, item).onSuccess {
            val cp = _cloudProfile.value
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.REKENING,
                        CloudPayloadMapper.toRecord(updated, cp.uid, actor.fullName)
                    )
                }
            }
        }.map { "Status rekening ${item.namaBank} diperbarui." }
    }

    fun deleteRekening(item: RekeningPesantren) = runAction { actor ->
        repo.deleteRekening(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.REKENING, CloudPayloadMapper.rekeningKey(item))
            }
        }.map { "Rekening ${item.namaBank} dihapus." }
    }

    fun recordMutasiDanSinkron(rekening: RekeningPesantren, nominal: Long, pengirim: String, kodeReferensi: String) = runAction { actor ->
        repo.recordMutasiDanSinkron(actor, rekening, nominal, pengirim, kodeReferensi)
    }

    // Kiriman Uang (Kirim Uang Anak / Zakat / Shodaqoh)
    fun addKirimanUang(
        keperluan: String,
        santri: Santri?,
        jenis: String,
        nominal: Long,
        nominalBulanan: Long = 0L,
        nominalUangMakan: Long = 0L,
        metode: String,
        rekening: RekeningPesantren? = null,
        catatan: String,
        buktiUri: String
    ) = runAction { actor ->
        val rekLabel = rekening?.let { "${it.namaBank} • ${it.nomorRekening} (${it.atasNama})" }.orEmpty()
        repo.addKirimanUang(
            actor,
            KirimanUang(
                nomorKiriman = "",
                santriId = santri?.id ?: 0,
                santriNama = santri?.namaLengkap ?: "Pondok Pesantren Riyadlul Muttaqien",
                nis = santri?.nis ?: when (UserRole.fromCode(actor.roleCode)) {
                    UserRole.ALUMNI -> "ALUMNI"
                    UserRole.JAMAAH -> "JAMAAH"
                    UserRole.USTAZ -> "USTAZ"
                    UserRole.PIMPINAN -> "PIMPINAN"
                    else -> "UMUM"
                },
                waliUserId = actor.id,
                waliNama = actor.fullName,
                keperluan = keperluan,
                jenisKiriman = jenis,
                nominal = nominal,
                nominalBulanan = nominalBulanan,
                nominalUangMakan = nominalUangMakan,
                tanggal = Formatters.todayIso(),
                metode = rekening?.let { "Transfer ${it.namaBank}" } ?: metode,
                rekeningId = rekening?.id ?: 0,
                rekeningTujuan = rekLabel,
                catatan = catatan,
                buktiUri = buktiUri,
                status = "Menunggu"
            )
        ).onSuccess { (nomor, autoConfirmed) ->
            val st = if (autoConfirmed) "Diterima" else "Menunggu"
            val cp = _cloudProfile.value
            val entity = KirimanUang(
                nomorKiriman = nomor,
                santriId = santri?.id ?: 0,
                santriNama = santri?.namaLengkap ?: "Pondok Pesantren Riyadlul Muttaqien",
                nis = santri?.nis ?: actor.roleCode,
                waliUserId = actor.id,
                waliNama = actor.fullName,
                keperluan = keperluan,
                jenisKiriman = jenis,
                nominal = nominal,
                nominalBulanan = nominalBulanan,
                nominalUangMakan = nominalUangMakan,
                tanggal = Formatters.todayIso(),
                metode = rekening?.let { "Transfer ${it.namaBank}" } ?: metode,
                rekeningId = rekening?.id ?: 0,
                rekeningTujuan = rekLabel,
                sudahMasukRekening = autoConfirmed,
                catatan = catatan,
                buktiUri = buktiUri,
                status = st
            )
            if (cp != null) {
                viewModelScope.launch {
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.KIRIMAN_UANG,
                        CloudPayloadMapper.toKirimanSummaryRecord(entity, cp.uid, actor.email.ifBlank { cp.email }, actor.fullName)
                    )
                }
            }
            pushOperationalAndDispatch(
                collection = CloudCollections.KIRIMAN_UANG,
                docKey = sanitizeFirestoreId(nomor),
                ownerEmail = actor.email,
                santriNis = santri?.nis ?: actor.roleCode,
                title = "$keperluan ($jenis) - ${santri?.namaLengkap ?: actor.fullName}",
                status = st,
                category = jenis,
                nominal = nominal,
                dateIso = Formatters.todayIso(),
                skipCloudUpsert = true,
                tabName = "KirimanUang",
                keyField = "NomorKiriman",
                headers = WorkspaceDirectoryMapper.kirimanHeaders,
                row = listOf(nomor, "-", Formatters.todayIso(), actor.fullName, keperluan, jenis, santri?.nis ?: actor.roleCode, santri?.namaLengkap ?: actor.fullName, nominal.toString(), rekening?.let { "Transfer ${it.namaBank}" } ?: metode, st, catatan),
                emailCategory = "TRANSAKSI",
                directEmailTo = actor.email,
                subject = "Bukti Kiriman $keperluan ($nomor) - $st",
                details = listOf(
                    "Nomor" to nomor,
                    "Pengirim" to "${actor.fullName} (${actor.roleCode})",
                    "Keperluan / Jenis" to "$keperluan • $jenis",
                    "Nominal" to Formatters.formatRupiah(nominal),
                    "Status" to st
                )
            )
        }.map { (nomor, autoConfirmed) ->
            if (autoConfirmed) {
                "$keperluan ($nomor) langsung TERKONFIRMASI karena dana sudah masuk rekening!"
            } else {
                "$keperluan ($nomor) terkirim beserta bukti. Menunggu konfirmasi masuk rekening."
            }
        }
    }

    /**
     * Submits a single transfer proof split automatically into isolated KirimanUang
     * transactions per child, linked via a shared batchGroupId.
     */
    fun submitMultiChildKiriman(
        keperluan: String,
        allocations: List<ChildKirimanAllocation>,
        metode: String,
        rekening: RekeningPesantren? = null,
        catatan: String,
        buktiUri: String
    ) = runAction { actor ->
        require(allocations.isNotEmpty()) { "Pilih minimal 1 anak." }
        val totalNominal = allocations.sumOf { it.nominal }
        require(totalNominal > 0L) { "Nominal kiriman harus lebih dari Rp 0." }
        require(allocations.all { it.nominal > 0L }) { "Setiap anak yang dipilih wajib memiliki nominal > Rp 0." }

        val groupId = "GRP-${Formatters.todayIso().replace("-", "")}-${(System.currentTimeMillis() % 9000 + 1000)}"
        val rekLabel = rekening?.let { "${it.namaBank} • ${it.nomorRekening} (${it.atasNama})" }.orEmpty()
        val finalMetode = rekening?.let { "Transfer ${it.namaBank}" } ?: metode
        val createdNumbers = mutableListOf<String>()
        var autoConfirmCount = 0

        for (alloc in allocations) {
            val res = repo.addKirimanUang(
                actor,
                KirimanUang(
                    nomorKiriman = "",
                    santriId = alloc.santri.id,
                    santriNama = alloc.santri.namaLengkap,
                    nis = alloc.santri.nis,
                    waliUserId = actor.id,
                    waliNama = actor.fullName,
                    keperluan = keperluan,
                    jenisKiriman = alloc.jenis,
                    nominal = alloc.nominal,
                    nominalBulanan = alloc.nominalBulanan,
                    nominalUangMakan = alloc.nominalUangMakan,
                    tanggal = Formatters.todayIso(),
                    metode = finalMetode,
                    rekeningId = rekening?.id ?: 0,
                    rekeningTujuan = rekLabel,
                    catatan = catatan.ifBlank { "Kiriman gabungan $groupId" },
                    buktiUri = buktiUri,
                    status = "Menunggu",
                    batchGroupId = groupId,
                    batchTotalNominal = totalNominal
                )
            )
            res.onSuccess { (nomor, autoConfirmed) ->
                createdNumbers.add(nomor)
                if (autoConfirmed) autoConfirmCount++
                val st = if (autoConfirmed) "Diterima" else "Menunggu"
                val cp = _cloudProfile.value
                val entity = KirimanUang(
                    nomorKiriman = nomor,
                    santriId = alloc.santri.id,
                    santriNama = alloc.santri.namaLengkap,
                    nis = alloc.santri.nis,
                    waliUserId = actor.id,
                    waliNama = actor.fullName,
                    keperluan = keperluan,
                    jenisKiriman = alloc.jenis,
                    nominal = alloc.nominal,
                    nominalBulanan = alloc.nominalBulanan,
                    nominalUangMakan = alloc.nominalUangMakan,
                    tanggal = Formatters.todayIso(),
                    metode = finalMetode,
                    rekeningId = rekening?.id ?: 0,
                    rekeningTujuan = rekLabel,
                    sudahMasukRekening = autoConfirmed,
                    catatan = catatan.ifBlank { "Kiriman gabungan $groupId" },
                    buktiUri = buktiUri,
                    status = st,
                    batchGroupId = groupId,
                    batchTotalNominal = totalNominal
                )
                if (cp != null) {
                    viewModelScope.launch {
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.KIRIMAN_UANG,
                            CloudPayloadMapper.toKirimanSummaryRecord(entity, cp.uid, actor.email.ifBlank { cp.email }, actor.fullName)
                        )
                    }
                }
                pushOperationalAndDispatch(
                    collection = CloudCollections.KIRIMAN_UANG,
                    docKey = sanitizeFirestoreId(nomor),
                    ownerEmail = actor.email,
                    santriNis = alloc.santri.nis,
                    title = "$keperluan (${alloc.jenis}) - ${alloc.santri.namaLengkap} [$groupId]",
                    status = st,
                    category = alloc.jenis,
                    nominal = alloc.nominal,
                    dateIso = Formatters.todayIso(),
                    skipCloudUpsert = true,
                    tabName = "KirimanUang",
                    keyField = "NomorKiriman",
                    headers = WorkspaceDirectoryMapper.kirimanHeaders,
                    row = listOf(nomor, groupId, Formatters.todayIso(), actor.fullName, keperluan, alloc.jenis, alloc.santri.nis, alloc.santri.namaLengkap, alloc.nominal.toString(), finalMetode, st, catatan),
                    emailCategory = "TRANSAKSI",
                    directEmailTo = actor.email,
                    subject = "Bukti Kiriman Gabungan $groupId - ${alloc.santri.namaLengkap}",
                    details = listOf(
                        "Grup Transfer" to groupId,
                        "Nomor Sub-Transaksi" to nomor,
                        "Santri" to "${alloc.santri.namaLengkap} (${alloc.santri.nis})",
                        "Jenis" to alloc.jenis,
                        "Alokasi Anak" to Formatters.formatRupiah(alloc.nominal),
                        "Total Transfer Bukti" to Formatters.formatRupiah(totalNominal),
                        "Status" to st
                    )
                )
            }
        }
        Result.success(
            "Kiriman gabungan $groupId terkirim (${createdNumbers.size} anak, total ${Formatters.formatRupiah(totalNominal)})" +
                if (autoConfirmCount > 0) " • $autoConfirmCount otomatis terkonfirmasi." else ". Menunggu verifikasi admin."
        )
    }

    fun verifyKirimanBatch(batchGroupId: String, newStatus: String, catatanAdmin: String) = runAction { actor ->
        val items = kirimanUangList.value.filter {
            it.batchGroupId == batchGroupId && it.status == "Menunggu"
        }
        require(items.isNotEmpty()) { "Tidak ada transaksi menunggu pada grup $batchGroupId." }
        var okCount = 0
        for (item in items) {
            repo.verifyKirimanUang(actor, item, newStatus, catatanAdmin.ifBlank { "Verifikasi grup $batchGroupId" })
                .onSuccess {
                    okCount++
                    val senderUser = _cloudUsers.value.firstOrNull {
                        it.fullName.equals(item.waliNama, ignoreCase = true)
                    }
                    val senderEmail = senderUser?.email.orEmpty()
                    val docKey = CloudPayloadMapper.kirimanKey(item)
                    val preservedOwnerUid = kirimanOwnerUidByKey[docKey] ?: senderUser?.uid ?: _cloudProfile.value?.uid.orEmpty()
                    val updated = item.copy(status = newStatus, verifikasiOleh = actor.fullName, catatanAdmin = catatanAdmin)
                    if (preservedOwnerUid.isNotBlank()) {
                        viewModelScope.launch {
                            cloudRepo.upsertOperationalRecord(
                                CloudCollections.KIRIMAN_UANG,
                                CloudPayloadMapper.toKirimanSummaryRecord(updated, preservedOwnerUid, senderEmail, actor.fullName)
                            )
                        }
                    }
                    pushOperationalAndDispatch(
                        collection = CloudCollections.KIRIMAN_UANG,
                        docKey = docKey,
                        ownerEmail = senderEmail,
                        santriNis = item.nis,
                        title = "${item.keperluan} (${item.jenisKiriman}) - ${item.santriNama} [$batchGroupId]",
                        status = newStatus,
                        category = item.jenisKiriman,
                        nominal = item.nominal,
                        dateIso = item.tanggal,
                        skipCloudUpsert = true,
                        tabName = "KirimanUang",
                        keyField = "NomorKiriman",
                        headers = WorkspaceDirectoryMapper.kirimanHeaders,
                        row = listOf(item.nomorKiriman, batchGroupId, item.tanggal, item.waliNama, item.keperluan, item.jenisKiriman, item.nis, item.santriNama, item.nominal.toString(), item.metode, newStatus, catatanAdmin),
                        emailCategory = "TRANSAKSI",
                        directEmailTo = senderEmail,
                        subject = "Status Grup Kiriman $batchGroupId: $newStatus (${item.santriNama})",
                        details = listOf(
                            "Grup Transfer" to batchGroupId,
                            "Nomor Sub-Transaksi" to item.nomorKiriman,
                            "Santri" to "${item.santriNama} (${item.nis})",
                            "Nominal Anak" to Formatters.formatRupiah(item.nominal),
                            "Status" to newStatus
                        )
                    )
                }
        }
        Result.success("Grup $batchGroupId: $okCount dari ${items.size} transaksi anak ditandai $newStatus.")
    }

    fun updateWaliDualAffiliations(
        isAlsoAlumni: Boolean,
        alumniTahunLulus: String,
        alumniAngkatan: String,
        alumniKota: String,
        isAlsoJamaah: Boolean,
        jamaahMajelis: String,
        jamaahTahunBergabung: String,
        jamaahKota: String
    ) {
        val cp = _cloudProfile.value
        val actorName = _currentUser.value?.fullName ?: cp?.fullName.orEmpty()
        if (currentRole.value != UserRole.WALI_SANTRI || cp == null) {
            showMessage("Fitur status tambahan hanya tersedia untuk akun online Wali Santri.")
            return
        }
        viewModelScope.launch {
            cloudRepo.updateWaliDualAffiliations(
                fullName = actorName,
                isAlsoAlumni = isAlsoAlumni,
                alumniTahunLulus = alumniTahunLulus,
                alumniAngkatan = alumniAngkatan,
                alumniKota = alumniKota,
                isAlsoJamaah = isAlsoJamaah,
                jamaahMajelis = jamaahMajelis,
                jamaahTahunBergabung = jamaahTahunBergabung,
                jamaahKota = jamaahKota
            ).onSuccess {
                _cloudProfile.value = cp.copy(
                    isAlsoAlumni = isAlsoAlumni,
                    isAlsoJamaah = isAlsoJamaah,
                    alumniTahunLulus = if (isAlsoAlumni) alumniTahunLulus else "",
                    alumniAngkatan = if (isAlsoAlumni) alumniAngkatan else "",
                    alumniKota = if (isAlsoAlumni) alumniKota else "",
                    jamaahMajelis = if (isAlsoJamaah) jamaahMajelis else "",
                    jamaahTahunBergabung = if (isAlsoJamaah) jamaahTahunBergabung else "",
                    jamaahKota = if (isAlsoJamaah) jamaahKota else ""
                )
                if (isAlsoAlumni) {
                    enqueueSheetsUpsert(
                        "Alumni", "NIS", WorkspaceDirectoryMapper.alumniHeaders,
                        listOf(listOf("RM-ALM-${cp.uid.take(6).uppercase()}", actorName, "L", alumniAngkatan.ifBlank { "Angkatan $alumniTahunLulus" }, alumniTahunLulus, "", "", "", alumniKota, cp.phone, cp.email, "Ya"))
                    )
                }
                if (isAlsoJamaah) {
                    enqueueSheetsUpsert(
                        "Jamaah", "KodeJamaah", WorkspaceDirectoryMapper.jamaahHeaders,
                        listOf(listOf("JM-${cp.uid.take(6).uppercase()}", actorName, "L", jamaahMajelis.ifBlank { "Majelis Umum" }, jamaahTahunBergabung.ifBlank { "2026" }, "", "", jamaahKota, cp.phone, cp.email, "Aktif"))
                    )
                }
                showMessage("Status pendataan tambahan tersimpan. Akses fitur Anda tetap sebagai Wali Santri.")
            }.onFailure { err ->
                showMessage("Gagal menyimpan status tambahan: ${err.message}")
            }
        }
    }

    fun verifyKirimanUang(item: KirimanUang, newStatus: String, catatanAdmin: String) = runAction { actor ->
        repo.verifyKirimanUang(actor, item, newStatus, catatanAdmin)
            .onSuccess {
                val senderUser = _cloudUsers.value.firstOrNull {
                    it.fullName.equals(item.waliNama, ignoreCase = true)
                }
                val senderEmail = senderUser?.email.orEmpty()
                val docKey = CloudPayloadMapper.kirimanKey(item)
                val preservedOwnerUid = kirimanOwnerUidByKey[docKey] ?: senderUser?.uid ?: _cloudProfile.value?.uid.orEmpty()
                val updated = item.copy(status = newStatus, verifikasiOleh = actor.fullName, catatanAdmin = catatanAdmin)
                if (preservedOwnerUid.isNotBlank()) {
                    viewModelScope.launch {
                        cloudRepo.upsertOperationalRecord(
                            CloudCollections.KIRIMAN_UANG,
                            CloudPayloadMapper.toKirimanSummaryRecord(updated, preservedOwnerUid, senderEmail, actor.fullName)
                        )
                    }
                }
                pushOperationalAndDispatch(
                    collection = CloudCollections.KIRIMAN_UANG,
                    docKey = docKey,
                    ownerEmail = senderEmail,
                    santriNis = item.nis,
                    title = "${item.keperluan} (${item.jenisKiriman}) - ${item.santriNama}",
                    status = newStatus,
                    category = item.jenisKiriman,
                    nominal = item.nominal,
                    dateIso = item.tanggal,
                    skipCloudUpsert = true,
                    tabName = "KirimanUang",
                    keyField = "NomorKiriman",
                    headers = WorkspaceDirectoryMapper.kirimanHeaders,
                    row = listOf(item.nomorKiriman, item.batchGroupId.ifBlank { "-" }, item.tanggal, item.waliNama, item.keperluan, item.jenisKiriman, item.nis, item.santriNama, item.nominal.toString(), item.metode, newStatus, catatanAdmin),
                    emailCategory = "TRANSAKSI",
                    directEmailTo = senderEmail,
                    subject = "Status Kiriman ${item.nomorKiriman}: $newStatus",
                    details = listOf(
                        "Nomor" to item.nomorKiriman,
                        "Pengirim" to item.waliNama,
                        "Keperluan" to "${item.keperluan} • ${item.jenisKiriman}",
                        "Nominal" to Formatters.formatRupiah(item.nominal),
                        "Status Verifikasi" to newStatus,
                        "Catatan Admin" to catatanAdmin.ifBlank { "-" }
                    )
                )
            }
            .map {
                val extra = when {
                    newStatus == "Diterima" && item.keperluan in listOf("Zakat", "Shodaqoh") ->
                        " & otomatis masuk Dana ${item.keperluan}"
                    newStatus == "Diterima" && item.keperluan == "Kirim Uang Anak" ->
                        " & masuk Keuangan Santri (${SantriFinanceHelper.classifyJenis(item.jenisKiriman)} - ${item.santriNama})"
                    else -> ""
                }
                "Kiriman ${item.nomorKiriman} ditandai $newStatus$extra."
            }
    }

    // Alumni (Full Admin Terpadu & Super Admin parity with Jama'ah)
    fun addAlumni(item: Alumni) = runAction { actor ->
        val localRes = repo.addAlumni(actor, item)
        val cp = _cloudProfile.value
        if (localRes.isSuccess && cp != null && RoleAccess.canManageAlumni(UserRole.fromCode(actor.roleCode))) {
            viewModelScope.launch {
                cloudRepo.upsertAlumniProfile(
                    CloudAlumniProfile(
                        id = sanitizeFirestoreId(item.nis.ifBlank { item.namaLengkap }),
                        userId = cp.uid,
                        nis = item.nis,
                        namaLengkap = item.namaLengkap,
                        jenisKelamin = item.jenisKelamin,
                        tahunMasuk = item.tahunMasuk,
                        tahunLulus = item.tahunLulus,
                        angkatan = item.angkatan,
                        kelasTerakhir = item.kelasTerakhir,
                        pekerjaan = item.pekerjaan,
                        instansi = item.instansi,
                        kotaDomisili = item.kotaDomisili,
                        pesanTestimoni = item.pesanTestimoni,
                        verified = item.isVerified
                    )
                )
                enqueueSheetsUpsert("Alumni", "NIS", WorkspaceDirectoryMapper.alumniHeaders, listOf(WorkspaceDirectoryMapper.alumniRows(listOf(item)).first()))
            }
        }
        localRes.map { "Data alumni ${item.namaLengkap} ditambahkan." }
    }

    fun updateAlumni(item: Alumni) = runAction { actor ->
        val localRes = repo.updateAlumni(actor, item)
        val cp = _cloudProfile.value
        if (localRes.isSuccess && cp != null) {
            val matchingCloud = _cloudAlumni.value.firstOrNull { it.nis.equals(item.nis, ignoreCase = true) }
            val isAdmin = RoleAccess.canManageAlumni(UserRole.fromCode(actor.roleCode))
            if (matchingCloud != null && (matchingCloud.userId == cp.uid || isAdmin)) {
                val updated = matchingCloud.copy(
                    namaLengkap = item.namaLengkap,
                    jenisKelamin = item.jenisKelamin,
                    tahunMasuk = item.tahunMasuk,
                    tahunLulus = item.tahunLulus,
                    angkatan = item.angkatan,
                    kelasTerakhir = item.kelasTerakhir,
                    pekerjaan = item.pekerjaan,
                    instansi = item.instansi,
                    kotaDomisili = item.kotaDomisili,
                    pesanTestimoni = item.pesanTestimoni,
                    verified = item.isVerified
                )
                viewModelScope.launch {
                    if (isAdmin) {
                        cloudRepo.upsertAlumniProfile(updated)
                    } else {
                        cloudRepo.updateOwnAlumniProfile(updated)
                    }
                    enqueueSheetsUpsert("Alumni", "NIS", WorkspaceDirectoryMapper.alumniHeaders, listOf(WorkspaceDirectoryMapper.alumniRows(listOf(item)).first()))
                }
            }
        }
        localRes.map { "Profil alumni diperbarui." }
    }

    // Jama'ah
    fun addJamaah(item: Jamaah) = runAction { actor ->
        val localRes = repo.addJamaah(actor, item)
        val cp = _cloudProfile.value
        if (localRes.isSuccess && cp != null && RoleAccess.canManageJamaah(UserRole.fromCode(actor.roleCode))) {
            viewModelScope.launch {
                cloudRepo.upsertJamaahProfile(
                    CloudJamaahProfile(
                        id = sanitizeFirestoreId(item.kodeJamaah),
                        userId = cp.uid,
                        kodeJamaah = item.kodeJamaah,
                        namaLengkap = item.namaLengkap,
                        jenisKelamin = item.jenisKelamin,
                        kelompokMajelis = item.kelompokMajelis,
                        tahunBergabung = item.tahunBergabung,
                        pekerjaan = item.pekerjaan,
                        instansi = item.instansi,
                        kotaDomisili = item.kotaDomisili,
                        pesanTestimoni = item.pesanTestimoni,
                        statusKeaktifan = item.statusKeaktifan,
                        verified = item.isVerified
                    )
                )
            }
        }
        localRes.map { "Data jama'ah ${item.namaLengkap} ditambahkan." }
    }

    fun updateJamaah(item: Jamaah) = runAction { actor ->
        val localRes = repo.updateJamaah(actor, item)
        val cp = _cloudProfile.value
        if (localRes.isSuccess && cp != null) {
            val matchingCloud = _cloudJamaah.value.firstOrNull { it.kodeJamaah.equals(item.kodeJamaah, ignoreCase = true) }
            if (matchingCloud != null && (matchingCloud.userId == cp.uid || RoleAccess.canManageJamaah(UserRole.fromCode(actor.roleCode)))) {
                val updated = matchingCloud.copy(
                    namaLengkap = item.namaLengkap,
                    jenisKelamin = item.jenisKelamin,
                    kelompokMajelis = item.kelompokMajelis,
                    tahunBergabung = item.tahunBergabung,
                    pekerjaan = item.pekerjaan,
                    instansi = item.instansi,
                    kotaDomisili = item.kotaDomisili,
                    pesanTestimoni = item.pesanTestimoni,
                    statusKeaktifan = item.statusKeaktifan
                )
                viewModelScope.launch {
                    if (matchingCloud.userId == cp.uid && !RoleAccess.canManageJamaah(UserRole.fromCode(actor.roleCode))) {
                        cloudRepo.updateOwnJamaahProfile(updated)
                    } else {
                        cloudRepo.upsertJamaahProfile(updated)
                    }
                }
            }
        }
        localRes.map { "Profil jama'ah diperbarui." }
    }

    // Penilaian Santri Binaan
    fun addPenilaianSantri(item: PenilaianSantri) = runAction { actor ->
        repo.addPenilaianSantri(actor, item).onSuccess {
            val cp = _cloudProfile.value
            val santri = santriList.value.firstOrNull { it.nis.equals(item.nis, ignoreCase = true) }
            if (cp != null) {
                viewModelScope.launch {
                    val recipients = resolveWaliUidsForSantri(item.nis, santri?.noHpWali.orEmpty())
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.PENILAIAN,
                        CloudPayloadMapper.toRecord(item, cp.uid, recipients, actor.fullName)
                    )
                }
            }
            pushOperationalAndDispatch(
                collection = CloudCollections.PENILAIAN,
                docKey = CloudPayloadMapper.penilaianKey(item),
                santriNis = item.nis,
                title = "Penilaian ${item.santriNama} (${item.periode})",
                status = item.predikat,
                category = item.periode,
                nominal = item.rataRata.toLong(),
                dateIso = item.tanggal,
                skipCloudUpsert = true,
                tabName = "Penilaian",
                keyField = "Kunci",
                headers = WorkspaceDirectoryMapper.penilaianHeaders,
                row = WorkspaceDirectoryMapper.penilaianRows(listOf(item)).first(),
                emailCategory = "WALI",
                waliNisForEmail = item.nis,
                ustazEmailCopy = actor.email.takeIf { actor.roleCode == UserRole.USTAZ.code },
                subject = "Penilaian Santri: ${item.santriNama} (${item.periode})",
                details = listOf(
                    "Santri" to "${item.santriNama} (${item.nis})",
                    "Periode" to item.periode,
                    "Rata-Rata / Predikat" to "${item.rataRata} (${item.predikat})",
                    "Adab / Ibadah / Akademik" to "${item.nilaiAdab} / ${item.nilaiIbadah} / ${item.nilaiAkademik}",
                    "Hafalan / Kebersihan" to "${item.nilaiHafalan} / ${item.nilaiKebersihan}",
                    "Ustaz Penilai" to actor.fullName
                )
            )
        }.map { "Penilaian ${item.santriNama} (${item.predikat}) tersimpan & dikirim ke Wali Santri." }
    }

    fun updatePenilaianSantri(item: PenilaianSantri) = runAction { actor ->
        repo.updatePenilaianSantri(actor, item).onSuccess {
            val cp = _cloudProfile.value
            val santri = santriList.value.firstOrNull { it.nis.equals(item.nis, ignoreCase = true) }
            if (cp != null) {
                viewModelScope.launch {
                    val recipients = resolveWaliUidsForSantri(item.nis, santri?.noHpWali.orEmpty())
                    cloudRepo.upsertOperationalRecord(
                        CloudCollections.PENILAIAN,
                        CloudPayloadMapper.toRecord(item, cp.uid, recipients, actor.fullName)
                    )
                }
            }
            enqueueSheetsUpsert("Penilaian", "Kunci", WorkspaceDirectoryMapper.penilaianHeaders, WorkspaceDirectoryMapper.penilaianRows(listOf(item)))
        }.map { "Penilaian ${item.santriNama} diperbarui & disinkronkan." }
    }

    fun deletePenilaianSantri(item: PenilaianSantri) = runAction { actor ->
        repo.deletePenilaianSantri(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.PENILAIAN, CloudPayloadMapper.penilaianKey(item))
            }
        }.map { "Penilaian ${item.santriNama} dihapus." }
    }

    // --- Admin & Super Admin Delete Actions ---
    fun deleteSantri(item: Santri) = runAction { actor ->
        repo.deleteSantri(actor, item).onSuccess {
            viewModelScope.launch { cloudRepo.deleteSingleSantriLookup(item.nis) }
        }.map { "Data santri ${item.namaLengkap} dihapus." }
    }

    fun deleteUstaz(item: Ustaz) = runAction { actor ->
        repo.deleteUstaz(actor, item).onSuccess {
            viewModelScope.launch { cloudRepo.deleteUstazFromCloud(item.kodeUstaz) }
        }.map { "Data ustaz ${item.namaLengkap} dihapus." }
    }

    fun deleteAbsensi(item: Absensi) = runAction { actor ->
        repo.deleteAbsensi(actor, item).map { "Catatan absensi ${item.santriNama} dihapus." }
    }

    fun deletePerizinan(item: Perizinan) = runAction { actor ->
        repo.deletePerizinan(actor, item).onSuccess {
            PerizinanReminderReceiver.cancelForPerizinan(app, item.id)
        }.map { "Data perizinan ${item.santriNama} dihapus." }
    }

    fun deletePembinaan(item: Pembinaan) = runAction { actor ->
        repo.deletePembinaan(actor, item).map { "Catatan pembinaan ${item.santriNama} dihapus." }
    }

    fun deleteKitab(item: Kitab) = runAction { actor ->
        repo.deleteKitab(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.KITAB, CloudPayloadMapper.kitabKey(item))
            }
        }.map { "Kitab ${item.namaKitab} dihapus." }
    }

    fun deleteMateriKajian(item: MateriKajian) = runAction { actor ->
        repo.deleteMateriKajian(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.MATERI, CloudPayloadMapper.materiKey(item))
            }
        }.map { "Materi ${item.judulMateri} dihapus." }
    }

    fun deleteHafalanKitab(item: HafalanKitab) = runAction { actor ->
        repo.deleteHafalanKitab(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.HAFALAN, CloudPayloadMapper.hafalanKey(item))
            }
        }.map { "Setoran hafalan ${item.santriNama} dihapus." }
    }

    fun deleteAlumni(item: Alumni) = runAction { actor ->
        val matchingCloud = _cloudAlumni.value.firstOrNull { it.nis.equals(item.nis, ignoreCase = true) }
        repo.deleteAlumni(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteAlumniProfile(matchingCloud?.id?.ifBlank { item.nis } ?: item.nis)
            }
        }.map { "Data alumni ${item.namaLengkap} dihapus." }
    }

    fun deleteJamaah(item: Jamaah) = runAction { actor ->
        val matchingCloud = _cloudJamaah.value.firstOrNull { it.kodeJamaah.equals(item.kodeJamaah, ignoreCase = true) }
        repo.deleteJamaah(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteJamaahProfile(matchingCloud?.id?.ifBlank { item.kodeJamaah } ?: item.kodeJamaah)
            }
        }.map { "Data jama'ah ${item.namaLengkap} dihapus." }
    }

    fun deleteQuote(item: DailyQuote) = runAction { actor ->
        repo.deleteQuote(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.QUOTES, CloudPayloadMapper.quoteKey(item))
            }
        }.map { "Quote \"${item.judul}\" dihapus." }
    }

    fun deleteArticle(item: IslamicArticle) = runAction { actor ->
        repo.deleteArticle(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.ARTICLES, CloudPayloadMapper.articleKey(item))
            }
        }.map { "Artikel \"${item.judul}\" dihapus." }
    }

    fun deleteMedia(item: IslamicMedia) = runAction { actor ->
        repo.deleteMedia(actor, item).map { "Media ceramah \"${item.judul}\" dihapus." }
    }

    fun deleteKegiatan(item: Kegiatan) = runAction { actor ->
        repo.deleteKegiatan(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.KEGIATAN, CloudPayloadMapper.kegiatanKey(item))
            }
        }.map { "Kegiatan \"${item.namaKegiatan}\" dihapus." }
    }

    fun deletePengumuman(item: Pengumuman) = runAction { actor ->
        repo.deletePengumuman(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.PENGUMUMAN, CloudPayloadMapper.pengumumanKey(item))
            }
        }.map { "Pengumuman \"${item.judul}\" dihapus." }
    }

    fun deleteBill(item: StudentBill) = runAction { actor ->
        repo.deleteBill(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.BILLS, CloudPayloadMapper.billKey(item))
            }
        }.map { "Tagihan ${item.santriNama} dihapus." }
    }

    fun deleteKirimanUang(item: KirimanUang) = runAction { actor ->
        repo.deleteKirimanUang(actor, item).onSuccess {
            viewModelScope.launch {
                cloudRepo.deleteOperationalRecord(CloudCollections.KIRIMAN_UANG, CloudPayloadMapper.kirimanKey(item))
            }
        }.map { "Kiriman ${item.nomorKiriman} dihapus." }
    }

    fun deleteMutasi(item: MutasiRekening) = runAction { actor ->
        repo.deleteMutasi(actor, item).map { "Mutasi ${item.namaBank} dihapus." }
    }

    fun deleteZakatReceipt(item: ZakatReceipt) = runAction { actor ->
        repo.deleteZakatReceipt(actor, item).map { "Penerimaan zakat ${item.nomorTransaksi} dihapus." }
    }

    fun deleteMustahik(item: Mustahik) = runAction { actor ->
        repo.deleteMustahik(actor, item).map { "Data mustahik ${item.nama} dihapus." }
    }

    fun deleteZakatDistribution(item: ZakatDistribution) = runAction { actor ->
        repo.deleteZakatDistribution(actor, item).map { "Penyaluran zakat ${item.penerimaNama} dihapus." }
    }

    fun deleteShodaqohReceipt(item: ShodaqohReceipt) = runAction { actor ->
        repo.deleteShodaqohReceipt(actor, item).map { "Penerimaan shodaqoh ${item.nomorTransaksi} dihapus." }
    }

    fun deleteDevelopmentProject(item: DevelopmentProject) = runAction { actor ->
        repo.deleteDevelopmentProject(actor, item).map { "Program ${item.namaProgram} dihapus." }
    }

    fun deleteDevelopmentDonation(item: DevelopmentDonation) = runAction { actor ->
        repo.deleteDevelopmentDonation(actor, item).map { "Donasi ${item.nomorTransaksi} dihapus." }
    }

    fun deleteDevelopmentExpense(item: DevelopmentExpense) = runAction { actor ->
        repo.deleteDevelopmentExpense(actor, item).map { "Pengeluaran ${item.kategori} dihapus." }
    }

    fun deleteTransaction(item: FinanceTransaction) = runAction { actor ->
        repo.deleteTransaction(actor, item).map { "Transaksi ${item.nomorTransaksi} dihapus." }
    }

    fun deleteJournalEntry(item: JournalEntry) = runAction { actor ->
        repo.deleteJournalEntry(actor, item).map { "Jurnal ${item.nomorJurnal} dihapus." }
    }

    fun deleteLocalUser(target: UserAccount) = runAction { actor ->
        repo.deleteUser(actor, target).map { "Akun lokal ${target.fullName} dihapus." }
    }

    fun deleteCloudUser(target: CloudUserProfile) {
        val actorRole = currentRole.value
        val actorName = _currentUser.value?.fullName.orEmpty()
        if (!RoleAccess.canDeleteData(actorRole)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat menghapus akun.")
            return
        }
        viewModelScope.launch {
            cloudRepo.deleteCloudUser(target, actorRole, actorName)
                .onSuccess { showMessage("Akun online ${target.fullName} dihapus.") }
                .onFailure { showMessage("Gagal menghapus akun online: ${it.message}") }
        }
    }

    fun addUser(fullName: String, username: String, email: String, passwordPlain: String, role: UserRole, phone: String, linkedSantriIds: String) = runAction { actor ->
        val hashed = Formatters.hashPassword(passwordPlain.ifBlank { "myrimut123" })
        repo.addUser(
            actor,
            UserAccount(
                fullName = fullName, username = username.trim().lowercase(), email = email.trim().lowercase(),
                passwordHash = hashed, roleCode = role.code, phone = phone, linkedSantriIds = linkedSantriIds
            )
        ).map { "Akun $fullName berhasil dibuat." }
    }

    fun toggleUserActive(user: UserAccount) = runAction { actor ->
        repo.updateUser(actor, user.copy(isActive = !user.isActive)).map { "Status akun diperbarui." }
    }

    fun setCustomLogoUri(uri: String) = viewModelScope.launch {
        prefs.setCustomLogoUri(uri)
        showMessage("Logo pesantren diperbarui.")
    }

    fun setWaliCanRequestIzin(allowed: Boolean) = viewModelScope.launch {
        prefs.setWaliCanRequestIzin(allowed)
        showMessage(if (allowed) "Wali Santri diizinkan mengajukan izin." else "Pengajuan izin mandiri Wali Santri dinonaktifkan.")
    }

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefs.setDarkMode(enabled) }

    fun setNotifPref(key: String, enabled: Boolean) = viewModelScope.launch { prefs.setNotifPref(key, enabled) }

    // --- Google Spreadsheet Two-Way Sync & Real-Time Gmail Activity Dispatch ---

    fun saveWorkspaceConfig(config: CloudWorkspaceConfig) {
        if (!RoleAccess.canManageUsers(currentRole.value)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat mengatur integrasi Sheets & Gmail.")
            return
        }
        val clean = config.copy(
            webAppUrl = config.webAppUrl.trim(),
            syncToken = config.syncToken.trim(),
            updatedBy = _currentUser.value?.fullName ?: "Admin"
        )
        if (clean.webAppUrl.isNotBlank() && !GoogleWorkspaceSyncService.isValidWebAppUrl(clean.webAppUrl)) {
            showMessage("URL Web App harus dimulai dengan https://script.google.com/")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            cloudRepo.saveWorkspaceConfig(clean)
                .onSuccess {
                    _workspaceConfig.value = clean
                    showMessage("Konfigurasi Google Sheets & Gmail tersimpan di cloud.")
                }
                .onFailure { err ->
                    showMessage("Gagal menyimpan konfigurasi: ${err.message}")
                }
            _isSyncingWorkspace.value = false
        }
    }

    fun testWorkspaceConnectionAndEmail() {
        val cfg = _workspaceConfig.value
        val myEmail = _cloudProfile.value?.email ?: _currentUser.value?.email.orEmpty()
        if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) {
            showMessage("Simpan URL Web App Apps Script yang valid terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            val pingRes = GoogleWorkspaceSyncService.ping(cfg.webAppUrl, cfg.syncToken)
            if (!pingRes.ok) {
                recordDispatch(DispatchKind.SHEETS_UPSERT, "Apps Script", "Uji koneksi", "Gagal", pingRes.message)
                showMessage("Koneksi gagal: ${pingRes.message}")
                _isSyncingWorkspace.value = false
                return@launch
            }
            recordDispatch(DispatchKind.SHEETS_UPSERT, "Apps Script", "Uji koneksi Web App", "Terkirim")
            if (myEmail.contains("@")) {
                val mailRes = GoogleWorkspaceSyncService.sendActivityEmail(
                    webAppUrl = cfg.webAppUrl,
                    syncToken = cfg.syncToken,
                    eventKey = "test_${System.currentTimeMillis() / 10_000}",
                    toEmail = myEmail,
                    recipientName = _currentUser.value?.fullName ?: "Admin",
                    roleLabel = currentRole.value.label,
                    category = "Uji Sistem",
                    subject = "Uji Koneksi Gmail MY RIMUT Berhasil",
                    summaryLines = listOf(
                        "Status" to "Terhubung dengan Google Apps Script",
                        "Penguji" to (_currentUser.value?.fullName ?: "Admin"),
                        "Waktu" to Formatters.nowTimestampLabel()
                    ),
                    archiveToSheet = true
                )
                recordDispatch(
                    DispatchKind.GMAIL_ACTIVITY,
                    myEmail,
                    "Uji kirim email aktivitas",
                    if (mailRes.ok) "Terkirim" else "Gagal",
                    if (mailRes.ok) "" else mailRes.message
                )
                showMessage(if (mailRes.ok) "Koneksi aktif & email uji dikirim ke $myEmail." else "Sheets aktif, namun uji email gagal: ${mailRes.message}")
            } else {
                showMessage("Koneksi Google Sheets aktif.")
            }
            _isSyncingWorkspace.value = false
        }
    }

    fun pushDirectoryTabToSheets(tabName: String) {
        val cfg = _workspaceConfig.value
        if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) {
            showMessage("Atur URL Web App Google Sheets di Pengaturan terlebih dahulu.")
            return
        }
        val (keyField, headers, rows) = buildDirectoryTabPayload(tabName) ?: run {
            showMessage("Tab $tabName tidak dikenali.")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            val res = GoogleWorkspaceSyncService.upsertRows(cfg.webAppUrl, cfg.syncToken, tabName, keyField, headers, rows)
            recordDispatch(
                DispatchKind.SHEETS_UPSERT,
                "Tab $tabName",
                "${rows.size} baris",
                if (res.ok) "Terkirim" else "Gagal",
                if (res.ok) "" else res.message
            )
            if (res.ok) {
                cloudRepo.saveWorkspaceConfig(cfg.copy(lastPushLabel = "$tabName • ${Formatters.nowTimestampLabel()}"))
            }
            showMessage(res.message)
            _isSyncingWorkspace.value = false
        }
    }

    fun pushAllDirectoriesToSheets() {
        val cfg = _workspaceConfig.value
        if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) {
            showMessage("Atur URL Web App Google Sheets di Pengaturan terlebih dahulu.")
            return
        }
        val tabs = listOf(
            "Santri", "Ustaz", "OrangTua", "Pimpinan", "Alumni", "Jamaah",
            "KirimanUang", "TagihanSantri", "Zakat", "Shodaqoh", "Absensi", "Penilaian"
        )
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            var okCount = 0
            var failCount = 0
            for (tab in tabs) {
                val payload = buildDirectoryTabPayload(tab) ?: continue
                if (payload.third.isEmpty()) continue
                val res = GoogleWorkspaceSyncService.upsertRows(
                    cfg.webAppUrl, cfg.syncToken, tab, payload.first, payload.second, payload.third
                )
                if (res.ok) okCount++ else failCount++
                recordDispatch(
                    DispatchKind.SHEETS_UPSERT,
                    "Tab $tab",
                    "${payload.third.size} baris",
                    if (res.ok) "Terkirim" else "Gagal",
                    if (res.ok) "" else res.message
                )
            }
            val stamp = Formatters.nowTimestampLabel()
            cloudRepo.saveWorkspaceConfig(cfg.copy(lastPushLabel = "Semua ($okCount tab) • $stamp"))
            showMessage("Kirim selesai: $okCount tab berhasil" + if (failCount > 0) ", $failCount gagal." else ".")
            _isSyncingWorkspace.value = false
        }
    }

    fun pullAllDirectoriesFromSheets() {
        val cfg = _workspaceConfig.value
        val actor = _currentUser.value ?: return
        if (!RoleAccess.canManageUsers(currentRole.value)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat menarik data dari Sheets.")
            return
        }
        if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) {
            showMessage("Atur URL Web App Google Sheets di Pengaturan terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            var totalImported = 0

            GoogleWorkspaceSyncService.pullTab(cfg.webAppUrl, cfg.syncToken, "Santri").onSuccess { pulled ->
                val existing = santriList.value.associateBy { it.nis.lowercase() }
                pulled.rows.forEach { row ->
                    val nis = row["NIS"]?.trim().orEmpty()
                    val nama = row["NamaLengkap"]?.trim().orEmpty()
                    if (nis.isNotBlank() && nama.isNotBlank() && !existing.containsKey(nis.lowercase())) {
                        repo.addSantri(
                            actor,
                            Santri(
                                nis = nis,
                                namaLengkap = nama,
                                jenisKelamin = row["JK"]?.trim().orEmpty().ifBlank { "L" },
                                tempatLahir = "",
                                tanggalLahir = "",
                                alamat = "",
                                noHp = "",
                                namaAyah = row["NamaAyah"]?.trim().orEmpty(),
                                namaIbu = row["NamaIbu"]?.trim().orEmpty(),
                                noHpWali = row["NoHpWali"]?.trim().orEmpty(),
                                alamatWali = "",
                                kelas = row["Kelas"]?.trim().orEmpty(),
                                kelompokKajian = row["KelompokKajian"]?.trim().orEmpty(),
                                ustazPengampuNama = row["UstazPembimbing"]?.trim().orEmpty(),
                                tanggalMasuk = Formatters.todayIso(),
                                status = row["Status"]?.trim().orEmpty().ifBlank { "Aktif" }
                            )
                        )
                        totalImported++
                    }
                }
            }

            GoogleWorkspaceSyncService.pullTab(cfg.webAppUrl, cfg.syncToken, "Alumni").onSuccess { pulled ->
                val existing = alumniList.value.associateBy { it.nis.lowercase() }
                pulled.rows.forEach { row ->
                    val nis = row["NIS"]?.trim().orEmpty()
                    val nama = row["NamaLengkap"]?.trim().orEmpty()
                    if (nis.isNotBlank() && nama.isNotBlank() && !existing.containsKey(nis.lowercase())) {
                        repo.addAlumni(
                            actor,
                            Alumni(
                                nis = nis,
                                namaLengkap = nama,
                                jenisKelamin = row["JK"]?.trim().orEmpty().ifBlank { "L" },
                                tahunMasuk = "",
                                tahunLulus = row["TahunLulus"]?.trim().orEmpty(),
                                angkatan = row["Angkatan"]?.trim().orEmpty(),
                                kelasTerakhir = row["KelasTerakhir"]?.trim().orEmpty(),
                                pekerjaan = row["Pekerjaan"]?.trim().orEmpty(),
                                instansi = row["Instansi"]?.trim().orEmpty(),
                                kotaDomisili = row["Kota"]?.trim().orEmpty(),
                                noHp = row["NoHp"]?.trim().orEmpty(),
                                email = row["Email"]?.trim().orEmpty(),
                                isVerified = row["Terverifikasi"]?.equals("Ya", ignoreCase = true) ?: true
                            )
                        )
                        totalImported++
                    }
                }
            }

            GoogleWorkspaceSyncService.pullTab(cfg.webAppUrl, cfg.syncToken, "Jamaah").onSuccess { pulled ->
                val existing = jamaahList.value.associateBy { it.kodeJamaah.lowercase() }
                pulled.rows.forEach { row ->
                    val kode = row["KodeJamaah"]?.trim().orEmpty()
                    val nama = row["NamaLengkap"]?.trim().orEmpty()
                    if (kode.isNotBlank() && nama.isNotBlank() && !existing.containsKey(kode.lowercase())) {
                        repo.addJamaah(
                            actor,
                            Jamaah(
                                kodeJamaah = kode,
                                namaLengkap = nama,
                                jenisKelamin = row["JK"]?.trim().orEmpty().ifBlank { "L" },
                                kelompokMajelis = row["Majelis"]?.trim().orEmpty().ifBlank { "Majelis Umum" },
                                tahunBergabung = row["TahunBergabung"]?.trim().orEmpty().ifBlank { "2026" },
                                pekerjaan = row["Pekerjaan"]?.trim().orEmpty(),
                                instansi = row["Instansi"]?.trim().orEmpty(),
                                kotaDomisili = row["Kota"]?.trim().orEmpty(),
                                noHp = row["NoHp"]?.trim().orEmpty(),
                                email = row["Email"]?.trim().orEmpty(),
                                statusKeaktifan = row["Status"]?.trim().orEmpty().ifBlank { "Aktif" }
                            )
                        )
                        totalImported++
                    }
                }
            }

            val stamp = Formatters.nowTimestampLabel()
            cloudRepo.saveWorkspaceConfig(cfg.copy(lastPullLabel = "+$totalImported data • $stamp"))
            recordDispatch(DispatchKind.SHEETS_UPSERT, "Tarik Sheets", "+$totalImported data baru", "Terkirim")
            showMessage("Tarik data dari Google Sheets selesai ($totalImported data baru ditambahkan).")
            _isSyncingWorkspace.value = false
        }
    }

    fun purgeLocalDemoCache() {
        if (!RoleAccess.canManageUsers(currentRole.value)) {
            showMessage("Hanya Super Admin dan Admin Terpadu yang dapat membersihkan cache lokal.")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            runCatching {
                MyRimutDatabase.getInstance(getApplication()).clearLocalDemoAndCache()
            }.onSuccess {
                showMessage("Cache lokal berhasil dibersihkan. Data cloud tetap aman di Firestore.")
            }.onFailure { err ->
                showMessage("Gagal membersihkan cache lokal: ${err.message}")
            }
            _isSyncingWorkspace.value = false
        }
    }

    fun archiveAndPruneOldAuditLogs() {
        if (currentRole.value != UserRole.SUPER_ADMIN) {
            showMessage("Hanya Super Admin yang dapat mengarsipkan & memangkas log audit cloud.")
            return
        }
        val cfg = _workspaceConfig.value
        val logs = _cloudAuditLogs.value
        if (logs.isEmpty()) {
            showMessage("Belum ada log audit cloud untuk diarsipkan.")
            return
        }
        if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) {
            showMessage("Konfigurasi URL Web App Google Sheets terlebih dahulu agar arsip aman sebelum dihapus.")
            return
        }
        viewModelScope.launch {
            _isSyncingWorkspace.value = true
            val rows = WorkspaceDirectoryMapper.auditRows(logs)
            val pushRes = GoogleWorkspaceSyncService.upsertRows(
                cfg.webAppUrl, cfg.syncToken, "ArsipAktivitas", "EventKey",
                WorkspaceDirectoryMapper.auditHeaders, rows
            )
            if (!pushRes.ok) {
                recordDispatch(DispatchKind.SHEETS_UPSERT, "ArsipAktivitas", "Gagal arsip log", "Gagal", pushRes.message)
                showMessage("Arsip ke Sheets gagal (${pushRes.message}). Log cloud tidak dihapus demi keamanan.")
                _isSyncingWorkspace.value = false
                return@launch
            }
            val delRes = cloudRepo.deleteAuditLogsBatch(logs.map { it.id })
            delRes.onSuccess { count ->
                recordDispatch(DispatchKind.SHEETS_UPSERT, "ArsipAktivitas", "$count log diarsipkan", "Terkirim")
                showMessage("$count log audit berhasil diarsipkan ke Sheets dan dibersihkan dari cloud.")
            }.onFailure { err ->
                showMessage("Log sudah diarsipkan ke Sheets, gagal hapus di cloud: ${err.message}")
            }
            _isSyncingWorkspace.value = false
        }
    }

    private fun buildDirectoryTabPayload(tabName: String): Triple<String, List<String>, List<List<String>>>? {
        return when (tabName) {
            "Santri" -> Triple("NIS", WorkspaceDirectoryMapper.santriHeaders, WorkspaceDirectoryMapper.santriRows(santriList.value))
            "Ustaz" -> Triple("KodeUstaz", WorkspaceDirectoryMapper.ustazHeaders, WorkspaceDirectoryMapper.ustazRows(ustazList.value))
            "OrangTua" -> Triple("UID", WorkspaceDirectoryMapper.orangTuaHeaders, WorkspaceDirectoryMapper.orangTuaRows(_cloudUsers.value))
            "Pimpinan" -> Triple("UID", WorkspaceDirectoryMapper.pimpinanHeaders, WorkspaceDirectoryMapper.pimpinanRows(_cloudUsers.value))
            "Alumni" -> Triple("NIS", WorkspaceDirectoryMapper.alumniHeaders, WorkspaceDirectoryMapper.alumniRows(alumniList.value))
            "Jamaah" -> Triple("KodeJamaah", WorkspaceDirectoryMapper.jamaahHeaders, WorkspaceDirectoryMapper.jamaahRows(jamaahList.value))
            "KirimanUang" -> Triple("NomorKiriman", WorkspaceDirectoryMapper.kirimanHeaders, WorkspaceDirectoryMapper.kirimanRows(kirimanUangList.value))
            "TagihanSantri" -> Triple("KodeTagihan", WorkspaceDirectoryMapper.billHeaders, WorkspaceDirectoryMapper.billRows(bills.value))
            "Zakat" -> Triple("Kode", WorkspaceDirectoryMapper.zakatHeaders, WorkspaceDirectoryMapper.zakatRows(zakatReceipts.value))
            "Shodaqoh" -> Triple("Kode", WorkspaceDirectoryMapper.shodaqohHeaders, WorkspaceDirectoryMapper.shodaqohRows(shodaqohReceipts.value))
            "Absensi" -> Triple("Kunci", WorkspaceDirectoryMapper.absensiHeaders, WorkspaceDirectoryMapper.absensiRows(absensiList.value))
            "Penilaian" -> Triple("Kunci", WorkspaceDirectoryMapper.penilaianHeaders, WorkspaceDirectoryMapper.penilaianRows(penilaianList.value))
            else -> null
        }
    }

    private fun pushOperationalAndDispatch(
        collection: String,
        docKey: String,
        ownerEmail: String = "",
        santriNis: String = "",
        title: String,
        status: String,
        category: String,
        nominal: Long = 0L,
        dateIso: String,
        tabName: String? = null,
        keyField: String = "Kunci",
        headers: List<String> = emptyList(),
        row: List<String> = emptyList(),
        emailCategory: String = "",
        waliNisForEmail: String = "",
        directEmailTo: String = "",
        ustazEmailCopy: String? = null,
        subject: String = title,
        details: List<Pair<String, String>> = emptyList(),
        skipCloudUpsert: Boolean = false
    ) {
        val cp = _cloudProfile.value
        val actor = _currentUser.value
        val jsonSummary = JSONObject().apply {
            details.forEach { (k, v) -> put(k, v) }
        }.toString().take(7500)

        viewModelScope.launch {
            if (!skipCloudUpsert && cp != null) {
                cloudRepo.upsertOperationalRecord(
                    collection,
                    CloudOperationalRecord(
                        docKey = docKey,
                        collectionType = collection,
                        ownerUid = cp.uid,
                        ownerEmail = ownerEmail.ifBlank { cp.email },
                        santriNis = santriNis,
                        title = title.take(140),
                        status = status.take(60),
                        category = category.take(80),
                        nominal = nominal,
                        dateIso = dateIso,
                        payloadJson = jsonSummary,
                        updatedBy = actor?.fullName ?: cp.fullName
                    )
                )
            }

            if (tabName != null && headers.isNotEmpty() && row.isNotEmpty()) {
                enqueueSheetsUpsert(tabName, keyField, headers, listOf(row))
            }

            val cfg = _workspaceConfig.value
            if (!GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) return@launch

            val shouldSend = when (emailCategory) {
                "TRANSAKSI" -> cfg.emailTransaksiEnabled
                "WALI" -> cfg.emailPerkembanganWaliEnabled
                "KOMUNITAS" -> cfg.emailKomunitasEnabled
                else -> false
            }

            if (shouldSend) {
                val recipients = buildSet {
                    if (directEmailTo.contains("@")) add(directEmailTo.trim())
                    if (waliNisForEmail.isNotBlank()) {
                        addAll(WorkspaceDirectoryMapper.resolveWaliEmailsForNis(waliNisForEmail, _cloudUsers.value))
                    }
                    if (emailCategory == "KOMUNITAS") {
                        _cloudUsers.value
                            .filter { it.status == AccountStatus.APPROVED && it.email.contains("@") }
                            .take(25)
                            .forEach { add(it.email.trim()) }
                    }
                }
                recipients.forEach { toEmail ->
                    val res = GoogleWorkspaceSyncService.sendActivityEmail(
                        webAppUrl = cfg.webAppUrl,
                        syncToken = cfg.syncToken,
                        eventKey = sanitizeFirestoreId("${docKey}_${toEmail.substringBefore('@')}"),
                        toEmail = toEmail,
                        recipientName = _cloudUsers.value.firstOrNull { it.email.equals(toEmail, true) }?.fullName ?: "Pengguna MY RIMUT",
                        roleLabel = emailCategory,
                        category = category,
                        subject = subject,
                        summaryLines = details,
                        archiveToSheet = true
                    )
                    recordDispatch(
                        DispatchKind.GMAIL_ACTIVITY,
                        toEmail,
                        subject.take(48),
                        if (res.ok) "Terkirim" else "Gagal",
                        if (res.ok) "" else res.message
                    )
                }
            }

            if (cfg.emailAktivitasUstazEnabled && !ustazEmailCopy.isNullOrBlank() && ustazEmailCopy.contains("@")) {
                val res = GoogleWorkspaceSyncService.sendActivityEmail(
                    webAppUrl = cfg.webAppUrl,
                    syncToken = cfg.syncToken,
                    eventKey = sanitizeFirestoreId("${docKey}_ustaz_${ustazEmailCopy.substringBefore('@')}"),
                    toEmail = ustazEmailCopy.trim(),
                    recipientName = actor?.fullName ?: "Ustaz",
                    roleLabel = "Salinan Aktivitas Ustaz",
                    category = category,
                    subject = "[Salinan Ustaz] $subject",
                    summaryLines = details,
                    archiveToSheet = true
                )
                recordDispatch(
                    DispatchKind.GMAIL_ACTIVITY,
                    ustazEmailCopy.trim(),
                    "[Salinan] ${subject.take(36)}",
                    if (res.ok) "Terkirim" else "Gagal",
                    if (res.ok) "" else res.message
                )
            }
        }
    }

    private fun enqueueSheetsUpsert(
        tab: String,
        keyField: String,
        headers: List<String>,
        rows: List<List<String>>
    ) {
        val cfg = _workspaceConfig.value
        if (!cfg.autoSyncSheets || !GoogleWorkspaceSyncService.isValidWebAppUrl(cfg.webAppUrl)) return
        viewModelScope.launch {
            val res = GoogleWorkspaceSyncService.upsertRows(cfg.webAppUrl, cfg.syncToken, tab, keyField, headers, rows)
            recordDispatch(
                DispatchKind.SHEETS_UPSERT,
                "Tab $tab",
                "${rows.size} baris otomatis",
                if (res.ok) "Terkirim" else "Gagal",
                if (res.ok) "" else res.message
            )
        }
    }

    private fun recordDispatch(
        kind: DispatchKind,
        target: String,
        summary: String,
        status: String,
        errorNote: String = ""
    ) {
        val item = DispatchLogItem(
            id = "${System.currentTimeMillis()}_${_dispatchLogs.value.size}",
            kind = kind,
            targetLabel = target,
            summary = summary,
            status = status,
            timeLabel = Formatters.nowTimestampLabel(),
            errorNote = errorNote
        )
        _dispatchLogs.value = (listOf(item) + _dispatchLogs.value).take(25)
    }

    private fun notifySharedAppUpdate(uid: String, release: AppReleaseConfig) {
        val id = "app_upd_${release.latestVersionCode}"
        if (seenNotifKeys.contains(id)) return
        seenNotifKeys.add(id)
        val title = "Pembaruan MY RIMUT v${release.latestVersionName} Tersedia"
        val body = release.releaseNotes.ifBlank { "Versi terbaru aplikasi siap diunduh dari menu Pengaturan." }
        val item = InAppNotificationItem(
            id = id,
            category = "Pengumuman",
            title = title,
            body = body.take(160),
            targetAudience = "Semua Pengguna",
            routeName = AppRoute.PENGATURAN.name,
            dateLabel = Formatters.nowTimestampLabel(),
            timestampMs = System.currentTimeMillis(),
            isRead = false
        )
        val merged = (listOf(item) + _inAppNotifications.value.filter { it.id != id }).take(80)
        _inAppNotifications.value = merged
        viewModelScope.launch {
            prefs.saveInAppNotifications(uid, merged)
            prefs.saveNotifSeenKeys(uid, seenNotifKeys)
        }
        NotificationHelper.postNotification(
            context = app,
            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENT,
            notificationId = id.hashCode(),
            title = title,
            body = body
        )
    }

    fun checkForAppUpdate(manual: Boolean = true) {
        val current = _appReleaseConfig.value
        val isStaff = RoleAccess.canManageUsers(currentRole.value)
        val jsonUrl = current?.versionJsonUrl?.trim().orEmpty().ifBlank {
            val web = current?.webPageUrl?.trim().orEmpty()
            if (AppUpdateHelper.isSafeHttpsUrl(web)) web.trimEnd('/') + "/version.json" else ""
        }
        if (!AppUpdateHelper.isSafeHttpsUrl(jsonUrl)) {
            if (current != null && current.isSharedToUsers && AppUpdateHelper.isUpdateAvailable(current)) {
                _updateDialogRelease.value = current
                _updateStatusNote.value = "Pembaruan v${current.latestVersionName} tersedia dari server pesantren."
            } else if (manual) {
                val msg = if (isStaff) {
                    "URL rilis GitHub Pages belum diatur. Silakan lengkapi di Panel Rilis APK."
                } else {
                    "Tidak ada pembaruan yang dibagikan saat ini."
                }
                _updateStatusNote.value = msg
                showMessage(msg)
            }
            return
        }
        if (_isCheckingUpdate.value) return
        _isCheckingUpdate.value = true
        viewModelScope.launch {
            AppUpdateHelper.fetchRemoteVersionJson(jsonUrl)
                .onSuccess { remote ->
                    val merged = AppUpdateHelper.mergeLatestRelease(
                        _appReleaseConfig.value,
                        remote
                    )
                    _appReleaseConfig.value = merged

                    if (merged != null && AppUpdateHelper.isUpdateAvailable(merged)) {
                        if (merged.isSharedToUsers) {
                            _updateStatusNote.value = "Tersedia versi terbaru v${merged.latestVersionName}!"
                            if (manual || merged.latestVersionCode > dismissedUpdateVersionCode) {
                                _updateDialogRelease.value = merged
                            }
                        } else {
                            _updateDialogRelease.value = null
                            val msg = if (isStaff) {
                                "Versi web v${merged.latestVersionName} ditemukan (belum dibagikan ke pengguna). Aktifkan saklar di Panel Rilis untuk membagikan."
                            } else {
                                "Tidak ada pembaruan yang dibagikan saat ini."
                            }
                            _updateStatusNote.value = msg
                            if (manual) showMessage(msg)
                        }
                    } else {
                        val msg = "Aplikasi sudah versi terbaru (v${com.example.BuildConfig.VERSION_NAME})."
                        _updateStatusNote.value = msg
                        if (manual) showMessage(msg)
                    }
                }
                .onFailure { err ->
                    val note = err.message ?: "Gagal memeriksa pembaruan dari web."
                    _updateStatusNote.value = note
                    if (manual) showMessage(note)
                }
            _isCheckingUpdate.value = false
        }
    }

    fun openUpdateDialog() {
        val rel = _appReleaseConfig.value ?: return
        val isStaff = RoleAccess.canManageUsers(currentRole.value)
        if ((rel.isSharedToUsers || isStaff) && AppUpdateHelper.isUpdateAvailable(rel)) {
            _updateDialogRelease.value = rel
        } else {
            showMessage("Tidak ada pembaruan yang dibagikan saat ini.")
        }
    }

    fun dismissUpdateDialog() {
        val current = _updateDialogRelease.value
        if (current != null) {
            dismissedUpdateVersionCode = maxOf(
                dismissedUpdateVersionCode,
                current.latestVersionCode
            )
        }
        _updateDialogRelease.value = null
    }

    fun saveAppReleaseConfig(config: AppReleaseConfig) {
        if (!RoleAccess.canManageUsers(currentRole.value)) {
            showMessage("Hanya Admin Terpadu & Super Admin yang dapat mengelola rilis APK.")
            return
        }
        viewModelScope.launch {
            val actorName = _currentUser.value?.fullName?.ifBlank { "Admin" } ?: "Admin"
            val finalConfig = config.copy(
                isForceUpdate = false,
                sharedAtLabel = if (config.isSharedToUsers) Formatters.nowTimestampLabel() else "",
                updatedBy = actorName
            )
            cloudRepo.saveAppReleaseConfig(finalConfig, actorName)
                .onSuccess {
                    _appReleaseConfig.value = finalConfig
                    lastRemoteCheckedUrl = ""
                    if (finalConfig.isSharedToUsers) {
                        dismissedUpdateVersionCode = 0
                        lastNotifiedUpdateVersionCode = 0
                        showMessage("Update APK disimpan & langsung dibagikan ke seluruh akun.")
                    } else {
                        _updateDialogRelease.value = null
                        showMessage("Pengaturan rilis disimpan sebagai draf (tanpa notifikasi ke pengguna).")
                    }
                    if (AppUpdateHelper.isSafeHttpsUrl(finalConfig.versionJsonUrl)) {
                        checkForAppUpdate(manual = false)
                    }
                }
                .onFailure { err ->
                    showMessage("Gagal menyimpan rilis APK: ${err.message}")
                }
        }
    }

    fun updateOwnDisplayName(newFullName: String) {
        val clean = newFullName.trim()
        if (clean.length < 3) {
            showMessage("Nama akun minimal 3 karakter.")
            return
        }
        val actor = _currentUser.value ?: run {
            showMessage("Silakan masuk terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            cloudRepo.updateOwnDisplayName(clean)
                .onSuccess {
                    repo.updateUserFullName(actor, clean)
                    _currentUser.value = actor.copy(fullName = clean)
                    _cloudProfile.value = _cloudProfile.value?.copy(fullName = clean)
                    showMessage("Nama akun berhasil diperbarui menjadi \"$clean\".")
                }
                .onFailure { err ->
                    showMessage("Gagal memperbarui nama akun: ${err.message}")
                }
        }
    }

    private fun runAction(block: suspend (UserAccount) -> Result<String>) {
        val actor = _currentUser.value ?: run {
            showMessage("Silakan masuk terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            block(actor)
                .onSuccess { showMessage(it) }
                .onFailure { err -> showMessage(err.message ?: "Terjadi kesalahan.") }
        }
    }
}
