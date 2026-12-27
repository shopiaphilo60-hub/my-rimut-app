package com.example.bahtsul.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bahtsul.data.*
import com.example.ui.theme.*

@Composable
fun BahtsulLibraryScreen(
    kitabList: List<KitabEntry>,
    ingestionJobs: List<IngestionJob>,
    canManageLibrary: Boolean,
    canProposeReference: Boolean,
    isSeedingCatalog: Boolean = false,
    canPushToKajian: Boolean = false,
    defaultUstazName: String = "",
    onSyncLegalCatalog: () -> Unit = {},
    onPushToKajian: (
        kitab: KitabEntry,
        tingkatan: String,
        jenisPembelajaran: String,
        kelompok: String,
        ustaz: String,
        jadwal: String
    ) -> Unit = { _, _, _, _, _, _ -> },
    onAddKitab: (KitabEntry) -> Unit,
    onImportBatchCsv: (String) -> Unit,
    onAddChunk: (
        kitab: KitabEntry,
        volume: String,
        page: String,
        chapter: String,
        arabicText: String,
        translationId: String,
        ctxBefore: String,
        ctxAfter: String,
        markVerified: Boolean
    ) -> Unit,
    onUpdateStatus: (KitabEntry, KitabSourceStatus) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var fanFilter by remember { mutableStateOf("ALL") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var showAddKitabDialog by remember { mutableStateOf(false) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var chunkTargetKitab by remember { mutableStateOf<KitabEntry?>(null) }
    var pushTargetKitab by remember { mutableStateOf<KitabEntry?>(null) }

    val filtered = remember(kitabList, search, fanFilter, statusFilter) {
        val q = search.trim().lowercase()
        kitabList.filter { k ->
            BahtsulFanIlmu.matchesFan(k.fanIlmu, fanFilter) &&
                (statusFilter == "ALL" || k.sourceStatus == statusFilter) &&
                (q.isBlank() ||
                    k.titleLatin.lowercase().contains(q) ||
                    k.titleArabic.contains(q) ||
                    k.authorName.lowercase().contains(q))
        }
    }
    val pdfCount = remember(kitabList) { kitabList.count { it.sourceStatus == KitabSourceStatus.SOURCE_LINKED.code || it.sourceUrl.startsWith("https://") } }
    val metaCount = remember(kitabList) { kitabList.count { it.sourceStatus == KitabSourceStatus.METADATA_ONLY.code } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pustaka Kitab Kuning (12 Fan Ilmu)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${kitabList.size} kitab terdaftar ($pdfCount PDF legal • $metaCount metadata resmi). Status dibedakan jujur tanpa tautan palsu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Cari judul Latin/Arab atau pengarang...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("Semua (${kitabList.size})") })
                        FilterChip(
                            selected = statusFilter == KitabSourceStatus.SOURCE_LINKED.code,
                            onClick = { statusFilter = KitabSourceStatus.SOURCE_LINKED.code },
                            label = { Text("PDF Legal ($pdfCount)") }
                        )
                        FilterChip(
                            selected = statusFilter == KitabSourceStatus.METADATA_ONLY.code,
                            onClick = { statusFilter = KitabSourceStatus.METADATA_ONLY.code },
                            label = { Text("Metadata Resmi ($metaCount)") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = fanFilter == "ALL", onClick = { fanFilter = "ALL" }, label = { Text("12 Fan") })
                        BahtsulFanIlmu.twelveFan.forEach { f ->
                            FilterChip(selected = fanFilter == f, onClick = { fanFilter = f }, label = { Text(f) })
                        }
                    }
                    if (canProposeReference || canManageLibrary) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showAddKitabDialog = true },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("bahtsul_add_kitab_btn")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah Kitab")
                            }
                            if (canManageLibrary) {
                                OutlinedButton(
                                    onClick = { showCsvDialog = true },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("bahtsul_batch_csv_btn")
                                ) {
                                    Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Impor CSV")
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = onSyncLegalCatalog,
                            enabled = !isSeedingCatalog,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bahtsul_sync_legal_pdf_btn")
                        ) {
                            if (isSeedingCatalog) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Menyinkronkan katalog 12 fan...")
                            } else {
                                Icon(Icons.Outlined.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sinkronkan Katalog 12 Fan (${BahtsulLegalCatalogSeeder.allCatalogEntries.size} Kitab)")
                            }
                        }
                    }
                }
            }
        }

        if (ingestionJobs.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Riwayat Impor Batch Terakhir", style = MaterialTheme.typography.labelLarge, color = Emerald900, fontWeight = FontWeight.Bold)
                        ingestionJobs.take(2).forEach { job ->
                            Text("• ${job.summary} (${job.createdByName})", style = MaterialTheme.typography.labelSmall, color = Emerald800)
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = SoftCream, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Belum ada kitab pada filter ini. Tekan \"Sinkronkan Katalog PDF Legal\" untuk memuat tautan resmi archive.org atau tambahkan kitab secara manual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { k ->
                val status = KitabSourceStatus.fromCode(k.sourceStatus)
                val (bg, fg) = sourceStatusColors(status)
                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            BahtsulBadge(k.fanIlmu, SoftCream, InkDark)
                            BahtsulBadge(status.label, bg, fg)
                        }
                        Text(k.titleLatin, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (k.titleArabic.isNotBlank()) {
                            Text(k.titleArabic, fontFamily = ArabicFontFamily, style = MaterialTheme.typography.titleMedium, color = Emerald900)
                        }
                        Text(
                            "Pengarang: ${k.authorName.ifBlank { "-" }} • Mazhab: ${MazhabOption.fromCode(k.mazhab).label}\n" +
                                "Edisi: ${k.edition.ifBlank { "-" }} • Penerbit: ${k.publisher.ifBlank { "-" }} • ${k.totalVolumes} jilid • ${k.chunkCount} ibarat terindeks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (k.sourceUrl.startsWith("https://")) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(k.sourceUrl)))
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Buka Sumber")
                                }
                            }
                            if (canPushToKajian) {
                                FilledTonalButton(
                                    onClick = { pushTargetKitab = k },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("bahtsul_push_kajian_${k.id}")
                                ) {
                                    Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Pakai untuk Kajian Santri")
                                }
                            }
                            if (canProposeReference) {
                                FilledTonalButton(
                                    onClick = { chunkTargetKitab = k },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah Ibarat")
                                }
                            }
                            if (canManageLibrary && k.chunkCount > 0 && status != KitabSourceStatus.VERIFIED_INDEXED) {
                                Button(
                                    onClick = { onUpdateStatus(k, KitabSourceStatus.VERIFIED_INDEXED) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Verifikasi AI")
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showAddKitabDialog) {
        AddKitabDialog(
            onDismiss = { showAddKitabDialog = false },
            onSave = { entry ->
                onAddKitab(entry)
                showAddKitabDialog = false
            }
        )
    }

    if (showCsvDialog) {
        BatchCsvImportDialog(
            onDismiss = { showCsvDialog = false },
            onImport = { csv ->
                onImportBatchCsv(csv)
                showCsvDialog = false
            }
        )
    }

    chunkTargetKitab?.let { target ->
        AddIbaratChunkDialog(
            kitab = target,
            canMarkVerified = canManageLibrary,
            onDismiss = { chunkTargetKitab = null },
            onSave = { vol, page, ch, arab, trans, before, after, verified ->
                onAddChunk(target, vol, page, ch, arab, trans, before, after, verified)
                chunkTargetKitab = null
            }
        )
    }

    pushTargetKitab?.let { target ->
        PushToKajianDialog(
            kitab = target,
            defaultUstaz = defaultUstazName,
            onDismiss = { pushTargetKitab = null },
            onConfirm = { tingkatan, jenis, kelompok, ustaz, jadwal ->
                onPushToKajian(target, tingkatan, jenis, kelompok, ustaz, jadwal)
                pushTargetKitab = null
            }
        )
    }
}

@Composable
private fun PushToKajianDialog(
    kitab: KitabEntry,
    defaultUstaz: String,
    onDismiss: () -> Unit,
    onConfirm: (tingkatan: String, jenis: String, kelompok: String, ustaz: String, jadwal: String) -> Unit
) {
    var tingkatan by remember { mutableStateOf("Wustha") }
    var jenis by remember { mutableStateOf("Dikaji") }
    var kelompok by remember { mutableStateOf("Halaqoh Riyadlul Muttaqien") }
    var ustaz by remember { mutableStateOf(defaultUstaz.ifBlank { "Ustaz Pengampu" }) }
    var jadwal by remember { mutableStateOf("Senin & Kamis, 06:00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pakai untuk Kajian Santri") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${kitab.titleLatin}${if (kitab.sourceUrl.startsWith("https://")) " (dengan tautan PDF)" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Tingkatan:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Ula", "Wustha", "Ulya").forEach { t ->
                        FilterChip(selected = tingkatan == t, onClick = { tingkatan = t }, label = { Text(t) })
                    }
                }
                Text("Jenis Pembelajaran:", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Dikaji", "Dihafal", "Dikaji & Dihafal").forEach { j ->
                        FilterChip(selected = jenis == j, onClick = { jenis = j }, label = { Text(j) })
                    }
                }
                OutlinedTextField(kelompok, { kelompok = it }, label = { Text("Kelompok Kajian / Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ustaz, { ustaz = it }, label = { Text("Ustaz Pengampu") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(jadwal, { jadwal = it }, label = { Text("Jadwal Kajian") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(tingkatan, jenis, kelompok.trim(), ustaz.trim(), jadwal.trim()) },
                modifier = Modifier.testTag("confirm_push_kajian_btn")
            ) { Text("Tambahkan ke Kajian") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddKitabDialog(
    onDismiss: () -> Unit,
    onSave: (KitabEntry) -> Unit
) {
    var titleLatin by remember { mutableStateOf("") }
    var titleArabic by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var fan by remember { mutableStateOf("Fiqh") }
    var mazhab by remember { mutableStateOf(MazhabOption.SYAFIYYAH) }
    var publisher by remember { mutableStateOf("") }
    var edition by remember { mutableStateOf("") }
    var volumes by remember { mutableStateOf("1") }
    var sourceUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Katalog Kitab") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(titleLatin, { titleLatin = it }, label = { Text("Judul Latin *") }, singleLine = true)
                OutlinedTextField(titleArabic, { titleArabic = it }, label = { Text("Judul Arab") }, singleLine = true)
                OutlinedTextField(author, { author = it }, label = { Text("Pengarang / Muallif") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MazhabOption.entries.forEach { m ->
                        FilterChip(selected = mazhab == m, onClick = { mazhab = m }, label = { Text(m.label) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BahtsulFanIlmu.all.forEach { f ->
                        FilterChip(selected = fan == f, onClick = { fan = f }, label = { Text(f) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(publisher, { publisher = it }, label = { Text("Penerbit") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(edition, { edition = it }, label = { Text("Edisi/Cet.") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(volumes, { volumes = it.filter { c -> c.isDigit() } }, label = { Text("Jumlah Jilid") }, singleLine = true)
                OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("Tautan PDF Legal HTTPS (opsional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    KitabEntry(
                        titleLatin = titleLatin,
                        titleArabic = titleArabic,
                        authorName = author,
                        fanIlmu = fan,
                        mazhab = mazhab.code,
                        publisher = publisher,
                        edition = edition,
                        totalVolumes = volumes.toIntOrNull()?.coerceIn(1, 200) ?: 1,
                        sourceUrl = sourceUrl
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun BatchCsvImportDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var csv by remember {
        mutableStateOf("titleLatin,titleArabic,authorName,fanIlmu,mazhab,publisher,edition,totalVolumes,sourceUrl\n")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Impor Batch Katalog (CSV)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Tempel baris CSV (deteksi duplikasi otomatis berjalan berdasarkan judul, pengarang, & edisi).",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = csv,
                    onValueChange = { csv = it },
                    minLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { Button(onClick = { onImport(csv) }) { Text("Jalankan Impor") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddIbaratChunkDialog(
    kitab: KitabEntry,
    canMarkVerified: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, Boolean) -> Unit
) {
    var volume by remember { mutableStateOf("1") }
    var page by remember { mutableStateOf("") }
    var chapter by remember { mutableStateOf("") }
    var arabicText by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var ctxBefore by remember { mutableStateOf("") }
    var ctxAfter by remember { mutableStateOf("") }
    var markVerified by remember { mutableStateOf(canMarkVerified) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Ibarat: ${kitab.titleLatin}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(volume, { volume = it }, label = { Text("Jilid *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(page, { page = it }, label = { Text("Halaman *") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(chapter, { chapter = it }, label = { Text("Bab / Fasal") }, singleLine = true)
                OutlinedTextField(arabicText, { arabicText = it }, label = { Text("Teks Arab Asli *") }, minLines = 3)
                OutlinedTextField(translation, { translation = it }, label = { Text("Terjemahan Indonesia") }, minLines = 2)
                OutlinedTextField(ctxBefore, { ctxBefore = it }, label = { Text("Konteks Sebelumnya (opsional)") }, singleLine = true)
                OutlinedTextField(ctxAfter, { ctxAfter = it }, label = { Text("Konteks Sesudahnya (opsional)") }, singleLine = true)
                if (canMarkVerified) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = markVerified, onCheckedChange = { markVerified = it })
                        Text("Tandai Terverifikasi & Siap RAG AI", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(volume, page, chapter, arabicText, translation, ctxBefore, ctxAfter, markVerified && canMarkVerified)
            }) { Text("Simpan Ibarat") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
