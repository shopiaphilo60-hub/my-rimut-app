package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.ibadah.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaulidQosidahScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val repo = remember(context) { MaulidRepository(context) }
    val catalog = remember(repo) { repo.getCatalog() }

    var selectedBook by remember { mutableStateOf<MaulidBook?>(null) }
    var categoryFilter by remember { mutableStateOf<MaulidBookCategory?>(null) }
    var cachedFlags by remember {
        mutableStateOf(catalog.associate { it.id to repo.isBookCached(it.id) })
    }

    val current = selectedBook
    if (current != null) {
        MaulidBookReader(
            book = current,
            repo = repo,
            vm = vm,
            onBack = {
                cachedFlags = catalog.associate { it.id to repo.isBookCached(it.id) }
                selectedBook = null
            }
        )
        return
    }

    val filtered = remember(catalog, categoryFilter) {
        if (categoryFilter == null) catalog else catalog.filter { it.category == categoryFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        item {
            IbadahHeroBanner(
                eyebrow = "Setara NU Online • Online & Offline",
                title = "Maulid & Qosidah",
                subtitle = "7 Kitab Maulid utama (Al-Barzanji, Ad-Diba'i, Simthudduror, Burdah, Adh-Dhiya'ul Lami', Syaraful Anam, Al-Azab) & Qasidah Populer.",
                trailingBadge = "${catalog.size} Kitab"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = categoryFilter == null,
                    onClick = { categoryFilter = null },
                    label = { Text("Semua (${catalog.size})") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("maulid_filter_all")
                )
                FilterChip(
                    selected = categoryFilter == MaulidBookCategory.MAULID,
                    onClick = { categoryFilter = MaulidBookCategory.MAULID },
                    label = { Text("Kitab Maulid") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("maulid_filter_maulid")
                )
                FilterChip(
                    selected = categoryFilter == MaulidBookCategory.QASIDAH,
                    onClick = { categoryFilter = MaulidBookCategory.QASIDAH },
                    label = { Text("Qasidah") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("maulid_filter_qasidah")
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Emerald50,
                border = BorderStroke(1.dp, Emerald100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.OfflinePin, contentDescription = null, tint = Emerald800, modifier = Modifier.size(18.dp))
                    Text(
                        "Teks online bersumber dari mirror terbuka NU Online (sholawat-json). Semua kitab otomatis memiliki cadangan offline bawaan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald900
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { book ->
            val isCached = cachedFlags[book.id] == true
            val hasOnline = !book.nuOnlineSlug.isNullOrBlank()
            ElevatedCard(
                onClick = { selectedBook = book },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("maulid_book_${book.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (book.category == MaulidBookCategory.MAULID) Emerald50 else Gold50,
                        border = BorderStroke(
                            1.dp,
                            if (book.category == MaulidBookCategory.MAULID) Emerald100 else Gold200
                        ),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (book.category == MaulidBookCategory.MAULID) Icons.Outlined.HistoryEdu else Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = if (book.category == MaulidBookCategory.MAULID) Emerald800 else Gold700,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(book.author, style = MaterialTheme.typography.labelMedium, color = Gold700)
                        Text(
                            book.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Emerald50,
                                border = BorderStroke(1.dp, Emerald100)
                            ) {
                                Text(
                                    if (isCached) "Tersimpan NU Online" else "Offline Siap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald900,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (hasOnline) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = StatusInfoBg
                                ) {
                                    Text(
                                        "Sync Online",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusInfo,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Buka kitab", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaulidBookReader(
    book: MaulidBook,
    repo: MaulidRepository,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var loaded by remember(book.id) { mutableStateOf<LoadedMaulidBook?>(null) }
    var isRefreshing by remember(book.id) { mutableStateOf(false) }
    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSizeSp by remember { mutableFloatStateOf(26f) }
    var showIndexSheet by remember { mutableStateOf(false) }
    var bookmarkedId by remember(book.id) { mutableStateOf(repo.getBookmark(book.id)) }

    LaunchedEffect(book.id) {
        loaded = repo.loadBook(book, forceRefreshOnline = false)
    }

    val chapters = loaded?.chapters.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("maulid_reader_back")
            ) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Kembali ke daftar Maulid & Qosidah")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    loaded?.source?.label ?: "Memuat...",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald800
                )
            }
            if (!book.nuOnlineSlug.isNullOrBlank()) {
                IconButton(
                    enabled = !isRefreshing,
                    onClick = {
                        scope.launch {
                            isRefreshing = true
                            val updated = repo.loadBook(book, forceRefreshOnline = true)
                            loaded = updated
                            isRefreshing = false
                            updated.note?.let { vm.showMessage(it) }
                        }
                    },
                    modifier = Modifier.testTag("maulid_sync_online")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.CloudDownload, contentDescription = "Muat & simpan teks online NU Online")
                    }
                }
            }
        }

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

        if (loaded == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Emerald800)
            }
        } else {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    IbadahHeroBanner(
                        eyebrow = "${book.author} • ${loaded!!.source.label}",
                        title = book.title,
                        subtitle = book.description,
                        trailingBadge = "${chapters.size} Bagian"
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
                                .testTag("maulid_index_button")
                        ) {
                            Icon(Icons.Outlined.FormatListNumbered, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lompat Fasal / Doa", maxLines = 1)
                        }
                        if (!bookmarkedId.isNullOrBlank()) {
                            val bmIdx = chapters.indexOfFirst { it.id == bookmarkedId }
                            if (bmIdx >= 0) {
                                FilledTonalButton(
                                    onClick = { scope.launch { listState.animateScrollToItem(bmIdx + 2) } },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("maulid_resume_bookmark")
                                ) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp), tint = Gold700)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(chapters[bmIdx].numberLabel, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                itemsIndexed(chapters, key = { _, ch -> ch.id }) { _, chapter ->
                    MaulidChapterCard(
                        bookTitle = book.title,
                        chapter = chapter,
                        isBookmarked = bookmarkedId == chapter.id,
                        showLatin = showLatin,
                        showTranslation = showTranslation,
                        arabicSizeSp = arabicSizeSp,
                        onToggleBookmark = {
                            val next = if (bookmarkedId == chapter.id) null else chapter.id
                            bookmarkedId = next
                            repo.setBookmark(book.id, next)
                            vm.showMessage(
                                if (next != null) "Penanda disimpan: ${chapter.numberLabel}"
                                else "Penanda dihapus."
                            )
                        },
                        onCopy = {
                            val payload = buildString {
                                appendLine("${book.title} — ${chapter.numberLabel}: ${chapter.title}")
                                appendLine(chapter.arabic)
                                if (chapter.latin.isNotBlank()) {
                                    appendLine()
                                    appendLine(chapter.latin)
                                }
                                if (chapter.translation.isNotBlank()) {
                                    appendLine()
                                    append(chapter.translation)
                                }
                            }
                            IbadahShareHelper.copyText(context, chapter.title, payload)
                            vm.showMessage("Bacaan ${chapter.numberLabel} disalin.")
                        },
                        onShare = {
                            val payload = buildString {
                                appendLine("*${book.title} — ${chapter.numberLabel}: ${chapter.title}*")
                                appendLine()
                                appendLine(chapter.arabic)
                                if (chapter.latin.isNotBlank()) {
                                    appendLine()
                                    appendLine(chapter.latin)
                                }
                                if (chapter.translation.isNotBlank()) {
                                    appendLine()
                                    appendLine("Artinya: ${chapter.translation}")
                                }
                                append("\n— MY RIMUT (Maulid & Qosidah)")
                            }
                            IbadahShareHelper.shareText(context, chapter.title, payload)
                        }
                    )
                }
            }
        }
    }

    if (showIndexSheet && chapters.isNotEmpty()) {
        ModalBottomSheet(onDismissRequest = { showIndexSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Daftar Isi — ${book.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(chapters) { index, sec ->
                        Surface(
                            onClick = {
                                showIndexSheet = false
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
                                Text(
                                    "${sec.numberLabel} • ${sec.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (sec.isQiyam) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sec.isQiyam) Gold700 else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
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
private fun MaulidChapterCard(
    bookTitle: String,
    chapter: MaulidChapter,
    isBookmarked: Boolean,
    showLatin: Boolean,
    showTranslation: Boolean,
    arabicSizeSp: Float,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val cardColor = if (chapter.isQiyam) Gold50 else MaterialTheme.colorScheme.surface
    val border = if (chapter.isQiyam) BorderStroke(1.5.dp, Gold500) else null

    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (chapter.isQiyam) 3.dp else 1.dp),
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
                            color = if (chapter.isQiyam) Gold200 else Emerald50,
                            border = BorderStroke(1.dp, if (chapter.isQiyam) Gold600 else Emerald100)
                        ) {
                            Text(
                                chapter.numberLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (chapter.isQiyam) InkDark else Emerald900,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (chapter.isQiyam) Gold700 else MaterialTheme.colorScheme.onSurface
                        )
                        if (chapter.subtitle.isNotBlank()) {
                            Text(
                                chapter.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (chapter.isQiyam) InkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Hapus penanda $bookTitle" else "Tandai bacaan $bookTitle",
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

                ArabicScriptBlock(arabic = chapter.arabic, fontSizeSp = arabicSizeSp)

                if (chapter.latin.isNotBlank() || chapter.translation.isNotBlank()) {
                    IbadahLatinAndTranslation(
                        latin = chapter.latin,
                        translation = chapter.translation,
                        showLatin = showLatin && chapter.latin.isNotBlank(),
                        showTranslation = showTranslation && chapter.translation.isNotBlank()
                    )
                }

                if (chapter.chorusArabic.isNotBlank()) {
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
                                "Jawab Jama'ah",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald800
                            )
                            Text(
                                chapter.chorusArabic,
                                fontFamily = ArabicFontFamily,
                                fontSize = (arabicSizeSp - 5f).coerceAtLeast(18f).sp,
                                lineHeight = (arabicSizeSp + 6f).sp,
                                textAlign = TextAlign.End,
                                color = Emerald950,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (showLatin && chapter.chorusLatin.isNotBlank()) {
                                Text(
                                    chapter.chorusLatin,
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
