package com.example.bahtsul.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.bahtsul.util.BahtsulExportHelper
import com.example.ui.theme.*

@Composable
fun BahtsulProblemsScreen(
    problems: List<BahtsulProblem>,
    onSubmitProblem: (title: String, desc: String, fan: String, mazhab: String, urgency: String, ref: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var fan by remember { mutableStateOf("Fiqh") }
    var mazhab by remember { mutableStateOf(MazhabOption.SYAFIYYAH) }
    var urgency by remember { mutableStateOf("Sedang") }
    var initialRef by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ajukan Permasalahan (Waqi'ah)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(title, { title = it }, label = { Text("Judul Masalah *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Uraian Waqi'ah / Pertanyaan *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (MazhabOption.fourMazhab + MazhabOption.LINTAS_MAZHAB).forEach { m ->
                            FilterChip(selected = mazhab == m, onClick = { mazhab = m }, label = { Text(m.label) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Rendah", "Sedang", "Tinggi", "Mendesak").forEach { u ->
                            FilterChip(selected = urgency == u, onClick = { urgency = u }, label = { Text(u) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BahtsulFanIlmu.all.take(8).forEach { f ->
                            FilterChip(selected = fan == f, onClick = { fan = f }, label = { Text(f) })
                        }
                    }
                    OutlinedTextField(initialRef, { initialRef = it }, label = { Text("Referensi Awal (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSubmitProblem(title, desc, fan, mazhab.code, urgency, initialRef)
                            title = ""
                            desc = ""
                            initialRef = ""
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bahtsul_submit_problem_btn")
                    ) {
                        Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kirim Pengajuan Masalah")
                    }
                }
            }
        }

        item { Text("Daftar Masalah Terkirim (${problems.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
        items(problems, key = { it.id }) { p ->
            OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BahtsulBadge("${p.fanIlmu} • ${MazhabOption.fromCode(p.mazhab).label}", Emerald50, Emerald800)
                        BahtsulBadge(p.urgency, Gold50, Gold700)
                    }
                    Text(p.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(p.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Pengaju: ${p.submittedByName} • Status: ${p.status}", style = MaterialTheme.typography.labelSmall, color = Emerald700)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun BahtsulForumScreen(
    discussions: List<BahtsulMessage>,
    chunks: List<KitabChunk>,
    selectedMazhab: MazhabOption,
    onPostMessage: (mazhab: String, type: String, content: String, linkedChunk: KitabChunk?) -> Unit
) {
    var mazhabFilter by remember(selectedMazhab) { mutableStateOf("ALL") }
    var msgType by remember { mutableStateOf("PENDAPAT") }
    var msgText by remember { mutableStateOf("") }
    var chosenChunk by remember { mutableStateOf<KitabChunk?>(null) }
    var showChunkPicker by remember { mutableStateOf(false) }

    val filtered = remember(discussions, mazhabFilter) {
        discussions.filter { mazhabFilter == "ALL" || it.mazhab == mazhabFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Forum Musyawarah Bahtsul Masail", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("MASALAH", "PENDAPAT", "IBARAT", "SANGGAHAN", "KLARIFIKASI").forEach { t ->
                            FilterChip(selected = msgType == t, onClick = { msgType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        label = { Text("Tulis argumentasi, dalil, atau sanggahan ilmiah...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showChunkPicker = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(chosenChunk?.kitabTitle?.take(14) ?: "Lampirkan Ibarat", maxLines = 1)
                        }
                        Button(
                            onClick = {
                                if (msgText.isNotBlank()) {
                                    onPostMessage(selectedMazhab.code, msgType, msgText, chosenChunk)
                                    msgText = ""
                                    chosenChunk = null
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Kirim")
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = mazhabFilter == "ALL", onClick = { mazhabFilter = "ALL" }, label = { Text("Semua") })
                MazhabOption.fourMazhab.forEach { m ->
                    FilterChip(selected = mazhabFilter == m.code, onClick = { mazhabFilter = m.code }, label = { Text(m.label) })
                }
            }
        }

        items(filtered, key = { it.id }) { m ->
            OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${m.authorName} (${m.authorRole})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        BahtsulBadge(m.messageType, Emerald50, Emerald800)
                    }
                    Text(m.content, style = MaterialTheme.typography.bodySmall)
                    if (m.linkedArabicQuote.isNotBlank()) {
                        ArabicIbaratBox(arabicText = m.linkedArabicQuote, citation = m.linkedCitation, fontSp = 17f)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showChunkPicker) {
        AlertDialog(
            onDismissRequest = { showChunkPicker = false },
            title = { Text("Pilih Ibarat Rujukan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (chunks.isEmpty()) {
                        Text("Belum ada ibarat tersimpan di perpustakaan.")
                    } else {
                        chunks.take(15).forEach { c ->
                            TextButton(onClick = {
                                chosenChunk = c
                                showChunkPicker = false
                            }) {
                                Text("${c.kitabTitle} Jilid ${c.volume} Hal. ${c.page}", maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showChunkPicker = false }) { Text("Tutup") } }
        )
    }
}

@Composable
fun BahtsulDecisionsScreen(
    problems: List<BahtsulProblem>,
    decisions: List<BahtsulDecision>,
    canCreateDraft: Boolean,
    canRatify: Boolean,
    onCreateDraft: (BahtsulProblem, title: String, mazhab: String, conclusion: String, refs: String, notes: String) -> Unit,
    onTransition: (BahtsulDecision, DecisionStatus, note: String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var transitionTarget by remember { mutableStateOf<Pair<BahtsulDecision, DecisionStatus>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Perumusan & Pengesahan (13 Tahap)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (canRatify) "Anda memiliki wewenang Pimpinan/Super Admin untuk menyetujui, menolak, mengesahkan, dan mengarsipkan keputusan resmi."
                        else "Anda dapat menyusun dan meninjau rumusan sesuai peran. Pengesahan resmi hanya dapat dilakukan oleh Pimpinan atau Super Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (canCreateDraft && problems.isNotEmpty()) {
                        Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Icon(Icons.Outlined.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buat Draft Keputusan Baru")
                        }
                    }
                }
            }
        }

        items(decisions, key = { it.id }) { d ->
            val st = DecisionStatus.fromCode(d.status)
            val (bg, fg) = decisionStatusColors(st)
            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(d.documentNumber.ifBlank { "Draft" }, style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                        BahtsulBadge("Tahap ${st.step}/13 • ${st.label}", bg, fg)
                    }
                    Text(d.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(d.conclusionText, style = MaterialTheme.typography.bodySmall)
                    if (d.ibaratReferences.isNotBlank()) {
                        Text("Rujukan: ${d.ibaratReferences}", style = MaterialTheme.typography.labelSmall, color = Emerald800)
                    }
                    if (d.ratifiedByName.isNotBlank()) {
                        Text("Disahkan oleh: ${d.ratifiedByName} (${d.ratifiedAtLabel})", style = MaterialTheme.typography.labelSmall, color = StatusSuccess, fontWeight = FontWeight.SemiBold)
                    }
                    if (d.pimpinanDirection.isNotBlank()) {
                        Text("Arahan Pimpinan: ${d.pimpinanDirection}", style = MaterialTheme.typography.labelSmall, color = Gold700)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val availableNext = DecisionStatus.entries.filter { target ->
                            target != st && (canRatify || !target.requiresRatifier) &&
                                !(st == DecisionStatus.DISAHKAN || st == DecisionStatus.DIARSIPKAN) ||
                                (canRatify && st == DecisionStatus.DISAHKAN && target == DecisionStatus.DIARSIPKAN)
                        }.take(5)
                        availableNext.forEach { nxt ->
                            if (nxt.requiresRatifier) {
                                Button(
                                    onClick = { transitionTarget = d to nxt },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text(nxt.label) }
                            } else if (canCreateDraft) {
                                OutlinedButton(
                                    onClick = { transitionTarget = d to nxt },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("Ke ${nxt.label}") }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showCreate) {
        var selectedProblem by remember { mutableStateOf(problems.first()) }
        var title by remember { mutableStateOf("Keputusan: ${selectedProblem.title}") }
        var conclusion by remember { mutableStateOf("") }
        var refs by remember { mutableStateOf(selectedProblem.initialReference) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Buat Draft Keputusan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Judul Keputusan *") }, singleLine = true)
                    OutlinedTextField(conclusion, { conclusion = it }, label = { Text("Isi Rumusan / Kesimpulan *") }, minLines = 3)
                    OutlinedTextField(refs, { refs = it }, label = { Text("Daftar Ibarat / Rujukan") }, minLines = 2)
                    OutlinedTextField(notes, { notes = it }, label = { Text("Catatan Musyawarah") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && conclusion.isNotBlank()) {
                        onCreateDraft(selectedProblem, title, selectedProblem.mazhab, conclusion, refs, notes)
                        showCreate = false
                    }
                }) { Text("Simpan Draft") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Batal") } }
        )
    }

    transitionTarget?.let { (dec, target) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { transitionTarget = null },
            title = { Text("Ubah Status ke ${target.label}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (target == DecisionStatus.DISAHKAN) {
                        Text("Tindakan ini akan mencatat Anda sebagai pengesah resmi dalam jejak audit permanen.", style = MaterialTheme.typography.bodySmall, color = StatusWarning)
                    }
                    OutlinedTextField(note, { note = it }, label = { Text("Catatan / Arahan (opsional)") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onTransition(dec, target, note)
                    transitionTarget = null
                }) { Text("Konfirmasi") }
            },
            dismissButton = { TextButton(onClick = { transitionTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
fun BahtsulArchiveScreen(
    decisions: List<BahtsulDecision>,
    auditLogs: List<BahtsulAuditLog>,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var pdfTarget by remember { mutableStateOf<BahtsulDecision?>(null) }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val d = pdfTarget
        if (uri != null && d != null) {
            val ok = BahtsulExportHelper.writeDecisionPdf(context, uri, d)
            onNotify(if (ok) "PDF keputusan resmi berhasil disimpan." else "Gagal menyimpan PDF.")
        }
        pdfTarget = null
    }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val ok = BahtsulExportHelper.writeDecisionsCsv(context, uri, decisions)
            onNotify(if (ok) "CSV arsip (kompatibel Excel) berhasil disimpan." else "Gagal menyimpan CSV.")
        }
    }

    val filtered = remember(decisions, search, statusFilter) {
        val q = search.trim().lowercase()
        decisions.filter { d ->
            (statusFilter == "ALL" || d.status == statusFilter) &&
                (q.isBlank() || d.title.lowercase().contains(q) || d.documentNumber.lowercase().contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Arsip & Laporan Keputusan Resmi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(search, { search = it }, label = { Text("Cari nomor dokumen / judul...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("Semua") })
                        FilterChip(selected = statusFilter == DecisionStatus.DISAHKAN.code, onClick = { statusFilter = DecisionStatus.DISAHKAN.code }, label = { Text("Disahkan") })
                        FilterChip(selected = statusFilter == DecisionStatus.DIARSIPKAN.code, onClick = { statusFilter = DecisionStatus.DIARSIPKAN.code }, label = { Text("Diarsipkan") })
                    }
                    OutlinedButton(
                        onClick = { csvLauncher.launch("Arsip_Bahtsul_Masail.csv") },
                        enabled = decisions.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor Semua ke CSV / Excel")
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { d ->
            val st = DecisionStatus.fromCode(d.status)
            val (bg, fg) = decisionStatusColors(st)
            OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(d.documentNumber.ifBlank { "-" }, style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                        BahtsulBadge(st.label, bg, fg)
                    }
                    Text(d.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (d.ratifiedByName.isNotBlank()) {
                        Text("Pengesah: ${d.ratifiedByName} • ${d.ratifiedAtLabel}", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                    }
                    TextButton(
                        onClick = {
                            pdfTarget = d
                            pdfLauncher.launch("Keputusan_${d.documentNumber.replace("/", "_")}.pdf")
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ekspor PDF Resmi")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Jejak Audit Permanen (${auditLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        items(auditLogs.take(15), key = { it.id }) { log ->
            Surface(shape = RoundedCornerShape(10.dp), color = SoftCream, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("${log.action} • ${log.actorName} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkDark)
                    Text(log.detail, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
