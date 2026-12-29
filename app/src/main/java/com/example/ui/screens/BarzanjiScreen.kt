package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ibadah.BarzanjiCategory
import com.example.data.ibadah.BarzanjiData
import com.example.data.ibadah.BarzanjiSection
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarzanjiScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("barzanji_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Semua", "Rawi 1–19", "Mahallul Qiyam", "Doa Penutup")

    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSizeSp by remember { mutableFloatStateOf(26f) }
    var showIndexSheet by remember { mutableStateOf(false) }
    var bookmarkedId by remember { mutableStateOf(prefs.getString("last_section_id", null)) }

    val activeList = remember(selectedTab) {
        when (selectedTab) {
            1 -> BarzanjiData.sections.filter { it.category == BarzanjiCategory.RAWI }
            2 -> BarzanjiData.sections.filter { it.category == BarzanjiCategory.QIYAM }
            3 -> BarzanjiData.sections.filter { it.category == BarzanjiCategory.DOA }
            else -> BarzanjiData.sections
        }
    }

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
                    modifier = Modifier.testTag("barzanji_tab_$idx")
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
                    eyebrow = "Sayyid Ja'far al-Barzanji • Offline",
                    title = "Maulid Al-Barzanji",
                    subtitle = "Susunan lengkap Rawi 1–19, Mahallul Qiyam (Ya Nabi Salam 'Alaika), dan Doa Penutup Maulid.",
                    trailingBadge = "${BarzanjiData.sections.size} Bagian"
                )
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
                            .testTag("barzanji_index_button")
                    ) {
                        Icon(Icons.Outlined.FormatListNumbered, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lompat Rawi / Doa", maxLines = 1)
                    }
                    if (!bookmarkedId.isNullOrBlank()) {
                        val bmSection = BarzanjiData.sections.firstOrNull { it.id == bookmarkedId }
                        if (bmSection != null) {
                            FilledTonalButton(
                                onClick = {
                                    selectedTab = 0
                                    val idx = BarzanjiData.sections.indexOfFirst { it.id == bmSection.id }
                                    if (idx >= 0) {
                                        scope.launch { listState.animateScrollToItem(idx + 2) }
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("barzanji_resume_bookmark")
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp), tint = Gold700)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(bmSection.numberLabel, maxLines = 1)
                            }
                        }
                    }
                }
            }

            itemsIndexed(activeList, key = { _, item -> "${selectedTab}_${item.id}" }) { _, section ->
                BarzanjiSectionCard(
                    section = section,
                    isBookmarked = bookmarkedId == section.id,
                    showLatin = showLatin,
                    showTranslation = showTranslation,
                    arabicSizeSp = arabicSizeSp,
                    onToggleBookmark = {
                        val next = if (bookmarkedId == section.id) null else section.id
                        bookmarkedId = next
                        prefs.edit().apply {
                            if (next == null) remove("last_section_id") else putString("last_section_id", next)
                        }.apply()
                        vm.showMessage(
                            if (next != null) "Penanda bacaan disimpan: ${section.numberLabel}"
                            else "Penanda bacaan dihapus."
                        )
                    },
                    onCopy = {
                        val payload = buildString {
                            appendLine("${section.numberLabel} — ${section.title}")
                            appendLine(section.arabic)
                            appendLine()
                            appendLine(section.latin)
                            appendLine()
                            append(section.translation)
                        }
                        IbadahShareHelper.copyText(context, section.title, payload)
                        vm.showMessage("Bacaan ${section.numberLabel} disalin.")
                    },
                    onShare = {
                        val payload = buildString {
                            appendLine("*${section.numberLabel}: ${section.title}*")
                            appendLine()
                            appendLine(section.arabic)
                            appendLine()
                            appendLine(section.latin)
                            appendLine()
                            appendLine("Artinya: ${section.translation}")
                            append("\n— MY RIMUT (Maulid Al-Barzanji)")
                        }
                        IbadahShareHelper.shareText(context, section.title, payload)
                    }
                )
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
                    "Daftar Isi Maulid Al-Barzanji",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(BarzanjiData.sections) { index, sec ->
                        Surface(
                            onClick = {
                                showIndexSheet = false
                                selectedTab = 0
                                scope.launch { listState.animateScrollToItem(index + 2) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (sec.isQiyam) Gold200.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${sec.numberLabel} • ${sec.title}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (sec.isQiyam) FontWeight.Bold else FontWeight.Medium,
                                        color = if (sec.isQiyam) Gold700 else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        sec.category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (bookmarkedId == sec.id) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = "Penanda", tint = Gold700, modifier = Modifier.size(18.dp))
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
private fun BarzanjiSectionCard(
    section: BarzanjiSection,
    isBookmarked: Boolean,
    showLatin: Boolean,
    showTranslation: Boolean,
    arabicSizeSp: Float,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val cardColor = if (section.isQiyam) Gold50 else MaterialTheme.colorScheme.surface
    val border = if (section.isQiyam) BorderStroke(1.5.dp, Gold500) else null

    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (section.isQiyam) 3.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = cardColor,
            border = border,
            shape = RoundedCornerShape(18.dp),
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
                            color = if (section.isQiyam) Gold200 else Emerald50,
                            border = BorderStroke(1.dp, if (section.isQiyam) Gold600 else Emerald100)
                        ) {
                            Text(
                                section.numberLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (section.isQiyam) InkDark else Emerald900,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (section.isQiyam) Gold700 else MaterialTheme.colorScheme.onSurface
                        )
                        if (section.subtitle.isNotBlank()) {
                            Text(
                                section.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (section.isQiyam) InkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Hapus penanda" else "Tandai bacaan",
                                tint = if (isBookmarked) Gold700 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin bacaan", modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = onShare) {
                            Icon(Icons.Outlined.Share, contentDescription = "Bagikan bacaan", modifier = Modifier.size(19.dp))
                        }
                    }
                }

                ArabicScriptBlock(arabic = section.arabic, fontSizeSp = arabicSizeSp)

                IbadahLatinAndTranslation(
                    latin = section.latin,
                    translation = section.translation,
                    showLatin = showLatin,
                    showTranslation = showTranslation
                )

                if (section.hasChorusAfter) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Emerald50.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, Emerald100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Jawab Jama'ah ('Aththirillah)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald800
                            )
                            Text(
                                BarzanjiData.chorusArabic,
                                fontFamily = ArabicFontFamily,
                                fontSize = (arabicSizeSp - 5f).coerceAtLeast(18f).sp,
                                lineHeight = (arabicSizeSp + 6f).sp,
                                textAlign = TextAlign.End,
                                color = Emerald950,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (showLatin) {
                                Text(
                                    BarzanjiData.chorusLatin,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Emerald800
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
