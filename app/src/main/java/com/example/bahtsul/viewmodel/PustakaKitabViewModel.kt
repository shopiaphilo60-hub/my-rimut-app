package com.example.bahtsul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MyRimutApp
import com.example.bahtsul.data.*
import com.example.data.cloud.CloudUserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Standalone ViewModel for Pustaka Kitab (320+ curated kitab across 12 fan ilmu).
 * Zero AI / App Check dependency — uses Firestore sync plus local catalog fallback.
 */
class PustakaKitabViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MyRimutApp
    private val repo by lazy { BahtsulRepository(app) }

    private var observersJob: Job? = null
    private var attachedUid: String? = null

    private val localBaseline: List<KitabEntry> by lazy {
        BahtsulLegalCatalogSeeder.allCatalogEntries.map { entry ->
            val hash = BahtsulLegalCatalogSeeder.deterministicChecksum(entry)
            entry.copy(
                id = BahtsulLegalCatalogSeeder.deterministicDocId(entry),
                checksumHash = hash
            )
        }
    }

    private val _kitabList = MutableStateFlow<List<KitabEntry>>(localBaseline)
    val kitabList: StateFlow<List<KitabEntry>> = _kitabList.asStateFlow()

    private val _ingestionJobs = MutableStateFlow<List<IngestionJob>>(emptyList())
    val ingestionJobs: StateFlow<List<IngestionJob>> = _ingestionJobs.asStateFlow()

    private val _isSeedingCatalog = MutableStateFlow(false)
    val isSeedingCatalog: StateFlow<Boolean> = _isSeedingCatalog.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    fun attach(actor: CloudUserProfile) {
        if (attachedUid == actor.uid && observersJob?.isActive == true) return
        attachedUid = actor.uid
        observersJob?.cancel()
        observersJob = viewModelScope.launch {
            launch {
                repo.observeKitab()
                    .catch { emit(emptyList()) }
                    .collect { remote ->
                        _kitabList.value = mergeWithLocalCatalog(remote)
                    }
            }
            launch {
                repo.observeIngestionJobs()
                    .catch { emit(emptyList()) }
                    .collect { _ingestionJobs.value = it }
            }
        }
    }

    private fun mergeWithLocalCatalog(remote: List<KitabEntry>): List<KitabEntry> {
        if (remote.isEmpty()) return localBaseline
        val byKey = LinkedHashMap<String, KitabEntry>(remote.size + localBaseline.size)
        fun keyOf(e: KitabEntry): String = e.checksumHash.ifBlank {
            BahtsulLegalCatalogSeeder.deterministicChecksum(e)
        }
        remote.forEach { byKey[keyOf(it)] = it }
        localBaseline.forEach { entry ->
            val k = keyOf(entry)
            if (k !in byKey) byKey[k] = entry
        }
        return byKey.values.toList()
    }

    fun syncCatalogToCloud(actor: CloudUserProfile) {
        if (_isSeedingCatalog.value) return
        viewModelScope.launch {
            _isSeedingCatalog.value = true
            val res = BahtsulLegalCatalogSeeder.seedIdempotent(repo, actor, _kitabList.value)
            _isSeedingCatalog.value = false
            res.onSuccess { _toastMessage.tryEmit(it.summary) }
                .onFailure { _toastMessage.tryEmit("Gagal sinkronisasi katalog: ${it.localizedMessage ?: "Coba lagi."}") }
        }
    }

    fun addKitab(actor: CloudUserProfile, entry: KitabEntry) {
        viewModelScope.launch {
            repo.addKitab(actor, entry, _kitabList.value)
                .onSuccess { _toastMessage.tryEmit("Kitab \"${entry.titleLatin}\" ditambahkan.") }
                .onFailure { _toastMessage.tryEmit("Gagal menambah kitab: ${it.localizedMessage}") }
        }
    }

    fun importBatchCsv(actor: CloudUserProfile, csvText: String) {
        viewModelScope.launch {
            repo.importKitabBatchCsv(actor, csvText, _kitabList.value)
                .onSuccess { job -> _toastMessage.tryEmit(job.summary) }
                .onFailure { _toastMessage.tryEmit("Gagal impor CSV: ${it.localizedMessage}") }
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
        ctxBefore: String,
        ctxAfter: String,
        markVerified: Boolean
    ) {
        viewModelScope.launch {
            repo.addKitabChunk(actor, kitab, volume, page, chapter, arabicText, translationId, ctxBefore, ctxAfter, markVerified)
                .onSuccess { _toastMessage.tryEmit("Kutipan/teks untuk \"${kitab.titleLatin}\" tersimpan.") }
                .onFailure { _toastMessage.tryEmit("Gagal menyimpan kutipan: ${it.localizedMessage}") }
        }
    }

    fun updateStatus(actor: CloudUserProfile, kitab: KitabEntry, newStatus: KitabSourceStatus) {
        viewModelScope.launch {
            repo.verifyKitab(actor, kitab, newStatus)
                .onSuccess { _toastMessage.tryEmit("Status \"${kitab.titleLatin}\" diubah ke ${newStatus.label}.") }
                .onFailure { _toastMessage.tryEmit("Gagal ubah status: ${it.localizedMessage}") }
        }
    }

    override fun onCleared() {
        observersJob?.cancel()
        super.onCleared()
    }
}
