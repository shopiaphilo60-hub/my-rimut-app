package com.example.bahtsul.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bahtsul.data.*
import com.example.ui.theme.*

@Composable
fun BahtsulAiQueryScreen(
    modeLabel: String,
    singleKitabMode: Boolean,
    kitabList: List<KitabEntry>,
    chunks: List<KitabChunk>,
    aiState: AiQueryUiState,
    defaultMazhab: MazhabOption,
    onAsk: (question: String, mazhabFocus: String, kitab: KitabEntry?, volume: String) -> Unit,
    onReset: () -> Unit,
    onNotify: (String) -> Unit,
    onSendToForum: (Structured11PartAnswer) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var question by remember { mutableStateOf("") }
    var selectedMazhab by remember(defaultMazhab) { mutableStateOf(defaultMazhab) }
    var selectedKitab by remember { mutableStateOf<KitabEntry?>(kitabList.firstOrNull { it.chunkCount > 0 } ?: kitabList.firstOrNull()) }
    var volumeFilter by remember { mutableStateOf("") }
    var kitabDropdownOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (singleKitabMode) "Tanya Satu Kitab Spesifik (RAG)" else "Tanya AI Bahtsul Masail (11 Bagian)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "AI hanya boleh merujuk potongan teks yang tersedia di perpustakaan (${chunks.size} ibarat). Bila tidak ditemukan, sistem menyatakan jujur tanpa mengarang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (singleKitabMode) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { kitabDropdownOpen = true },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    selectedKitab?.let { "${it.titleLatin} (${it.chunkCount} ibarat)" } ?: "Pilih Kitab",
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(expanded = kitabDropdownOpen, onDismissRequest = { kitabDropdownOpen = false }) {
                                if (kitabList.isEmpty()) {
                                    DropdownMenuItem(text = { Text("Belum ada kitab terdaftar") }, onClick = { kitabDropdownOpen = false })
                                } else {
                                    kitabList.forEach { k ->
                                        DropdownMenuItem(
                                            text = { Text("${k.titleLatin} • ${k.chunkCount} ibarat") },
                                            onClick = {
                                                selectedKitab = k
                                                kitabDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = volumeFilter,
                            onValueChange = { volumeFilter = it },
                            label = { Text("Filter Jilid (opsional, mis. 1 atau 2)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (MazhabOption.fourMazhab + MazhabOption.LINTAS_MAZHAB).forEach { m ->
                                FilterChip(
                                    selected = selectedMazhab == m,
                                    onClick = { selectedMazhab = m },
                                    label = { Text(m.label) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Tulis pertanyaan / waqi'ah ilmiah...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("bahtsul_ai_question_input")
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (singleKitabMode && selectedKitab == null) {
                                    onNotify("Pilih kitab terlebih dahulu.")
                                } else {
                                    onAsk(question, selectedMazhab.code, if (singleKitabMode) selectedKitab else null, volumeFilter)
                                }
                            },
                            enabled = aiState !is AiQueryUiState.CheckingQuota &&
                                aiState !is AiQueryUiState.RetrievingSources &&
                                aiState !is AiQueryUiState.Generating,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("bahtsul_ai_submit_btn")
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (singleKitabMode) "Analisis Kitab" else "Kaji dengan AI")
                        }
                        if (aiState !is AiQueryUiState.Idle) {
                            OutlinedButton(onClick = onReset, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        item {
            when (aiState) {
                is AiQueryUiState.Idle -> Unit
                is AiQueryUiState.CheckingQuota -> LoadingStatusCard("Memeriksa kuota gratis harian...")
                is AiQueryUiState.RetrievingSources -> LoadingStatusCard("Mencari ibarat yang cocok di perpustakaan...")
                is AiQueryUiState.Generating -> LoadingStatusCard("Menyusun jawaban terstruktur 11 bagian (Firebase AI Logic)...")
                is AiQueryUiState.QuotaExhausted -> NoticeCard("Kuota AI Habis (Berhenti Aman)", aiState.message, StatusWarningBg, StatusWarning)
                is AiQueryUiState.NoSourceFound -> NoticeCard("Sumber Belum Tersedia", aiState.message, StatusInfoBg, StatusInfo)
                is AiQueryUiState.Error -> NoticeCard("Gagal Memproses AI", aiState.message, StatusDangerBg, StatusDanger)
                is AiQueryUiState.Success -> {
                    val ans = aiState.answer
                    Structured11PartCard(
                        answer = ans,
                        onCopyAll = {
                            val summary = buildString {
                                appendLine("=== ${ans.officialStatusNotice} ===")
                                appendLine("1. Ringkasan: ${ans.problemSummary}")
                                appendLine("2. Klasifikasi: ${ans.classificationAndMazhab}")
                                ans.primaryArabicQuotes.forEachIndexed { i, q ->
                                    appendLine("3. Ibarat #${i + 1}: $q")
                                    appendLine("   Terjemahan: ${ans.translations.getOrNull(i).orEmpty()}")
                                    appendLine("   Rujukan: ${ans.exactCitations.getOrNull(i).orEmpty()}")
                                }
                                appendLine("6. Penjelasan AI: ${ans.aiExplanation}")
                                appendLine("7. Perbandingan Mazhab: ${ans.mazhabComparison}")
                                appendLine("8. Analisis Sementara: ${ans.temporaryAnalysis}")
                                appendLine("9. Poin Musyawarah: ${ans.pointsForDeliberation}")
                                appendLine("10. Keterbatasan: ${ans.sourceLimitations}")
                            }
                            clipboard.setText(AnnotatedString(summary))
                            onNotify("Hasil kajian 11 bagian disalin ke clipboard.")
                        },
                        onSaveToDiscussion = { onSendToForum(ans) }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun LoadingStatusCard(text: String) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun NoticeCard(title: String, body: String, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color) {
    Surface(shape = RoundedCornerShape(16.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}

@Composable
fun PencarianIbaratScreen(
    chunks: List<KitabChunk>,
    searchFn: (query: String, mazhab: String, fan: String) -> List<KitabChunk>,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var query by remember { mutableStateOf("") }
    var mazhabFilter by remember { mutableStateOf("ALL") }
    var fanFilter by remember { mutableStateOf("ALL") }
    var fontSp by remember { mutableFloatStateOf(20f) }

    val results = remember(query, mazhabFilter, fanFilter, chunks) {
        searchFn(query, mazhabFilter, fanFilter)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pencarian Ibarat Kitab (Arab & Indonesia)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Ketik Arab (berharakat/gundul) atau kata kunci Indonesia") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("bahtsul_ibarat_search_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = mazhabFilter == "ALL", onClick = { mazhabFilter = "ALL" }, label = { Text("Semua Mazhab") })
                        MazhabOption.fourMazhab.forEach { m ->
                            FilterChip(selected = mazhabFilter == m.code, onClick = { mazhabFilter = m.code }, label = { Text(m.label) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = fanFilter == "ALL", onClick = { fanFilter = "ALL" }, label = { Text("Semua Fan") })
                        BahtsulFanIlmu.all.take(8).forEach { f ->
                            FilterChip(selected = fanFilter == f, onClick = { fanFilter = f }, label = { Text(f) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${results.size} ibarat ditemukan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { fontSp = (fontSp - 2f).coerceAtLeast(15f) }) {
                                Icon(Icons.Outlined.TextDecrease, contentDescription = "Perkecil teks Arab")
                            }
                            Text("${fontSp.toInt()}sp", style = MaterialTheme.typography.labelSmall)
                            IconButton(onClick = { fontSp = (fontSp + 2f).coerceAtMost(32f) }) {
                                Icon(Icons.Outlined.TextIncrease, contentDescription = "Perbesar teks Arab")
                            }
                        }
                    }
                }
            }
        }

        if (results.isEmpty()) {
            item {
                NoticeCard(
                    "Belum Ada Ibarat yang Cocok",
                    "Tambahkan potongan teks/ibarat kitab pada menu Perpustakaan Kitab Kuning, atau ubah kata kunci pencarian.",
                    SoftCream,
                    InkMuted
                )
            }
        } else {
            items(results, key = { it.id }) { c ->
                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            BahtsulBadge(MazhabOption.fromCode(c.mazhab).label, Emerald50, Emerald800)
                            BahtsulBadge(
                                if (c.isVerified) "Terverifikasi" else "Teks Diimpor",
                                if (c.isVerified) StatusSuccessBg else StatusWarningBg,
                                if (c.isVerified) StatusSuccess else StatusWarning
                            )
                        }
                        if (c.contextBefore.isNotBlank()) {
                            Text("Konteks sebelumnya: ${c.contextBefore}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ArabicIbaratBox(
                            arabicText = c.arabicText,
                            translation = c.translationId,
                            citation = "${c.kitabTitle} • ${c.authorName} • Jilid ${c.volume} Hal. ${c.page}${if (c.edition.isNotBlank()) " (${c.edition})" else ""}",
                            fontSp = fontSp
                        )
                        if (c.contextAfter.isNotBlank()) {
                            Text("Konteks sesudahnya: ${c.contextAfter}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("${c.arabicText}\n${c.translationId}\n[${c.kitabTitle}, Jilid ${c.volume}, Hal. ${c.page}]"))
                                    onNotify("Ibarat & rujukan berhasil disalin.")
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Salin Ibarat")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun EmpatMazhabScreen(
    selectedMazhab: MazhabOption,
    kitabList: List<KitabEntry>,
    chunks: List<KitabChunk>,
    decisions: List<BahtsulDecision>,
    onSelectMazhab: (MazhabOption) -> Unit,
    onAskAiForMazhab: (MazhabOption) -> Unit,
    onOpenForumForMazhab: (MazhabOption) -> Unit
) {
    var compareMode by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Ruang Kajian Empat Mazhab", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MazhabOption.fourMazhab.forEach { m ->
                    FilterChip(
                        selected = !compareMode && selectedMazhab == m,
                        onClick = {
                            compareMode = false
                            onSelectMazhab(m)
                        },
                        label = { Text("${m.label} (${m.arabicLabel})") }
                    )
                }
                FilterChip(
                    selected = compareMode,
                    onClick = { compareMode = !compareMode },
                    label = { Text("Bandingkan 4 Mazhab") }
                )
            }
        }

        if (compareMode) {
            items(MazhabOption.fourMazhab, key = { it.code }) { m ->
                val books = kitabList.filter { it.mazhab == m.code }
                val mChunks = chunks.filter { it.mazhab == m.code }
                val mDecs = decisions.filter { it.mazhab == m.code }
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable {
                    compareMode = false
                    onSelectMazhab(m)
                }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${m.label} (${m.arabicLabel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            BahtsulBadge("${books.size} kitab", Emerald50, Emerald800)
                        }
                        Text("${mChunks.size} ibarat terindeks • ${mDecs.size} keputusan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            val books = kitabList.filter { it.mazhab == selectedMazhab.code || it.mazhab == MazhabOption.LINTAS_MAZHAB.code }
            val mChunks = chunks.filter { it.mazhab == selectedMazhab.code }
            val mDecs = decisions.filter { it.mazhab == selectedMazhab.code }

            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${selectedMazhab.label} • ${selectedMazhab.arabicLabel}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Emerald900)
                        Text("${books.size} kitab • ${mChunks.size} ibarat • ${mDecs.size} rumusan/keputusan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onAskAiForMazhab(selectedMazhab) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Tanya AI")
                            }
                            OutlinedButton(onClick = { onOpenForumForMazhab(selectedMazhab) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Forum")
                            }
                        }
                    }
                }
            }

            item {
                Text("Pustaka ${selectedMazhab.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            if (books.isEmpty()) {
                item {
                    NoticeCard("Belum Ada Kitab", "Tambahkan katalog & ibarat kitab mazhab ${selectedMazhab.label} melalui Perpustakaan Kitab Kuning.", SoftCream, InkMuted)
                }
            } else {
                items(books, key = { it.id }) { k ->
                    val status = KitabSourceStatus.fromCode(k.sourceStatus)
                    val (bg, fg) = sourceStatusColors(status)
                    OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(k.titleLatin, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                BahtsulBadge(status.label, bg, fg)
                            }
                            Text("${k.authorName.ifBlank { "-" }} • ${k.fanIlmu} • ${k.chunkCount} ibarat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
