package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.data.ibadah.IbadahVerse
import com.example.data.ibadah.TahlilData
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TahlilScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tawassul", "Tahlil Lengkap", "Doa Tahlil", "Ringkas")
    var khushushanName by remember { mutableStateOf("") }

    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSizeSp by remember { mutableFloatStateOf(26f) }
    var showIndexSheet by remember { mutableStateOf(false) }

    val counts = remember { mutableStateMapOf<String, Int>() }
    var tahlilTarget by remember { mutableIntStateOf(33) }

    val activeList = remember(selectedTab, tahlilTarget, khushushanName) {
        val raw = when (selectedTab) {
            0 -> TahlilData.tawassulLengkap
            1 -> TahlilData.tahlilLengkap
            2 -> TahlilData.doaTahlil
            else -> TahlilData.tahlilRingkas
        }
        val cleanName = khushushanName.trim()
        raw.map { v ->
            when {
                v.id == "th_14" -> v.copy(
                    targetCount = tahlilTarget,
                    instruction = "Dibaca $tahlilTarget kali"
                )
                v.id == "tw_11" && cleanName.isNotBlank() -> v.copy(
                    arabic = v.arabic.replace("(...)", "($cleanName)"),
                    latin = v.latin.replace("(...)", "($cleanName)"),
                    translation = v.translation.replace("(...)", "($cleanName)")
                )
                else -> v
            }
        }
    }

    val repeatableItems = remember(activeList) { activeList.filter { it.targetCount > 1 } }
    val completedRepeats = repeatableItems.count { (counts[it.id] ?: 0) >= it.targetCount }

    LaunchedEffect(selectedTab) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("tahlil_tab_$idx")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        IbadahReaderControlsBar(
            showLatin = showLatin,
            onToggleLatin = { showLatin = !showLatin },
            showTranslation = showTranslation,
            onToggleTranslation = { showTranslation = !showTranslation },
            arabicSizeSp = arabicSizeSp,
            onDecreaseFont = { arabicSizeSp = (arabicSizeSp - 2f).coerceAtLeast(20f) },
            onIncreaseFont = { arabicSizeSp = (arabicSizeSp + 2f).coerceAtMost(40f) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                IbadahHeroBanner(
                    eyebrow = "Amaliyah Ahlussunnah • Pesantren Riyadlul Muttaqien",
                    title = when (selectedTab) {
                        0 -> "Tawassul Lengkap"
                        1 -> "Tahlil Lengkap"
                        2 -> "Doa Tahlil"
                        else -> "Tahlil Ringkas"
                    },
                    subtitle = when (selectedTab) {
                        0 -> "12 hadhorot lengkap mulai Nabi Muhammad SAW, para Nabi, Malaikat, Sahabat, Imam 4 Madzhab, Auliya', Wali Songo, Masyayikh hingga ahli kubur."
                        1 -> "Susunan lengkap tawassul, surat pendek, Ayat Kursi, dzikir & sholawat."
                        2 -> "Doa arwah & penutup tahlil lengkap dengan teks Latin dan artinya."
                        else -> "Bacaan tahlil praktis untuk ziarah kubur & doa keluarga."
                    },
                    trailingBadge = if (repeatableItems.isNotEmpty()) "$completedRepeats/${repeatableItems.size} dzikir" else null
                )
            }

            if (selectedTab == 0) {
                item {
                    OutlinedTextField(
                        value = khushushanName,
                        onValueChange = { khushushanName = it },
                        label = { Text("Nama Khushushan (opsional)") },
                        placeholder = { Text("Misal: H. Fulan bin Fulan") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null) },
                        trailingIcon = {
                            if (khushushanName.isNotEmpty()) {
                                IconButton(onClick = { khushushanName = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Hapus nama khushushan")
                                }
                            }
                        },
                        supportingText = { Text("Otomatis disisipkan ke hadhorot no. 11 (Khushushan)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tawassul_khushushan_input")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showIndexSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tahlil_index_button")
                    ) {
                        Icon(Icons.Outlined.FormatListNumbered, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Daftar Urutan", maxLines = 1)
                    }
                    if (selectedTab == 1 || selectedTab == 3) {
                        OutlinedButton(
                            onClick = {
                                tahlilTarget = if (tahlilTarget == 33) 100 else 33
                                vm.showMessage("Target dzikir Tahlil diubah ke ${tahlilTarget}×")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tahlil_target_toggle")
                        ) {
                            Text("Laa ilaaha: ${tahlilTarget}×", maxLines = 1)
                        }
                    }
                    if (counts.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                counts.clear()
                                vm.showMessage("Semua hitungan tasbih direset.")
                            },
                            modifier = Modifier.testTag("tahlil_reset_all")
                        ) {
                            Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset semua hitungan")
                        }
                    }
                }
            }

            itemsIndexed(activeList, key = { _, item -> "${selectedTab}_${item.id}" }) { _, verse ->
                TahlilVerseCard(
                    verse = verse,
                    count = counts[verse.id] ?: 0,
                    showLatin = showLatin,
                    showTranslation = showTranslation,
                    arabicSizeSp = arabicSizeSp,
                    onIncrement = { counts[verse.id] = (counts[verse.id] ?: 0) + 1 },
                    onReset = { counts[verse.id] = 0 },
                    onCopy = {
                        val payload = buildString {
                            appendLine(verse.title)
                            appendLine(verse.arabic)
                            appendLine()
                            appendLine(verse.latin)
                            appendLine()
                            append(verse.translation)
                        }
                        IbadahShareHelper.copyText(context, verse.title, payload)
                        vm.showMessage("Bacaan disalin ke clipboard.")
                    },
                    onShare = {
                        val payload = buildString {
                            appendLine("*${verse.title}*")
                            appendLine()
                            appendLine(verse.arabic)
                            appendLine()
                            appendLine(verse.latin)
                            appendLine()
                            appendLine("Artinya: ${verse.translation}")
                            append("\n— MY RIMUT (Tawassul & Tahlil)")
                        }
                        IbadahShareHelper.shareText(context, verse.title, payload)
                    }
                )
            }

            if (selectedTab == 0) {
                item {
                    Button(
                        onClick = { selectedTab = 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tawassul_goto_tahlil")
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lanjut ke Susunan Tahlil", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    Button(
                        onClick = { selectedTab = 2 },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tahlil_goto_doa")
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lanjut ke Doa Tahlil", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showIndexSheet) {
        ModalBottomSheet(onDismissRequest = { showIndexSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Lompat ke Bagian",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(activeList) { index, verse ->
                        Surface(
                            onClick = {
                                showIndexSheet = false
                                scope.launch {
                                    // +3 on Tawassul tab (hero banner, khushushan field, action row); +2 otherwise
                                    val headerOffset = if (selectedTab == 0) 3 else 2
                                    listState.animateScrollToItem(index + headerOffset)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    verse.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (verse.targetCount > 1) {
                                    Text(
                                        "${verse.targetCount}×",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Emerald800,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TahlilVerseCard(
    verse: IbadahVerse,
    count: Int,
    showLatin: Boolean,
    showTranslation: Boolean,
    arabicSizeSp: Float,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Emerald50,
                        border = BorderStroke(1.dp, Emerald100)
                    ) {
                        Text(
                            verse.sectionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald900,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        verse.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (verse.instruction.isNotBlank()) {
                        Text(
                            verse.instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = Gold700
                        )
                    }
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin bacaan", modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = "Bagikan bacaan", modifier = Modifier.size(19.dp))
                    }
                }
            }

            ArabicScriptBlock(arabic = verse.arabic, fontSizeSp = arabicSizeSp)

            IbadahLatinAndTranslation(
                latin = verse.latin,
                translation = verse.translation,
                showLatin = showLatin,
                showTranslation = showTranslation
            )

            if (verse.targetCount > 1) {
                InlineTasbihCounter(
                    count = count,
                    target = verse.targetCount,
                    onIncrement = onIncrement,
                    onReset = onReset,
                    tagPrefix = "tahlil_counter_${verse.id}"
                )
            }
        }
    }
}
