package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { QuranRepository(context) }

    var surahList by remember { mutableStateOf(QuranPopularFallbackData.allSurahMetadata) }
    var isLoadingList by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var selectedJuz by remember { mutableIntStateOf(0) } // 0 = All
    var offlineDownloading by remember { mutableStateOf(false) }
    var offlineProgress by remember { mutableStateOf(0 to 114) }

    var lastRead by remember { mutableStateOf(repo.getLastRead()) }
    var bookmarks by remember { mutableStateOf(repo.getBookmarks()) }
    var selectedQariId by remember { mutableStateOf(repo.getSelectedQariId()) }

    var activeSurahNumber by remember { mutableStateOf<Int?>(null) }
    var initialScrollAyat by remember { mutableIntStateOf(1) }
    var activeDetail by remember { mutableStateOf<QuranSurahDetail?>(null) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf<String?>(null) }

    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSizeSp by remember { mutableFloatStateOf(27f) }
    var repeatAyat by remember { mutableStateOf(false) }

    // Lifecycle-safe online-only streaming MediaPlayer (no local MP3 storage)
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingLabel by remember { mutableStateOf<String?>(null) }
    var playingAyatNo by remember { mutableStateOf<Int?>(null) } // null = full surah
    var isPreparingAudio by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var audioPosMs by remember { mutableIntStateOf(0) }
    var audioDurMs by remember { mutableIntStateOf(0) }
    var audioError by remember { mutableStateOf<String?>(null) }

    fun stopAndReleaseAudio() {
        runCatching {
            player?.stop()
        }
        runCatching {
            player?.release()
        }
        player = null
        isPreparingAudio = false
        isPlaying = false
        playingLabel = null
        playingAyatNo = null
        audioPosMs = 0
        audioDurMs = 0
    }

    fun playStreamUrl(url: String?, label: String, ayatNo: Int?) {
        audioError = null
        if (url.isNullOrBlank()) {
            audioError = "Tautan murottal online belum tersedia untuk surah ini. Pastikan perangkat terhubung internet lalu muat ulang."
            return
        }
        stopAndReleaseAudio()
        isPreparingAudio = true
        playingLabel = label
        playingAyatNo = ayatNo
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { ready ->
                    isPreparingAudio = false
                    audioDurMs = ready.duration.coerceAtLeast(0)
                    ready.isLooping = repeatAyat && ayatNo != null
                    ready.start()
                    isPlaying = true
                }
                setOnCompletionListener {
                    if (repeatAyat && ayatNo != null) {
                        runCatching { it.seekTo(0); it.start() }
                    } else {
                        isPlaying = false
                        audioPosMs = 0
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isPreparingAudio = false
                    isPlaying = false
                    audioError = "Gagal memutar murottal online. Periksa koneksi internet Anda."
                    true
                }
                prepareAsync()
            }
            player = mp
        }.onFailure {
            isPreparingAudio = false
            audioError = "Tidak dapat memulai streaming murottal: ${it.localizedMessage ?: "cek koneksi internet."}"
        }
    }

    LaunchedEffect(repeatAyat, playingAyatNo, player) {
        runCatching { player?.isLooping = repeatAyat && playingAyatNo != null }
    }

    LaunchedEffect(isPlaying, player) {
        while (isPlaying && player != null) {
            runCatching {
                audioPosMs = player?.currentPosition ?: 0
                audioDurMs = player?.duration ?: audioDurMs
            }
            delay(500L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopAndReleaseAudio() }
    }

    LaunchedEffect(Unit) {
        isLoadingList = true
        surahList = repo.loadSurahList()
        isLoadingList = false
    }

    fun openSurah(nomor: Int, startAyat: Int = 1, forceRefresh: Boolean = false) {
        stopAndReleaseAudio()
        audioError = null
        activeSurahNumber = nomor
        initialScrollAyat = startAyat
        isLoadingDetail = true
        detailError = null
        scope.launch {
            repo.loadSurahDetail(nomor, forceRefresh = forceRefresh)
                .onSuccess { detail ->
                    activeDetail = detail
                    detailError = null
                    lastRead = QuranLastRead(detail.nomor, detail.namaLatin, startAyat)
                    repo.saveLastRead(detail.nomor, detail.namaLatin, startAyat)
                    val cachedIds = repo.getCachedSurahNumbers()
                    surahList = surahList.map { it.copy(isCachedOffline = it.nomor in cachedIds) }
                }
                .onFailure { err ->
                    activeDetail = null
                    detailError = err.localizedMessage ?: "Gagal memuat ayat."
                }
            isLoadingDetail = false
        }
    }

    val currentSurahNum = activeSurahNumber
    if (currentSurahNum != null) {
        BackHandler {
            stopAndReleaseAudio()
            activeSurahNumber = null
        }

        val readerListState = rememberLazyListState()
        LaunchedEffect(activeDetail?.nomor, initialScrollAyat) {
            val detail = activeDetail ?: return@LaunchedEffect
            if (initialScrollAyat > 1) {
                val targetIndex = (initialScrollAyat).coerceIn(0, detail.ayat.size)
                readerListState.scrollToItem(targetIndex)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky top bar
            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        stopAndReleaseAudio()
                        activeSurahNumber = null
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali ke daftar surah")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            activeDetail?.namaLatin ?: surahList.firstOrNull { it.nomor == currentSurahNum }?.namaLatin ?: "Surah $currentSurahNum",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        activeDetail?.let { d ->
                            val srcLabel = if (d.isFromOfflineCache) "Teks Offline" else "equran.id (Kemenag)"
                            Text(
                                "${d.arti} • ${d.jumlahAyat} ayat • $srcLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { openSurah(currentSurahNum, 1, forceRefresh = true) }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Muat ulang dari equran.id")
                    }
                }
            }

            // Reader controls + Qari picker
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IbadahReaderControlsBar(
                    showLatin = showLatin,
                    onToggleLatin = { showLatin = !showLatin },
                    showTranslation = showTranslation,
                    onToggleTranslation = { showTranslation = !showTranslation },
                    arabicSizeSp = arabicSizeSp,
                    onDecreaseFont = { arabicSizeSp = (arabicSizeSp - 2f).coerceAtLeast(20f) },
                    onIncreaseFont = { arabicSizeSp = (arabicSizeSp + 2f).coerceAtMost(42f) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Qari:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkMuted)
                    QuranQari.all.forEach { qari ->
                        FilterChip(
                            selected = selectedQariId == qari.id,
                            onClick = {
                                selectedQariId = qari.id
                                repo.saveSelectedQariId(qari.id)
                            },
                            label = { Text(qari.name.substringBefore(" "), maxLines = 1) }
                        )
                    }
                }

                // Online Murottal Mini Player
                activeDetail?.let { detail ->
                    val fullUrl = detail.audioFull[selectedQariId]
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Emerald50,
                        border = BorderStroke(1.dp, Emerald100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledIconButton(
                                    onClick = {
                                        if (isPlaying && playingAyatNo == null) {
                                            runCatching { player?.pause() }
                                            isPlaying = false
                                        } else if (player != null && !isPlaying && playingAyatNo == null && !isPreparingAudio) {
                                            runCatching { player?.start() }
                                            isPlaying = true
                                        } else {
                                            playStreamUrl(
                                                url = fullUrl,
                                                label = "${detail.namaLatin} (Full) • ${QuranQari.byId(selectedQariId).name}",
                                                ayatNo = null
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("quran_play_full_btn")
                                ) {
                                    when {
                                        isPreparingAudio -> CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = PureWhite
                                        )
                                        isPlaying -> Icon(Icons.Outlined.Pause, contentDescription = "Jeda murottal")
                                        else -> Icon(Icons.Outlined.PlayArrow, contentDescription = "Putar murottal online")
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        playingLabel ?: "Murottal Online • ${QuranQari.byId(selectedQariId).name}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (fullUrl != null) "Streaming online (tidak disimpan ke memori HP)"
                                        else "Tekan segarkan saat online untuk tautan murottal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Emerald800
                                    )
                                }
                                IconButton(onClick = { repeatAyat = !repeatAyat }) {
                                    Icon(
                                        Icons.Outlined.RepeatOne,
                                        contentDescription = "Ulang ayat",
                                        tint = if (repeatAyat) Emerald900 else InkMuted
                                    )
                                }
                                if (player != null || isPreparingAudio) {
                                    IconButton(onClick = { stopAndReleaseAudio() }) {
                                        Icon(Icons.Outlined.Stop, contentDescription = "Hentikan murottal", tint = StatusDanger)
                                    }
                                }
                            }
                            AnimatedVisibility(visible = audioDurMs > 0 && (isPlaying || audioPosMs > 0)) {
                                Slider(
                                    value = audioPosMs.toFloat().coerceIn(0f, audioDurMs.toFloat().coerceAtLeast(1f)),
                                    onValueChange = { pos ->
                                        audioPosMs = pos.toInt()
                                        runCatching { player?.seekTo(pos.toInt()) }
                                    },
                                    valueRange = 0f..audioDurMs.toFloat().coerceAtLeast(1f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            audioError?.let { err ->
                                Text(err, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            when {
                isLoadingDetail -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator()
                        Text("Memuat ayat dari equran.id...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                detailError != null -> Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.CloudOff, contentDescription = null, modifier = Modifier.size(44.dp), tint = InkMuted)
                        Text(detailError.orEmpty(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { openSurah(currentSurahNum, 1, forceRefresh = true) }) {
                            Text("Coba Muat Ulang")
                        }
                    }
                }
                activeDetail != null -> {
                    val detail = activeDetail!!
                    LazyColumn(
                        state = readerListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (detail.nomor != 1 && detail.nomor != 9) {
                            item(key = "bismillah") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Gold50,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                            fontFamily = ArabicFontFamily,
                                            fontSize = (arabicSizeSp + 2f).sp,
                                            lineHeight = ((arabicSizeSp + 2f) * 1.8f).sp,
                                            color = Emerald900,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(detail.ayat, key = { "ayat_${detail.nomor}_${it.nomorAyat}" }) { ayat ->
                            val bm = QuranBookmark(detail.nomor, detail.namaLatin, ayat.nomorAyat)
                            val isBookmarked = bookmarks.any { it.key == bm.key }
                            val isAyatPlaying = playingAyatNo == ayat.nomorAyat && (isPlaying || isPreparingAudio)

                            ElevatedCard(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = if (isAyatPlaying) Emerald50 else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(shape = CircleShape, color = Emerald900) {
                                            Text(
                                                "${ayat.nomorAyat}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                if (isAyatPlaying && isPlaying) {
                                                    runCatching { player?.pause() }
                                                    isPlaying = false
                                                } else {
                                                    playStreamUrl(
                                                        url = ayat.audio[selectedQariId],
                                                        label = "${detail.namaLatin}:${ayat.nomorAyat} • ${QuranQari.byId(selectedQariId).name}",
                                                        ayatNo = ayat.nomorAyat
                                                    )
                                                }
                                            }) {
                                                Icon(
                                                    if (isAyatPlaying && isPlaying) Icons.Outlined.PauseCircle else Icons.Outlined.PlayCircle,
                                                    contentDescription = "Putar ayat ${ayat.nomorAyat}",
                                                    tint = Emerald900
                                                )
                                            }
                                            IconButton(onClick = {
                                                bookmarks = repo.toggleBookmark(bm)
                                                lastRead = QuranLastRead(detail.nomor, detail.namaLatin, ayat.nomorAyat)
                                                repo.saveLastRead(detail.nomor, detail.namaLatin, ayat.nomorAyat)
                                                vm.notifyIfNeeded(
                                                    if (!isBookmarked) "Ayat ${detail.namaLatin}:${ayat.nomorAyat} ditandai."
                                                    else "Penanda dihapus."
                                                )
                                            }) {
                                                Icon(
                                                    if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = "Tandai ayat ${ayat.nomorAyat}",
                                                    tint = if (isBookmarked) Gold600 else InkMuted
                                                )
                                            }
                                            IconButton(onClick = {
                                                val text = "${detail.namaLatin} (${detail.nomor}:${ayat.nomorAyat})\n${ayat.teksArab}\n${ayat.teksLatin}\n\"${ayat.teksIndonesia}\""
                                                IbadahShareHelper.copyText(context, "Ayat Al-Qur'an", text)
                                                vm.showMessage("Ayat disalin.")
                                            }) {
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin ayat", tint = InkMuted)
                                            }
                                            IconButton(onClick = {
                                                val text = "${detail.namaLatin} (${detail.nomor}:${ayat.nomorAyat})\n${ayat.teksArab}\n${ayat.teksLatin}\n\"${ayat.teksIndonesia}\""
                                                IbadahShareHelper.shareText(context, "${detail.namaLatin}:${ayat.nomorAyat}", text)
                                            }) {
                                                Icon(Icons.Outlined.Share, contentDescription = "Bagikan ayat", tint = InkMuted)
                                            }
                                        }
                                    }

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ayat.teksArab,
                                            fontFamily = ArabicFontFamily,
                                            fontSize = arabicSizeSp.sp,
                                            lineHeight = (arabicSizeSp * 1.9f).sp,
                                            textAlign = TextAlign.Right,
                                            style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (showLatin && ayat.teksLatin.isNotBlank()) {
                                        Text(
                                            text = ayat.teksLatin,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                            color = Emerald800
                                        )
                                    }
                                    if (showTranslation && ayat.teksIndonesia.isNotBlank()) {
                                        Text(
                                            text = ayat.teksIndonesia,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "surah_nav") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (detail.nomor > 1) openSurah(detail.nomor - 1) },
                                    enabled = detail.nomor > 1,
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("← Surah Sebelumnya", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = { if (detail.nomor < 114) openSurah(detail.nomor + 1) },
                                    enabled = detail.nomor < 114,
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Surah Berikutnya →", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        item { Spacer(Modifier.height(20.dp)) }
                    }
                }
            }
        }
        return
    }

    // Main Surah Index (114 Surahs)
    val cachedCount = remember(surahList) { surahList.count { it.isCachedOffline } }
    val filtered = remember(surahList, search, selectedJuz) {
        val q = search.trim().lowercase()
        val juzRange = if (selectedJuz > 0) QuranJuzHelper.surahRangeForJuz(selectedJuz) else (1..114)
        surahList.filter { s ->
            s.nomor in juzRange && (q.isBlank() ||
                s.namaLatin.lowercase().contains(q) ||
                s.arti.lowercase().contains(q) ||
                s.nama.contains(q) ||
                s.nomor.toString() == q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IbadahHeroBanner(
                eyebrow = "Al-Qur'an Al-Karim • Kemenag RI (equran.id)",
                title = "114 Surah & Murottal Online",
                subtitle = "Teks Arab Uthmani, Latin & terjemah Indonesia. Teks bisa disimpan offline; murottal 6 qari diputar streaming online.",
                trailingBadge = "$cachedCount/114 offline"
            )
        }

        // Last read card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable { openSurah(lastRead.surahNomor, lastRead.ayatNomor) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(
                        Brush.horizontalGradient(listOf(Gold50, PureWhite))
                    ).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("LANJUTKAN MEMBACA", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                        Text("${lastRead.surahNamaLatin} • Ayat ${lastRead.ayatNomor}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp), tint = Gold700)
                }
            }
        }

        // Offline batch download text button
        item {
            OutlinedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Simpan Semua Teks 114 Surah Offline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Hanya menyimpan teks (beberapa MB), bukan file MP3.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (cachedCount < 114) {
                            FilledTonalButton(
                                onClick = {
                                    if (offlineDownloading) return@FilledTonalButton
                                    offlineDownloading = true
                                    scope.launch {
                                        val (ok, fail) = repo.downloadAllSurahTextsOffline { done, total ->
                                            offlineProgress = done to total
                                        }
                                        offlineDownloading = false
                                        val cachedIds = repo.getCachedSurahNumbers()
                                        surahList = surahList.map { it.copy(isCachedOffline = it.nomor in cachedIds) }
                                        vm.showMessage("Teks offline tersimpan: $ok/114 surah" + if (fail > 0) " ($fail gagal, coba lagi)." else ".")
                                    }
                                },
                                enabled = !offlineDownloading,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("quran_save_all_offline_btn")
                            ) {
                                Text(if (offlineDownloading) "${offlineProgress.first}/114" else "Simpan")
                            }
                        } else {
                            Surface(shape = RoundedCornerShape(999.dp), color = Emerald50) {
                                Text("Lengkap", style = MaterialTheme.typography.labelSmall, color = Emerald900, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                    if (offlineDownloading) {
                        LinearProgressIndicator(
                            progress = { offlineProgress.first / 114f },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Bookmarks strip
        if (bookmarks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Penanda Ayat", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bookmarks.take(10).forEach { bm ->
                            AssistChip(
                                onClick = { openSurah(bm.surahNomor, bm.ayatNomor) },
                                label = { Text("${bm.surahNamaLatin}:${bm.ayatNomor}") },
                                leadingIcon = { Icon(Icons.Outlined.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }
        }

        // Search + Juz filter
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Cari nama surah, arti, atau nomor (1–114)...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("quran_search_input")
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = selectedJuz == 0, onClick = { selectedJuz = 0 }, label = { Text("Semua Surah") })
                (1..30).forEach { juz ->
                    FilterChip(
                        selected = selectedJuz == juz,
                        onClick = { selectedJuz = juz },
                        label = { Text("Juz $juz") }
                    )
                }
            }
        }

        if (isLoadingList && surahList.isEmpty()) {
            item { Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        }

        items(filtered, key = { "surah_${it.nomor}" }) { s ->
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { openSurah(s.nomor, 1) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Emerald50),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${s.nomor}", fontWeight = FontWeight.Bold, color = Emerald900, style = MaterialTheme.typography.titleSmall)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(s.namaLatin, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (s.isCachedOffline) {
                                Surface(shape = RoundedCornerShape(999.dp), color = Emerald50) {
                                    Text("Offline", style = MaterialTheme.typography.labelSmall, color = Emerald800, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Text(
                            "${s.arti} • ${s.tempatTurun} • ${s.jumlahAyat} ayat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        s.nama,
                        fontFamily = ArabicFontFamily,
                        fontSize = 20.sp,
                        color = Emerald900
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

private fun MainViewModel.notifyIfNeeded(msg: String) {
    showMessage(msg)
}
