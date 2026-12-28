package com.example.bahtsul.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MyRimutApp
import com.example.bahtsul.ai.BahtsulAiService
import com.example.bahtsul.data.*
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private const val TAG = "BahtsulMasailVM"

class BahtsulMasailViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MyRimutApp
    private val repo by lazy { BahtsulRepository(app) }
    private val aiService by lazy { BahtsulAiService() }

    private var observersJob: Job? = null
    private var attachedUid: String? = null
    private var autoSeedAttemptedUid: String? = null

    private val _isSeedingCatalog = MutableStateFlow(false)
    val isSeedingCatalog: StateFlow<Boolean> = _isSeedingCatalog.asStateFlow()

    private val _currentMenu = MutableStateFlow(BahtsulMenu.DASHBOARD)
    val currentMenu: StateFlow<BahtsulMenu> = _currentMenu.asStateFlow()

    private val _simpleTab = MutableStateFlow(BahtsulSimpleTab.TANYA_3D)
    val simpleTab: StateFlow<BahtsulSimpleTab> = _simpleTab.asStateFlow()

    private val _privateQaList = MutableStateFlow<List<PrivateQaEntry>>(emptyList())
    val privateQaList: StateFlow<List<PrivateQaEntry>> = _privateQaList.asStateFlow()

    private val _fourMadzhabState = MutableStateFlow<FourMadzhabUiState>(FourMadzhabUiState.Idle)
    val fourMadzhabState: StateFlow<FourMadzhabUiState> = _fourMadzhabState.asStateFlow()

    private val _selectedMazhab = MutableStateFlow(MazhabOption.SYAFIYYAH)
    val selectedMazhab: StateFlow<MazhabOption> = _selectedMazhab.asStateFlow()

    private val _roomViewMode = MutableStateFlow(RoomViewMode.VIRTUAL_3D)
    val roomViewMode: StateFlow<RoomViewMode> = _roomViewMode.asStateFlow()

    private val _kitabList = MutableStateFlow<List<KitabEntry>>(emptyList())
    val kitabList: StateFlow<List<KitabEntry>> = _kitabList.asStateFlow()

    private val _chunks = MutableStateFlow<List<KitabChunk>>(emptyList())
    val chunks: StateFlow<List<KitabChunk>> = _chunks.asStateFlow()

    private val _ingestionJobs = MutableStateFlow<List<IngestionJob>>(emptyList())
    val ingestionJobs: StateFlow<List<IngestionJob>> = _ingestionJobs.asStateFlow()

    private val _problems = MutableStateFlow<List<BahtsulProblem>>(emptyList())
    val problems: StateFlow<List<BahtsulProblem>> = _problems.asStateFlow()

    private val _sessions = MutableStateFlow<List<BahtsulSession>>(emptyList())
    val sessions: StateFlow<List<BahtsulSession>> = _sessions.asStateFlow()

    private val _discussions = MutableStateFlow<List<BahtsulMessage>>(emptyList())
    val discussions: StateFlow<List<BahtsulMessage>> = _discussions.asStateFlow()

    private val _decisions = MutableStateFlow<List<BahtsulDecision>>(emptyList())
    val decisions: StateFlow<List<BahtsulDecision>> = _decisions.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<BahtsulAuditLog>>(emptyList())
    val auditLogs: StateFlow<List<BahtsulAuditLog>> = _auditLogs.asStateFlow()

    private val _aiSettings = MutableStateFlow(BahtsulAiSettings())
    val aiSettings: StateFlow<BahtsulAiSettings> = _aiSettings.asStateFlow()

    private val _aiUsageLogs = MutableStateFlow<List<BahtsulAiUsageLog>>(emptyList())
    val aiUsageLogs: StateFlow<List<BahtsulAiUsageLog>> = _aiUsageLogs.asStateFlow()

    private val _aiState = MutableStateFlow<AiQueryUiState>(AiQueryUiState.Idle)
    val aiState: StateFlow<AiQueryUiState> = _aiState.asStateFlow()

    private val _activeSessionId = MutableStateFlow("")
    val activeSessionId: StateFlow<String> = _activeSessionId.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    fun notify(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun selectMenu(menu: BahtsulMenu) {
        _currentMenu.value = menu
    }

    fun selectSimpleTab(tab: BahtsulSimpleTab) {
        _simpleTab.value = tab
    }

    fun resetFourMadzhabState() {
        _fourMadzhabState.value = FourMadzhabUiState.Idle
    }

    fun selectMazhab(mazhab: MazhabOption) {
        _selectedMazhab.value = mazhab
    }

    fun setRoomViewMode(mode: RoomViewMode) {
        _roomViewMode.value = mode
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
    }

    fun resetAiState() {
        _aiState.value = AiQueryUiState.Idle
    }

    fun attachIfAllowed(role: UserRole, profile: CloudUserProfile?) {
        if (profile == null || !BahtsulAccessPolicy.canAccess(role, profile)) {
            observersJob?.cancel()
            observersJob = null
            attachedUid = null
            return
        }
        if (attachedUid == profile.uid && observersJob?.isActive == true) return
        attachedUid = profile.uid
        observersJob?.cancel()
        observersJob = viewModelScope.launch {
            launch {
                repo.observeKitab().catch { Log.w(TAG, "observeKitab: ${it.message}") }.collect { list ->
                    _kitabList.value = list
                    val canSeed = BahtsulAccessPolicy.canProposeReference(role, profile)
                    if (canSeed && autoSeedAttemptedUid != profile.uid) {
                        autoSeedAttemptedUid = profile.uid
                        val existingChecksums = list.map { it.checksumHash }.toSet()
                        val hasMissing = BahtsulLegalCatalogSeeder.allCatalogEntries.any {
                            BahtsulLegalCatalogSeeder.deterministicChecksum(it) !in existingChecksums
                        }
                        if (hasMissing) {
                            seedLegalCatalog(profile, auto = true)
                        }
                    }
                }
            }
            launch {
                repo.observePrivateQa(profile.uid)
                    .catch { Log.w(TAG, "observePrivateQa: ${it.message}") }
                    .collect { _privateQaList.value = it }
            }
            launch { repo.observeChunks().catch { Log.w(TAG, "observeChunks: ${it.message}") }.collect { _chunks.value = it } }
            launch { repo.observeIngestionJobs().catch { Log.w(TAG, "observeJobs: ${it.message}") }.collect { _ingestionJobs.value = it } }
            launch { repo.observeProblems().catch { Log.w(TAG, "observeProblems: ${it.message}") }.collect { _problems.value = it } }
            launch {
                repo.observeSessions().catch { Log.w(TAG, "observeSessions: ${it.message}") }.collect { list ->
                    _sessions.value = list
                    if (_activeSessionId.value.isBlank() && list.isNotEmpty()) {
                        _activeSessionId.value = list.first().id
                    }
                }
            }
            launch { repo.observeDiscussions().catch { Log.w(TAG, "observeDiscussions: ${it.message}") }.collect { _discussions.value = it } }
            launch { repo.observeDecisions().catch { Log.w(TAG, "observeDecisions: ${it.message}") }.collect { _decisions.value = it } }
            launch { repo.observeAuditLogs().catch { Log.w(TAG, "observeAudit: ${it.message}") }.collect { _auditLogs.value = it } }
            launch { repo.observeAiSettings().catch { Log.w(TAG, "observeAiSettings: ${it.message}") }.collect { _aiSettings.value = it } }
            launch { repo.observeAiUsageLogs().catch { Log.w(TAG, "observeAiUsage: ${it.message}") }.collect { _aiUsageLogs.value = it } }
        }
    }

    /**
     * Harakat-insensitive Arabic + Indonesian ibarat retrieval across verified/imported chunks.
     */
    fun searchIbarat(
        query: String,
        mazhabFilter: String = "ALL",
        fanFilter: String = "ALL",
        kitabIdFilter: String? = null
    ): List<KitabChunk> {
        val normQuery = normalizeArabic(query)
        val rawLower = query.trim().lowercase()
        val tokens = rawLower.split(Regex("\\s+")).filter { it.length >= 2 }
        val arabTokens = normQuery.split(Regex("\\s+")).filter { it.length >= 2 }

        return _chunks.value.filter { c ->
            (kitabIdFilter == null || c.kitabId == kitabIdFilter) &&
                (mazhabFilter == "ALL" || c.mazhab == mazhabFilter) &&
                (fanFilter == "ALL" || c.fanIlmu.equals(fanFilter, ignoreCase = true)) &&
                (rawLower.isBlank() ||
                    c.arabicNormalized.contains(normQuery) ||
                    c.translationId.lowercase().contains(rawLower) ||
                    c.chapter.lowercase().contains(rawLower) ||
                    c.kitabTitle.lowercase().contains(rawLower) ||
                    arabTokens.any { c.arabicNormalized.contains(it) } ||
                    tokens.any { c.translationId.lowercase().contains(it) || c.chapter.lowercase().contains(it) })
        }
    }

    private fun scoreChunk(chunk: KitabChunk, query: String): Int {
        val normQ = normalizeArabic(query)
        val lowQ = query.trim().lowercase()
        var score = if (chunk.isVerified) 3 else 1
        if (normQ.isNotBlank() && chunk.arabicNormalized.contains(normQ)) score += 12
        if (lowQ.isNotBlank() && chunk.translationId.lowercase().contains(lowQ)) score += 10
        val tokens = lowQ.split(Regex("\\s+")).filter { it.length >= 3 }
        tokens.forEach { t ->
            if (chunk.translationId.lowercase().contains(t)) score += 3
            if (chunk.chapter.lowercase().contains(t)) score += 2
            if (chunk.kitabTitle.lowercase().contains(t)) score += 1
        }
        val arabTokens = normQ.split(Regex("\\s+")).filter { it.length >= 2 }
        arabTokens.forEach { t ->
            if (chunk.arabicNormalized.contains(t)) score += 4
        }
        return score
    }

    fun askBahtsulAi(
        actor: CloudUserProfile,
        question: String,
        modeLabel: String,
        mazhabFocus: String,
        restrictKitab: KitabEntry? = null,
        restrictVolume: String = ""
    ) {
        if (question.trim().length < 5) {
            _aiState.value = AiQueryUiState.Error("Pertanyaan terlalu singkat (minimal 5 karakter).")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiQueryUiState.CheckingQuota
            try {
                val quota = repo.checkQuotaBeforeAi(actor.uid, _aiSettings.value)
                if (!quota.allowed) {
                    _aiState.value = AiQueryUiState.QuotaExhausted(quota.reason)
                    return@launch
                }

                _aiState.value = AiQueryUiState.RetrievingSources
                val pool = _chunks.value.filter { chunk ->
                    val kitabOk = restrictKitab == null || chunk.kitabId == restrictKitab.id
                    val volOk = restrictVolume.isBlank() || chunk.volume.equals(restrictVolume.trim(), ignoreCase = true)
                    val mazhabOk = restrictKitab != null ||
                        mazhabFocus == MazhabOption.LINTAS_MAZHAB.code ||
                        mazhabFocus == "ALL" ||
                        chunk.mazhab == mazhabFocus
                    kitabOk && volOk && mazhabOk
                }

                val ranked = pool
                    .map { it to scoreChunk(it, question) }
                    .filter { (chunk, score) ->
                        // Require genuine match (at least one token/phrase beyond base verification bonus)
                        val base = if (chunk.isVerified) 3 else 1
                        score > base || (restrictKitab != null && pool.size <= 6)
                    }
                    .sortedByDescending { it.second }
                    .map { it.first }
                    .take(6)

                if (ranked.isEmpty()) {
                    val scopeDesc = when {
                        restrictKitab != null -> "${restrictKitab.titleLatin}${if (restrictVolume.isNotBlank()) " Jilid $restrictVolume" else ""}"
                        mazhabFocus != "ALL" -> "Mazhab $mazhabFocus"
                        else -> "Perpustakaan Terindeks MY RIMUT"
                    }
                    repo.recordAiUsage(actor, modeLabel, "none-no-source", 0, "NO_SOURCE_FOUND")
                    _aiState.value = AiQueryUiState.NoSourceFound(
                        message = "Tidak ditemukan ibarat/potongan teks yang sesuai pada sumber yang tersedia ($scopeDesc). Sistem menolak mengarang kutipan, halaman, atau fatwa.",
                        searchedScope = scopeDesc
                    )
                    return@launch
                }

                _aiState.value = AiQueryUiState.Generating
                val answer = aiService.analyzeWithSources(
                    question = question,
                    modeLabel = modeLabel,
                    mazhabFocus = mazhabFocus,
                    chunks = ranked
                )
                repo.recordAiUsage(actor, modeLabel, answer.modelUsed, answer.usedChunks.size, "SUCCESS")
                _aiState.value = AiQueryUiState.Success(answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiState.value = AiQueryUiState.Error("Permintaan AI melebihi batas waktu. Silakan coba kembali.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                repo.recordAiUsage(actor, modeLabel, "error", 0, "ERROR")
                _aiState.value = AiQueryUiState.Error(formatAiError(e))
            }
        }
    }

    private suspend fun probeAppCheckTokenStatus(): String =
        kotlinx.coroutines.withTimeoutOrNull(4_500L) {
            kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                runCatching {
                    com.google.firebase.appcheck.FirebaseAppCheck.getInstance()
                        .getAppCheckToken(true)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) {
                                cont.resumeWith(Result.success("Token SDK valid (awal=${result.token.take(6)}..., len=${result.token.length})"))
                            }
                        }
                        .addOnFailureListener { err ->
                            if (cont.isActive) {
                                val msg = buildString {
                                    append(err.javaClass.simpleName)
                                    append(": ")
                                    append(err.localizedMessage.orEmpty().ifBlank { "tanpa pesan" })
                                }
                                cont.resumeWith(Result.success("Gagal ambil token SDK -> ${msg.take(260)}"))
                            }
                        }
                }.onFailure { err ->
                    if (cont.isActive) {
                        cont.resumeWith(Result.success("Exception panggil AppCheck -> ${err.localizedMessage ?: err.javaClass.simpleName}"))
                    }
                }
            }
        } ?: "Timeout menguji token App Check (4.5 detik)"

    private suspend fun formatAiError(e: Exception): String {
        val rawMsg = buildString {
            append(e.localizedMessage.orEmpty().trim())
            val causeMsg = e.cause?.localizedMessage?.trim().orEmpty()
            if (causeMsg.isNotBlank() && causeMsg !in this.toString()) {
                if (isNotEmpty()) append(" • ")
                append(causeMsg)
            }
        }.ifBlank { e.javaClass.simpleName }

        val low = rawMsg.lowercase()
        val diag = com.example.bahtsul.ai.AppCheckDiagnostics
        return when {
            "app check" in low || "403" in low || "attestation" in low -> {
                val probe = probeAppCheckTokenStatus()
                buildString {
                    append("Akses Firebase AI Logic ditolak (403 / App Check).\n")
                    append("Detail server: ${rawMsg.take(260)}\n")
                    append("Uji token perangkat: $probe\n")
                    append("Status perangkat: ${diag.mode} • ${diag.detail}")
                    if (diag.mode == "RECAPTCHA_RELEASE") {
                        append("\nTips APK rilis: pastikan SHA-1 & SHA-256 keystore rilis serta reCAPTCHA Enterprise Android terdaftar di Firebase Console.")
                    }
                }
            }
            "quota" in low || "429" in low ->
                "Batas permintaan gratis Gemini sedang penuh (429). Coba beberapa saat lagi.\nDetail: ${rawMsg.take(160)}"
            else -> rawMsg.take(360)
        }
    }

    fun askFourMadzhab(
        actor: CloudUserProfile,
        question: String,
        selectedMazhabs: List<MazhabOption> = MazhabOption.fourMazhab
    ) {
        val cleanQ = question.trim()
        if (cleanQ.length < 5) {
            _fourMadzhabState.value = FourMadzhabUiState.Error("Pertanyaan terlalu singkat (minimal 5 karakter).")
            return
        }
        val activeMazhabs = selectedMazhabs
            .filter { it in MazhabOption.fourMazhab }
            .distinct()
            .ifEmpty { MazhabOption.fourMazhab }
        val activeCodes = activeMazhabs.map { it.code }.toSet()
        val usageMode = if (activeMazhabs.size == 4) {
            "Tanya 4 Madzhab (3D)"
        } else {
            "Tanya ${activeMazhabs.joinToString("/") { it.label }}"
        }

        viewModelScope.launch {
            _fourMadzhabState.value = FourMadzhabUiState.CheckingQuota
            try {
                val quota = repo.checkQuotaBeforeAi(actor.uid, _aiSettings.value)
                if (!quota.allowed) {
                    _fourMadzhabState.value = FourMadzhabUiState.QuotaExhausted(quota.reason)
                    return@launch
                }

                _fourMadzhabState.value = FourMadzhabUiState.Generating
                val matchedChunks = _chunks.value
                    .filter { it.mazhab in activeCodes || it.mazhab == MazhabOption.LINTAS_MAZHAB.code }
                    .map { it to scoreChunk(it, cleanQ) }
                    .filter { (chunk, score) -> score > if (chunk.isVerified) 3 else 1 }
                    .sortedByDescending { it.second }
                    .map { it.first }
                    .take(6)

                val catalogHintTitles = _kitabList.value
                    .filter {
                        it.sourceStatus == KitabSourceStatus.SOURCE_LINKED.code &&
                            (it.mazhab in activeCodes || it.mazhab == MazhabOption.LINTAS_MAZHAB.code)
                    }
                    .map { it.titleLatin }
                    .take(24)

                val answer = aiService.answerFourMadzhab(
                    question = cleanQ,
                    selectedMazhabs = activeMazhabs,
                    verifiedChunks = matchedChunks,
                    availableCatalogTitles = catalogHintTitles
                )
                repo.recordAiUsage(
                    actor = actor,
                    mode = usageMode,
                    modelUsed = answer.modelUsed,
                    retrievedChunks = matchedChunks.size,
                    status = "SUCCESS"
                )
                repo.savePrivateQa(actor, cleanQ, answer)
                    .onFailure { Log.w(TAG, "savePrivateQa failed: ${it.message}") }

                _fourMadzhabState.value = FourMadzhabUiState.Success(cleanQ, answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "4-madzhab AI timed out", e)
                _fourMadzhabState.value = FourMadzhabUiState.Error("Permintaan AI melebihi batas waktu. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "4-madzhab AI failed", e)
                repo.recordAiUsage(actor, usageMode, "error", 0, "ERROR")
                _fourMadzhabState.value = FourMadzhabUiState.Error(formatAiError(e))
            }
        }
    }

    fun deletePrivateQa(qaId: String) {
        viewModelScope.launch {
            repo.deletePrivateQa(qaId)
                .onSuccess { notify("Riwayat pertanyaan dihapus dari arsip pribadi.") }
                .onFailure { notify(it.message ?: "Gagal menghapus riwayat.") }
        }
    }

    fun addKitab(actor: CloudUserProfile, entry: KitabEntry) {
        viewModelScope.launch {
            repo.addKitab(actor, entry, _kitabList.value)
                .onSuccess { notify("Katalog kitab \"${entry.titleLatin}\" berhasil disimpan.") }
                .onFailure { notify(it.message ?: "Gagal menyimpan kitab.") }
        }
    }

    fun importBatchCsv(actor: CloudUserProfile, csvText: String) {
        viewModelScope.launch {
            repo.importKitabBatchCsv(actor, csvText, _kitabList.value)
                .onSuccess { notify(it.summary) }
                .onFailure { notify(it.message ?: "Gagal impor CSV.") }
        }
    }

    fun seedLegalCatalog(actor: CloudUserProfile, auto: Boolean = false) {
        if (_isSeedingCatalog.value) return
        viewModelScope.launch {
            _isSeedingCatalog.value = true
            try {
                BahtsulLegalCatalogSeeder.seedIdempotent(repo, actor, _kitabList.value)
                    .onSuccess { res ->
                        if (!auto || res.addedCount > 0) {
                            notify(res.summary)
                        }
                    }
                    .onFailure { err ->
                        Log.w(TAG, "seedLegalCatalog failed: ${err.message}")
                        if (!auto) notify(err.message ?: "Gagal menyinkronkan katalog PDF legal.")
                    }
            } finally {
                _isSeedingCatalog.value = false
            }
        }
    }

    fun addChunk(
        actor: CloudUserProfile,
        kitab: KitabEntry,
        volume: String,
        page: String,
        chapter: String,
        arabicText: String,
        translationId: String,
        contextBefore: String,
        contextAfter: String,
        markVerified: Boolean
    ) {
        viewModelScope.launch {
            repo.addKitabChunk(
                actor, kitab, volume, page, chapter, arabicText,
                translationId, contextBefore, contextAfter, markVerified
            ).onSuccess {
                notify("Ibarat ${kitab.titleLatin} Jilid $volume Hal. $page berhasil disimpan.")
            }.onFailure {
                notify(it.message ?: "Gagal menyimpan ibarat.")
            }
        }
    }

    fun updateKitabStatus(actor: CloudUserProfile, kitab: KitabEntry, status: KitabSourceStatus) {
        viewModelScope.launch {
            repo.verifyKitab(actor, kitab, status)
                .onSuccess { notify("Status ${kitab.titleLatin} diperbarui ke ${status.label}.") }
                .onFailure { notify(it.message ?: "Gagal mengubah status kitab.") }
        }
    }

    fun submitProblem(
        actor: CloudUserProfile,
        title: String,
        description: String,
        fanIlmu: String,
        mazhab: String,
        urgency: String,
        initialRef: String
    ) {
        viewModelScope.launch {
            repo.submitProblem(actor, title, description, fanIlmu, mazhab, urgency, initialRef)
                .onSuccess { notify("Permasalahan berhasil diajukan ke Bahtsul Masail.") }
                .onFailure { notify(it.message ?: "Gagal mengajukan masalah.") }
        }
    }

    fun createSession(
        actor: CloudUserProfile,
        title: String,
        problem: BahtsulProblem?,
        mazhab: String,
        scheduleLabel: String
    ) {
        viewModelScope.launch {
            repo.createSession(actor, title, problem, mazhab, scheduleLabel)
                .onSuccess { id ->
                    _activeSessionId.value = id
                    notify("Ruang musyawarah berhasil dibuka.")
                }
                .onFailure { notify(it.message ?: "Gagal membuka sesi.") }
        }
    }

    fun joinOrSpeak(actor: CloudUserProfile, session: BahtsulSession, seatRole: String, requestSpeaker: Boolean) {
        viewModelScope.launch {
            repo.joinOrSpeakInSession(actor, session, seatRole, requestSpeaker)
                .onSuccess {
                    if (requestSpeaker) notify("Anda kini menjadi pembicara aktif di majelis.")
                    else notify("Kursi Anda (${seatRole}) tercatat di majelis.")
                }
                .onFailure { notify(it.message ?: "Gagal memperbarui kursi.") }
        }
    }

    fun postMessage(
        actor: CloudUserProfile,
        sessionId: String,
        problemId: String,
        mazhab: String,
        messageType: String,
        content: String,
        linkedChunk: KitabChunk?
    ) {
        viewModelScope.launch {
            repo.postMessage(actor, sessionId, problemId, mazhab, messageType, content, linkedChunk)
                .onSuccess { notify("Pesan diskusi berhasil dikirim.") }
                .onFailure { notify(it.message ?: "Gagal mengirim pesan.") }
        }
    }

    fun saveDecisionDraft(
        actor: CloudUserProfile,
        problem: BahtsulProblem,
        title: String,
        mazhab: String,
        conclusion: String,
        ibaratRefs: String,
        discussionNotes: String
    ) {
        viewModelScope.launch {
            repo.saveDecisionDraft(actor, problem, title, mazhab, conclusion, ibaratRefs, discussionNotes)
                .onSuccess { notify("Draft perumusan keputusan berhasil dibuat.") }
                .onFailure { notify(it.message ?: "Gagal membuat draft.") }
        }
    }

    fun transitionDecision(
        actor: CloudUserProfile,
        decision: BahtsulDecision,
        target: DecisionStatus,
        note: String,
        canRatify: Boolean
    ) {
        viewModelScope.launch {
            repo.transitionDecisionStatus(actor, decision, target, note, canRatify)
                .onSuccess { notify("Status keputusan diperbarui ke ${target.label}.") }
                .onFailure { notify(it.message ?: "Gagal memperbarui status keputusan.") }
        }
    }

    fun updateAiSettings(actor: CloudUserProfile, settings: BahtsulAiSettings) {
        viewModelScope.launch {
            repo.updateAiSettings(actor, settings)
                .onSuccess { notify("Pengaturan AI & kuota berhasil disimpan.") }
                .onFailure { notify(it.message ?: "Gagal menyimpan pengaturan AI.") }
        }
    }

    fun setUserDualUstazFlag(actor: CloudUserProfile, targetUid: String, enabled: Boolean) {
        viewModelScope.launch {
            repo.setUserDualUstazFlag(actor, targetUid, enabled)
                .onSuccess { notify("Akses ganda Ustaz diperbarui.") }
                .onFailure { notify(it.message ?: "Gagal memperbarui akses pengguna.") }
        }
    }

    override fun onCleared() {
        observersJob?.cancel()
        super.onCleared()
    }
}
