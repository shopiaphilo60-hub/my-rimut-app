package com.example.bahtsul.data

import android.content.Context
import com.example.R
import com.example.data.cloud.CloudUserProfile
import com.example.data.cloud.OperationType
import com.example.data.cloud.handleFirestoreError
import com.example.data.cloud.sanitizeFirestoreId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BatchImportResult(
    val total: Int,
    val succeeded: Int,
    val skippedDuplicates: Int,
    val failed: Int,
    val summary: String
)

data class QuotaCheckResult(
    val allowed: Boolean,
    val reason: String = "",
    val globalUsed: Int = 0,
    val userUsed: Int = 0,
    val settings: BahtsulAiSettings = BahtsulAiSettings()
)

class BahtsulRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun nowLabel(): String =
        SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date())

    private inline fun <reified T : Any> observeCollection(
        collection: String,
        crossinline sortKey: (T) -> String = { "" }
    ): Flow<List<T>> = flow {
        if (auth.currentUser == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(collection)
                .snapshots()
                .map { snap ->
                    snap.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { sortKey(it) }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, collection)
                    throw error
                }
        )
    }

    fun observeKitab(): Flow<List<KitabEntry>> =
        observeCollection("bahtsul_kitab") { it.titleLatin.lowercase() }

    fun observeChunks(): Flow<List<KitabChunk>> =
        observeCollection("bahtsul_kitab_chunks") { "${it.kitabId}_${it.volume}_${it.page}" }

    fun observeIngestionJobs(): Flow<List<IngestionJob>> =
        observeCollection("bahtsul_ingestion_jobs") { it.updatedAt?.seconds?.toString().orEmpty() }

    fun observeProblems(): Flow<List<BahtsulProblem>> =
        observeCollection("bahtsul_problems") { it.createdAt?.seconds?.toString().orEmpty() }

    fun observeSessions(): Flow<List<BahtsulSession>> =
        observeCollection("bahtsul_sessions") { it.updatedAt?.seconds?.toString().orEmpty() }

    fun observeDiscussions(): Flow<List<BahtsulMessage>> =
        observeCollection("bahtsul_discussions") { it.createdAt?.seconds?.toString().orEmpty() }

    fun observeDecisions(): Flow<List<BahtsulDecision>> =
        observeCollection("bahtsul_decisions") { it.updatedAt?.seconds?.toString().orEmpty() }

    fun observeAuditLogs(): Flow<List<BahtsulAuditLog>> =
        observeCollection("bahtsul_audit_logs") { it.createdAt?.seconds?.toString().orEmpty() }

    fun observeAiUsageLogs(): Flow<List<BahtsulAiUsageLog>> =
        observeCollection("bahtsul_ai_usage_logs") { it.createdAt?.seconds?.toString().orEmpty() }

    fun observeAiSettings(): Flow<BahtsulAiSettings> = flow {
        if (auth.currentUser == null) {
            emit(BahtsulAiSettings())
            return@flow
        }
        emitAll(
            db.collection("bahtsul_ai_settings").document("global")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) BahtsulAiSettings()
                    else snap.toObject(BahtsulAiSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: BahtsulAiSettings()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(BahtsulAiSettings())
                }
        )
    }

    suspend fun writeAuditLog(
        actor: CloudUserProfile,
        action: String,
        targetType: String,
        targetId: String,
        detail: String
    ) {
        val id = "log_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val payload = hashMapOf(
            "actorUid" to actor.uid,
            "actorName" to actor.fullName.ifBlank { actor.email }.take(120),
            "actorRole" to actor.roleCode.take(50),
            "action" to action.take(80),
            "targetType" to targetType.take(60),
            "targetId" to sanitizeFirestoreId(targetId),
            "detail" to detail.take(1000),
            "createdAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("bahtsul_audit_logs").document(id).set(payload).await()
        }
    }

    suspend fun addKitab(
        actor: CloudUserProfile,
        entry: KitabEntry,
        existingList: List<KitabEntry>
    ): Result<String> = runCatching {
        val titleClean = entry.titleLatin.trim()
        require(titleClean.length >= 2) { "Judul kitab minimal 2 karakter." }
        val checksum = sha256Short("${titleClean.lowercase()}|${entry.authorName.trim().lowercase()}|${entry.edition.trim().lowercase()}")
        val duplicate = existingList.firstOrNull {
            it.checksumHash == checksum ||
                (it.titleLatin.equals(titleClean, ignoreCase = true) &&
                    it.authorName.equals(entry.authorName.trim(), ignoreCase = true) &&
                    it.edition.equals(entry.edition.trim(), ignoreCase = true))
        }
        if (duplicate != null) {
            throw IllegalStateException("Kitab duplikat terdeteksi: \"${duplicate.titleLatin}\" sudah terdaftar.")
        }

        // Honest source status rule: never mark as VERIFIED_INDEXED on creation with zero chunks
        val computedStatus = when {
            entry.sourceUrl.isNotBlank() && entry.sourceStatus == KitabSourceStatus.METADATA_ONLY.code ->
                KitabSourceStatus.SOURCE_LINKED.code
            entry.sourceStatus == KitabSourceStatus.VERIFIED_INDEXED.code ->
                KitabSourceStatus.OCR_PENDING.code
            else -> entry.sourceStatus
        }

        val id = "kitab_${sanitizeFirestoreId(titleClean.take(30))}_${UUID.randomUUID().toString().take(6)}"
        val data = hashMapOf(
            "titleLatin" to titleClean.take(200),
            "titleArabic" to entry.titleArabic.trim().take(240),
            "authorName" to entry.authorName.trim().take(160),
            "fanIlmu" to entry.fanIlmu.take(60),
            "mazhab" to entry.mazhab,
            "publisher" to entry.publisher.trim().take(160),
            "edition" to entry.edition.trim().take(80),
            "totalVolumes" to entry.totalVolumes.coerceIn(1, 200),
            "sourceUrl" to entry.sourceUrl.trim().take(600),
            "sourceStatus" to computedStatus,
            "chunkCount" to 0,
            "checksumHash" to checksum,
            "notes" to entry.notes.trim().take(1000),
            "addedByUid" to actor.uid,
            "addedByName" to actor.fullName,
            "verifiedByName" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("bahtsul_kitab").document(id).set(data).await()
        writeAuditLog(actor, "ADD_KITAB", "bahtsul_kitab", id, "Menambahkan katalog kitab: $titleClean ($computedStatus)")
        id
    }

    suspend fun fetchExistingKitabChecksums(): Result<Set<String>> = runCatching {
        if (auth.currentUser == null) return@runCatching emptySet()
        val snap = db.collection("bahtsul_kitab").get().await()
        snap.documents.mapNotNull { it.getString("checksumHash")?.takeIf(String::isNotBlank) }.toSet()
    }

    suspend fun upsertSeededKitab(
        actor: CloudUserProfile,
        docId: String,
        entry: KitabEntry
    ): Result<Boolean> = runCatching {
        val ref = db.collection("bahtsul_kitab").document(docId)
        val snap = ref.get().await()
        if (snap.exists()) return@runCatching false

        val cleanUrl = entry.sourceUrl.trim()
        val safeStatus = if (cleanUrl.startsWith("https://")) {
            KitabSourceStatus.SOURCE_LINKED.code
        } else {
            KitabSourceStatus.METADATA_ONLY.code
        }
        val safeMazhab = entry.mazhab.takeIf {
            it in setOf("SYAFIYYAH", "HANAFIYAH", "MALIKIYAH", "HANABILAH", "LINTAS_MAZHAB", "UMUM")
        } ?: MazhabOption.SYAFIYYAH.code

        val data = hashMapOf(
            "titleLatin" to entry.titleLatin.trim().take(200),
            "titleArabic" to entry.titleArabic.trim().take(240),
            "authorName" to entry.authorName.trim().take(160),
            "fanIlmu" to entry.fanIlmu.ifBlank { "Fiqh" }.take(60),
            "mazhab" to safeMazhab,
            "publisher" to entry.publisher.trim().take(160),
            "edition" to entry.edition.trim().take(80),
            "totalVolumes" to entry.totalVolumes.coerceIn(1, 200),
            "sourceUrl" to cleanUrl.take(600),
            "sourceStatus" to safeStatus,
            "chunkCount" to 0,
            "checksumHash" to entry.checksumHash.ifBlank { BahtsulLegalCatalogSeeder.deterministicChecksum(entry) },
            "notes" to entry.notes.trim().take(1000),
            "addedByUid" to actor.uid,
            "addedByName" to actor.fullName.ifBlank { actor.email },
            "verifiedByName" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        ref.set(data).await()
        true
    }

    suspend fun recordIngestionJob(
        actor: CloudUserProfile,
        jobType: String,
        total: Int,
        succeeded: Int,
        skipped: Int,
        failed: Int,
        summary: String
    ) {
        val jobId = "job_${System.currentTimeMillis()}"
        runCatching {
            db.collection("bahtsul_ingestion_jobs").document(jobId).set(
                hashMapOf(
                    "jobType" to jobType,
                    "status" to if (failed == 0) "COMPLETED" else "PARTIAL",
                    "totalItems" to total,
                    "succeededItems" to succeeded,
                    "skippedDuplicates" to skipped,
                    "failedItems" to failed,
                    "summary" to summary.take(500),
                    "createdByName" to actor.fullName.ifBlank { actor.email },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun syncFromKajianKitab(
        actor: CloudUserProfile,
        namaKitab: String,
        judulArab: String,
        pengarang: String,
        bidang: String,
        mazhab: String,
        sourceUrl: String
    ): Result<Boolean> = runCatching {
        val cleanTitle = namaKitab.trim()
        if (cleanTitle.length < 2) return@runCatching false
        val fanIlmu = when (bidang.trim().lowercase()) {
            "fiqih", "fiqh" -> "Fiqh"
            "ushul fiqih", "ushul fiqh" -> "Ushul Fiqh"
            "tauhid", "akidah" -> "Akidah / Tauhid"
            "tafsir" -> "Tafsir"
            "hadis", "hadits" -> "Hadis"
            "tasawuf" -> "Tasawuf"
            "akhlak" -> "Akhlak"
            "nahwu" -> "Nahwu"
            "sharaf" -> "Sharaf"
            "balaghah" -> "Balaghah"
            else -> "Fiqh"
        }
        val cleanUrl = sourceUrl.trim().takeIf { it.startsWith("https://") }.orEmpty()
        val entry = KitabEntry(
            titleLatin = cleanTitle,
            titleArabic = judulArab.trim(),
            authorName = pengarang.trim(),
            fanIlmu = fanIlmu,
            mazhab = mazhab.ifBlank { MazhabOption.SYAFIYYAH.code },
            publisher = "Kajian Santri MY RIMUT",
            edition = "Kurikulum Pesantren",
            totalVolumes = 1,
            sourceUrl = cleanUrl,
            sourceStatus = if (cleanUrl.isNotBlank()) KitabSourceStatus.SOURCE_LINKED.code else KitabSourceStatus.METADATA_ONLY.code,
            notes = "Disinkronkan dari fitur Kajian & Pembelajaran Santri."
        )
        val checksum = BahtsulLegalCatalogSeeder.deterministicChecksum(entry)
        val docId = BahtsulLegalCatalogSeeder.deterministicDocId(entry)
        upsertSeededKitab(actor, docId, entry.copy(checksumHash = checksum)).getOrDefault(false)
    }

    suspend fun importKitabBatchCsv(
        actor: CloudUserProfile,
        csvText: String,
        existingList: List<KitabEntry>
    ): Result<BatchImportResult> = runCatching {
        val lines = csvText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toList()
        require(lines.isNotEmpty()) { "Data CSV masih kosong." }
        val known = existingList.toMutableList()
        var succeeded = 0
        var skipped = 0
        var failed = 0

        val dataLines = if (lines.first().contains("judul", ignoreCase = true) || lines.first().contains("title", ignoreCase = true)) {
            lines.drop(1)
        } else lines

        // Format: titleLatin,titleArabic,authorName,fanIlmu,mazhab,publisher,edition,totalVolumes,sourceUrl
        dataLines.forEach { raw ->
            val cols = raw.split(",").map { it.trim().removeSurrounding("\"") }
            if (cols.isEmpty() || cols[0].length < 2) {
                failed++
                return@forEach
            }
            val mazhabCode = cols.getOrNull(4)?.uppercase()?.let {
                when {
                    it.contains("SYAFI") -> MazhabOption.SYAFIYYAH.code
                    it.contains("HANAFI") -> MazhabOption.HANAFIYAH.code
                    it.contains("MALIKI") -> MazhabOption.MALIKIYAH.code
                    it.contains("HANAB") || it.contains("HAMB") -> MazhabOption.HANABILAH.code
                    it.contains("LINTAS") -> MazhabOption.LINTAS_MAZHAB.code
                    else -> MazhabOption.UMUM.code
                }
            } ?: MazhabOption.SYAFIYYAH.code
            val sourceUrl = cols.getOrNull(8).orEmpty()
            val entry = KitabEntry(
                titleLatin = cols[0],
                titleArabic = cols.getOrNull(1).orEmpty(),
                authorName = cols.getOrNull(2).orEmpty(),
                fanIlmu = cols.getOrNull(3)?.ifBlank { "Fiqh" } ?: "Fiqh",
                mazhab = mazhabCode,
                publisher = cols.getOrNull(5).orEmpty(),
                edition = cols.getOrNull(6).orEmpty(),
                totalVolumes = cols.getOrNull(7)?.toIntOrNull()?.coerceIn(1, 200) ?: 1,
                sourceUrl = sourceUrl,
                sourceStatus = if (sourceUrl.startsWith("https://")) KitabSourceStatus.SOURCE_LINKED.code else KitabSourceStatus.METADATA_ONLY.code
            )
            val result = addKitab(actor, entry, known)
            if (result.isSuccess) {
                succeeded++
                known.add(
                    entry.copy(
                        id = result.getOrThrow(),
                        checksumHash = sha256Short("${entry.titleLatin.trim().lowercase()}|${entry.authorName.trim().lowercase()}|${entry.edition.trim().lowercase()}")
                    )
                )
            } else if (result.exceptionOrNull()?.message?.contains("duplikat", ignoreCase = true) == true) {
                skipped++
            } else {
                failed++
            }
        }

        val summary = "Impor batch: $succeeded masuk, $skipped duplikat dilewati, $failed gagal."
        val jobId = "job_${System.currentTimeMillis()}"
        db.collection("bahtsul_ingestion_jobs").document(jobId).set(
            hashMapOf(
                "jobType" to "BATCH_CSV",
                "status" to if (failed == 0) "COMPLETED" else "PARTIAL",
                "totalItems" to dataLines.size,
                "succeededItems" to succeeded,
                "skippedDuplicates" to skipped,
                "failedItems" to failed,
                "summary" to summary,
                "createdByName" to actor.fullName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        BatchImportResult(dataLines.size, succeeded, skipped, failed, summary)
    }

    suspend fun addKitabChunk(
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
    ): Result<String> = runCatching {
        val cleanArab = arabicText.trim()
        require(cleanArab.isNotEmpty()) { "Teks Arab ibarat wajib diisi." }
        val chunkId = "chk_${sanitizeFirestoreId(kitab.id.take(24))}_${UUID.randomUUID().toString().take(8)}"
        val data = hashMapOf(
            "kitabId" to kitab.id,
            "kitabTitle" to kitab.titleLatin,
            "authorName" to kitab.authorName,
            "fanIlmu" to kitab.fanIlmu,
            "mazhab" to kitab.mazhab,
            "edition" to kitab.edition,
            "volume" to volume.trim().ifBlank { "1" }.take(40),
            "page" to page.trim().ifBlank { "1" }.take(40),
            "chapter" to chapter.trim().take(120),
            "arabicText" to cleanArab.take(15000),
            "arabicNormalized" to normalizeArabic(cleanArab).take(15000),
            "translationId" to translationId.trim().take(15000),
            "contextBefore" to contextBefore.trim().take(1500),
            "contextAfter" to contextAfter.trim().take(1500),
            "isVerified" to markVerified,
            "verifiedByName" to if (markVerified) actor.fullName else "",
            "uploadedByUid" to actor.uid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("bahtsul_kitab_chunks").document(chunkId).set(data).await()

        // Update kitab sourceStatus honestly when text chunk is added
        val newStatus = if (markVerified) KitabSourceStatus.VERIFIED_INDEXED.code else KitabSourceStatus.TEXT_IMPORTED.code
        db.collection("bahtsul_kitab").document(kitab.id).update(
            mapOf(
                "sourceStatus" to newStatus,
                "chunkCount" to FieldValue.increment(1),
                "verifiedByName" to if (markVerified) actor.fullName else kitab.verifiedByName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        writeAuditLog(
            actor,
            if (markVerified) "ADD_VERIFIED_CHUNK" else "ADD_TEXT_CHUNK",
            "bahtsul_kitab_chunks",
            chunkId,
            "Menambahkan ibarat ${kitab.titleLatin} Juz $volume Hal. $page"
        )
        chunkId
    }

    suspend fun verifyKitab(actor: CloudUserProfile, kitab: KitabEntry, newStatus: KitabSourceStatus): Result<Unit> =
        runCatching {
            val safeStatus = if (newStatus == KitabSourceStatus.VERIFIED_INDEXED && kitab.chunkCount <= 0) {
                throw IllegalStateException("Kitab belum memiliki potongan teks/ibarat sehingga belum dapat ditandai Terverifikasi & Terindeks AI.")
            } else newStatus
            db.collection("bahtsul_kitab").document(kitab.id).update(
                mapOf(
                    "sourceStatus" to safeStatus.code,
                    "verifiedByName" to if (safeStatus == KitabSourceStatus.VERIFIED_INDEXED) actor.fullName else kitab.verifiedByName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(actor, "UPDATE_KITAB_STATUS", "bahtsul_kitab", kitab.id, "Status diubah ke ${safeStatus.label}")
        }

    suspend fun submitProblem(
        actor: CloudUserProfile,
        title: String,
        description: String,
        fanIlmu: String,
        mazhab: String,
        urgency: String,
        initialRef: String
    ): Result<String> = runCatching {
        require(title.trim().length >= 4) { "Judul permasalahan minimal 4 karakter." }
        require(description.trim().length >= 10) { "Uraian waqi'ah/masalah minimal 10 karakter." }
        val id = "prb_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        db.collection("bahtsul_problems").document(id).set(
            hashMapOf(
                "title" to title.trim().take(200),
                "description" to description.trim().take(4000),
                "fanIlmu" to fanIlmu,
                "mazhab" to mazhab,
                "urgency" to urgency,
                "status" to "BARU",
                "initialReference" to initialRef.trim().take(600),
                "submittedByUid" to actor.uid,
                "submittedByName" to actor.fullName,
                "submittedByRole" to actor.roleCode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(actor, "SUBMIT_PROBLEM", "bahtsul_problems", id, "Mengajukan masalah: ${title.trim()}")
        id
    }

    suspend fun createSession(
        actor: CloudUserProfile,
        title: String,
        problem: BahtsulProblem?,
        mazhab: String,
        scheduleLabel: String
    ): Result<String> = runCatching {
        require(title.trim().length >= 3) { "Nama sesi minimal 3 karakter." }
        val id = "ses_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        val initialSeat = mapOf(
            "uid" to actor.uid,
            "name" to actor.fullName.ifBlank { actor.email },
            "role" to when (actor.roleCode) {
                "PIMPINAN" -> "Pimpinan"
                "SUPER_ADMIN", "ADMIN" -> "Moderator"
                else -> "Perumus"
            },
            "seat" to "S1"
        )
        db.collection("bahtsul_sessions").document(id).set(
            hashMapOf(
                "title" to title.trim().take(180),
                "problemId" to problem?.id.orEmpty(),
                "problemTitle" to problem?.title.orEmpty(),
                "mazhab" to mazhab,
                "scheduleLabel" to scheduleLabel.ifBlank { nowLabel() },
                "status" to "BERLANGSUNG",
                "activeSpeakerUid" to actor.uid,
                "activeSpeakerName" to actor.fullName.ifBlank { actor.email },
                "participantSeats" to listOf(initialSeat),
                "hostName" to actor.fullName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(actor, "CREATE_SESSION", "bahtsul_sessions", id, "Membuka sesi musyawarah: ${title.trim()}")
        id
    }

    suspend fun joinOrSpeakInSession(
        actor: CloudUserProfile,
        session: BahtsulSession,
        seatRole: String,
        requestSpeaker: Boolean
    ): Result<Unit> = runCatching {
        val currentSeats = session.participantSeats.toMutableList()
        val existingIdx = currentSeats.indexOfFirst { it["uid"] == actor.uid }
        val seatCode = if (existingIdx >= 0) currentSeats[existingIdx]["seat"] ?: "P${existingIdx + 1}"
        else "P${currentSeats.size + 1}"
        val updatedSeat = mapOf(
            "uid" to actor.uid,
            "name" to actor.fullName.ifBlank { actor.email },
            "role" to seatRole,
            "seat" to seatCode
        )
        if (existingIdx >= 0) currentSeats[existingIdx] = updatedSeat
        else if (currentSeats.size < 24) currentSeats.add(updatedSeat)

        val updates = mutableMapOf<String, Any>(
            "participantSeats" to currentSeats,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (requestSpeaker) {
            updates["activeSpeakerUid"] = actor.uid
            updates["activeSpeakerName"] = actor.fullName.ifBlank { actor.email }
        }
        db.collection("bahtsul_sessions").document(session.id).update(updates).await()
    }

    suspend fun postMessage(
        actor: CloudUserProfile,
        sessionId: String,
        problemId: String,
        mazhab: String,
        messageType: String,
        content: String,
        linkedChunk: KitabChunk?
    ): Result<Unit> = runCatching {
        require(content.trim().isNotEmpty()) { "Isi pesan/argumentasi wajib diisi." }
        val id = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        db.collection("bahtsul_discussions").document(id).set(
            hashMapOf(
                "sessionId" to sessionId,
                "problemId" to problemId,
                "mazhab" to mazhab,
                "messageType" to messageType,
                "content" to content.trim().take(3000),
                "linkedChunkId" to linkedChunk?.id.orEmpty(),
                "linkedCitation" to linkedChunk?.let { "${it.kitabTitle} Jilid ${it.volume} Hal. ${it.page}" }.orEmpty(),
                "linkedArabicQuote" to linkedChunk?.arabicText?.take(800).orEmpty(),
                "authorUid" to actor.uid,
                "authorName" to actor.fullName.ifBlank { actor.email },
                "authorRole" to actor.roleCode,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun saveDecisionDraft(
        actor: CloudUserProfile,
        problem: BahtsulProblem,
        title: String,
        mazhab: String,
        conclusion: String,
        ibaratRefs: String,
        discussionNotes: String
    ): Result<String> = runCatching {
        val id = "dec_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        val docNo = "BM-RM/${SimpleDateFormat("yyyy/MM", Locale.US).format(Date())}/${(100..999).random()}"
        db.collection("bahtsul_decisions").document(id).set(
            hashMapOf(
                "documentNumber" to docNo,
                "title" to title.trim().take(220),
                "problemId" to problem.id,
                "problemSummary" to problem.description.take(1500),
                "mazhab" to mazhab,
                "status" to DecisionStatus.DRAFT.code,
                "conclusionText" to conclusion.trim().take(6000),
                "ibaratReferences" to ibaratRefs.trim().take(6000),
                "discussionNotes" to discussionNotes.trim().take(4000),
                "pimpinanDirection" to "",
                "ratifiedByUid" to "",
                "ratifiedByName" to "",
                "ratifiedAtLabel" to "",
                "updatedByName" to actor.fullName,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(actor, "CREATE_DECISION_DRAFT", "bahtsul_decisions", id, "Membuat draft keputusan $docNo")
        id
    }

    suspend fun transitionDecisionStatus(
        actor: CloudUserProfile,
        decision: BahtsulDecision,
        target: DecisionStatus,
        pimpinanNote: String,
        canRatify: Boolean
    ): Result<Unit> = runCatching {
        if (target.requiresRatifier && !canRatify) {
            throw SecurityException("Hanya Pimpinan atau Super Admin yang berwenang mengubah status ke ${target.label}.")
        }
        val updates = mutableMapOf<String, Any>(
            "title" to decision.title,
            "problemId" to decision.problemId,
            "mazhab" to decision.mazhab,
            "status" to target.code,
            "updatedByName" to actor.fullName,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (pimpinanNote.isNotBlank()) updates["pimpinanDirection"] = pimpinanNote.trim().take(2000)
        if (target == DecisionStatus.DISAHKAN) {
            updates["ratifiedByUid"] = actor.uid
            updates["ratifiedByName"] = actor.fullName
            updates["ratifiedAtLabel"] = nowLabel()
        }
        db.collection("bahtsul_decisions").document(decision.id).set(updates, SetOptions.merge()).await()
        writeAuditLog(
            actor,
            "DECISION_${target.code}",
            "bahtsul_decisions",
            decision.id,
            "Tahap ${target.step} (${target.label})${if (pimpinanNote.isNotBlank()) " — $pimpinanNote" else ""}"
        )
    }

    suspend fun checkQuotaBeforeAi(uid: String, settings: BahtsulAiSettings): QuotaCheckResult {
        if (settings.paidModeEnabled) {
            // Even if Super Admin explicitly enabled paid mode, still honor configured limits.
        }
        if (settings.dailyGlobalLimit <= 0 || settings.dailyPerUserLimit <= 0) {
            return QuotaCheckResult(false, "Kuota AI harian dinonaktifkan oleh Super Admin.", settings = settings)
        }
        val day = todayKey()
        val globalDoc = runCatching {
            db.collection("bahtsul_ai_daily_counters").document("${day}_global").get().await()
        }.getOrNull()
        val userDoc = runCatching {
            db.collection("bahtsul_ai_daily_counters").document("${day}_${sanitizeFirestoreId(uid)}").get().await()
        }.getOrNull()

        val globalUsed = globalDoc?.getLong("count")?.toInt() ?: 0
        val userUsed = userDoc?.getLong("count")?.toInt() ?: 0

        if (globalUsed >= settings.dailyGlobalLimit) {
            return QuotaCheckResult(
                allowed = false,
                reason = "Kuota gratis harian global ($globalUsed/${settings.dailyGlobalLimit}) telah habis. Layanan berhenti aman tanpa fallback berbayar.",
                globalUsed = globalUsed,
                userUsed = userUsed,
                settings = settings
            )
        }
        if (userUsed >= settings.dailyPerUserLimit) {
            return QuotaCheckResult(
                allowed = false,
                reason = "Kuota harian akun Anda ($userUsed/${settings.dailyPerUserLimit}) telah habis. Silakan coba kembali besok.",
                globalUsed = globalUsed,
                userUsed = userUsed,
                settings = settings
            )
        }
        return QuotaCheckResult(true, globalUsed = globalUsed, userUsed = userUsed, settings = settings)
    }

    suspend fun recordAiUsage(
        actor: CloudUserProfile,
        mode: String,
        modelUsed: String,
        retrievedChunks: Int,
        status: String
    ) {
        val day = todayKey()
        val globalRef = db.collection("bahtsul_ai_daily_counters").document("${day}_global")
        val userRef = db.collection("bahtsul_ai_daily_counters").document("${day}_${sanitizeFirestoreId(actor.uid)}")
        runCatching {
            globalRef.set(mapOf("count" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            userRef.set(mapOf("count" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            val logId = "ai_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
            db.collection("bahtsul_ai_usage_logs").document(logId).set(
                hashMapOf(
                    "uid" to actor.uid,
                    "userName" to actor.fullName.ifBlank { actor.email },
                    "userRole" to actor.roleCode,
                    "mode" to mode,
                    "modelUsed" to modelUsed,
                    "retrievedChunks" to retrievedChunks,
                    "status" to status,
                    "createdAtLabel" to nowLabel(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateAiSettings(actor: CloudUserProfile, settings: BahtsulAiSettings): Result<Unit> = runCatching {
        db.collection("bahtsul_ai_settings").document("global").set(
            hashMapOf(
                "dailyGlobalLimit" to settings.dailyGlobalLimit.coerceIn(0, 100000),
                "dailyPerUserLimit" to settings.dailyPerUserLimit.coerceIn(0, 1000),
                "paidModeEnabled" to settings.paidModeEnabled,
                "primaryModel" to settings.primaryModel.ifBlank { "gemini-4-hydrogen" },
                "fallbackModel" to settings.fallbackModel.ifBlank { "gemini-3.5-flash-lite" },
                "paidApprovalNote" to settings.paidApprovalNote.take(500),
                "updatedByName" to actor.fullName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(
            actor,
            "UPDATE_AI_SETTINGS",
            "bahtsul_ai_settings",
            "global",
            "Kuota global=${settings.dailyGlobalLimit}, per-user=${settings.dailyPerUserLimit}, paidMode=${settings.paidModeEnabled}"
        )
    }

    suspend fun setUserDualUstazFlag(actor: CloudUserProfile, targetUid: String, enabled: Boolean): Result<Unit> = runCatching {
        db.collection("users").document(targetUid).update(
            mapOf(
                "isAlsoUstaz" to enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(actor, "SET_DUAL_USTAZ", "users", targetUid, "isAlsoUstaz=$enabled")
    }

    /**
     * Strictly private per-account Q&A archive: queries only documents where ownerUid == uid.
     */
    fun observePrivateQa(uid: String): Flow<List<PrivateQaEntry>> = flow {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank() || currentUid != uid) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("bahtsul_private_qa")
                .whereEqualTo("ownerUid", currentUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PrivateQaEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        )
    }

    suspend fun savePrivateQa(
        actor: CloudUserProfile,
        question: String,
        answer: FourMadzhabAnswer
    ): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: throw SecurityException("Belum login.")
        val id = "qa_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val payload = hashMapOf(
            "ownerUid" to uid,
            "question" to question.trim().take(4000),
            "fanIlmu" to answer.fanIlmu.take(60),
            "problemSummary" to answer.problemSummary.take(1500),
            "selectedMazhabCodes" to answer.selectedMazhabCodes,
            "syafiiyahHukum" to answer.syafiiyah.hukum.take(1200),
            "syafiiyahPenjelasan" to answer.syafiiyah.penjelasan.take(3500),
            "syafiiyahReferensi" to answer.syafiiyah.referensi.take(12),
            "syafiiyahIbaroh" to answer.syafiiyah.ibarohList.take(5).map { it.toFirestoreMap() },
            "hanafiyahHukum" to answer.hanafiyah.hukum.take(1200),
            "hanafiyahPenjelasan" to answer.hanafiyah.penjelasan.take(3500),
            "hanafiyahReferensi" to answer.hanafiyah.referensi.take(12),
            "hanafiyahIbaroh" to answer.hanafiyah.ibarohList.take(5).map { it.toFirestoreMap() },
            "malikiyahHukum" to answer.malikiyah.hukum.take(1200),
            "malikiyahPenjelasan" to answer.malikiyah.penjelasan.take(3500),
            "malikiyahReferensi" to answer.malikiyah.referensi.take(12),
            "malikiyahIbaroh" to answer.malikiyah.ibarohList.take(5).map { it.toFirestoreMap() },
            "hanabilahHukum" to answer.hanabilah.hukum.take(1200),
            "hanabilahPenjelasan" to answer.hanabilah.penjelasan.take(3500),
            "hanabilahReferensi" to answer.hanabilah.referensi.take(12),
            "hanabilahIbaroh" to answer.hanabilah.ibarohList.take(5).map { it.toFirestoreMap() },
            "perbandingan" to answer.perbandingan.take(3500),
            "poinMusyawarah" to answer.poinMusyawarah.take(2500),
            "sourceStatusNote" to answer.sourceStatusNote.take(800),
            "isGroundedInVerifiedChunks" to answer.isGroundedInVerifiedChunks,
            "modelUsed" to answer.modelUsed.take(80),
            "createdAtLabel" to nowLabel(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("bahtsul_private_qa").document(id).set(payload).await()
        id
    }

    suspend fun deletePrivateQa(qaId: String): Result<Unit> = runCatching {
        if (qaId.isBlank()) return@runCatching
        db.collection("bahtsul_private_qa").document(qaId).delete().await()
    }
}
