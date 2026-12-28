package com.example.bahtsul.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.bahtsul.data.*
import com.example.ui.theme.*

/**
 * Combined 3D/2D 4-Madzhab Majelis Hall + direct Question Form with multi-select madzhab picker.
 * Asking any question queries Firebase AI Logic and immediately displays structured answers
 * with bare-Arabic (gundul) ibaroh quotes, translations, and kitab sources for selected madhhabs.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BahtsulFourMadzhabRoomScreen(
    kitabList: List<KitabEntry>,
    roomViewMode: RoomViewMode,
    aiState: FourMadzhabUiState,
    initialQuestion: String = "",
    initialMazhabs: Set<MazhabOption> = MazhabOption.fourMazhab.toSet(),
    onChangeMode: (RoomViewMode) -> Unit,
    onAskQuestion: (String, List<MazhabOption>) -> Unit,
    onResetState: () -> Unit,
    onOpenPustaka: () -> Unit,
    onCopyFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var question by remember(initialQuestion) { mutableStateOf(initialQuestion) }
    var selectedMazhabs by remember(initialMazhabs) {
        mutableStateOf(
            initialMazhabs.filter { it in MazhabOption.fourMazhab }.toSet()
                .ifEmpty { MazhabOption.fourMazhab.toSet() }
        )
    }
    var webGlFailed by remember { mutableStateOf(false) }
    val effectiveMode = if (webGlFailed) RoomViewMode.FALLBACK_2D else roomViewMode

    val orderedSelected = remember(selectedMazhabs) {
        MazhabOption.fourMazhab.filter { it in selectedMazhabs }
    }
    val allFourSelected = orderedSelected.size == MazhabOption.fourMazhab.size
    val activeCodes = remember(orderedSelected) { orderedSelected.map { it.code }.toSet() }
    val activeHighlight = aiState is FourMadzhabUiState.Generating || aiState is FourMadzhabUiState.Success

    val matchedPdfKitab = remember(aiState, kitabList) {
        if (aiState !is FourMadzhabUiState.Success) emptyList()
        else {
            val allRefs = aiState.answer.selectedAnswers()
                .flatMap { m -> m.referensi + m.ibarohList.map { it.kitabSource } }
                .joinToString(" ")
                .lowercase()
            kitabList.filter { k ->
                k.sourceUrl.startsWith("https://") &&
                    k.titleLatin.length >= 4 &&
                    allRefs.contains(k.titleLatin.substringBefore("(").trim().lowercase())
            }.distinctBy { it.sourceUrl }.take(6)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + 3D / 2D toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Majelis 3D & Tanya 4 Madzhab",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Ajukan masalah, langsung dijawab 4 madzhab (riwayat pribadi akun Anda)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = effectiveMode == RoomViewMode.VIRTUAL_3D,
                        onClick = {
                            webGlFailed = false
                            onChangeMode(RoomViewMode.VIRTUAL_3D)
                        },
                        label = { Text("3D") },
                        modifier = Modifier.testTag("bahtsul_4m_mode_3d")
                    )
                    FilterChip(
                        selected = effectiveMode == RoomViewMode.FALLBACK_2D,
                        onClick = { onChangeMode(RoomViewMode.FALLBACK_2D) },
                        label = { Text("2D") },
                        modifier = Modifier.testTag("bahtsul_4m_mode_2d")
                    )
                }
            }
        }

        // 3D or 2D Four-Madzhab Majelis Visual
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (effectiveMode == RoomViewMode.VIRTUAL_3D) {
                    val html = remember(activeHighlight, activeCodes) {
                        buildFourMadzhab3dHtml(activeHighlight, activeCodes)
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = false
                                webChromeClient = object : WebChromeClient() {
                                    override fun onConsoleMessage(msg: android.webkit.ConsoleMessage?): Boolean {
                                        if (msg?.message()?.contains("WEBGL_UNSUPPORTED") == true) {
                                            webGlFailed = true
                                        }
                                        return true
                                    }
                                }
                            }
                        },
                        update = { view ->
                            view.loadDataWithBaseURL("about:blank", html, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                } else {
                    FourMadzhabMajelis2D(isActive = activeHighlight, activeCodes = activeCodes)
                }
            }
        }

        // Direct Question Form inside the 3D Room
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Formulir Ajukan Masalah",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Tulis pertanyaan fiqh / keislaman...") },
                        placeholder = { Text("Contoh: Bagaimana hukum bersentuhan kulit antara suami istri terhadap wudhu?") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bahtsul_4m_question_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Hukum sentuh kulit suami istri saat berwudhu",
                            "Hukum qunut subuh dalam shalat fardhu",
                            "Hukum zakat fitrah dengan uang"
                        ).forEach { sample ->
                            AssistChip(
                                onClick = { question = sample },
                                label = { Text(sample, maxLines = 1) }
                            )
                        }
                    }
                    Text(
                        "Pilih Madzhab (bisa centang lebih dari satu)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = allFourSelected,
                            onClick = { selectedMazhabs = MazhabOption.fourMazhab.toSet() },
                            label = { Text("Semua (4)") },
                            leadingIcon = if (allFourSelected) {
                                { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("bahtsul_pick_all_4")
                        )
                        MazhabOption.fourMazhab.forEach { opt ->
                            val isChecked = opt in selectedMazhabs
                            FilterChip(
                                selected = isChecked,
                                onClick = {
                                    if (isChecked) {
                                        if (selectedMazhabs.size > 1) {
                                            selectedMazhabs = selectedMazhabs - opt
                                        }
                                    } else {
                                        selectedMazhabs = selectedMazhabs + opt
                                    }
                                },
                                label = { Text(opt.label) },
                                leadingIcon = if (isChecked) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bahtsul_pick_${opt.code.lowercase()}")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val submitLabel = when {
                            allFourSelected -> "Ajukan ke 4 Madzhab"
                            orderedSelected.size == 1 -> "Ajukan ke ${orderedSelected.first().label}"
                            else -> "Ajukan ke ${orderedSelected.size} Madzhab"
                        }
                        Button(
                            onClick = { onAskQuestion(question, orderedSelected) },
                            enabled = question.trim().length >= 5 &&
                                orderedSelected.isNotEmpty() &&
                                aiState !is FourMadzhabUiState.CheckingQuota &&
                                aiState !is FourMadzhabUiState.Generating,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bahtsul_4m_submit_btn")
                        ) {
                            Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(submitLabel)
                        }
                        if (aiState !is FourMadzhabUiState.Idle) {
                            OutlinedButton(
                                onClick = {
                                    question = ""
                                    onResetState()
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Baru")
                            }
                        }
                    }
                }
            }
        }

        // Loading / Error / Quota states
        when (aiState) {
            FourMadzhabUiState.Idle -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Emerald50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Emerald800, modifier = Modifier.size(18.dp))
                            Text(
                                "Privasi akun terjaga: pertanyaan & jawaban tersimpan hanya di Arsip Pribadi akun Anda.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald900
                            )
                        }
                    }
                }
            }

            FourMadzhabUiState.CheckingQuota, FourMadzhabUiState.Generating -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Emerald50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp, color = Emerald700)
                            Column {
                                Text(
                                    if (aiState is FourMadzhabUiState.CheckingQuota) "Memeriksa kuota AI..."
                                    else "Menyusun jawaban & ibaroh...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Emerald900,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    orderedSelected.joinToString(" • ") { it.label },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald800
                                )
                            }
                        }
                    }
                }
            }

            is FourMadzhabUiState.QuotaExhausted -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Gold50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Gold700,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            is FourMadzhabUiState.Error -> {
                item {
                    val clipboard = LocalClipboardManager.current
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusDangerBg,
                        border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusDanger
                            )
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString(
                                            buildString {
                                                append(aiState.message)
                                                append("\n")
                                                append(com.example.bahtsul.ai.AppCheckDiagnostics.summaryLine())
                                            }
                                        )
                                    )
                                    onCopyFeedback("Detail error disalin.")
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("bahtsul_copy_error_btn")
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salin Detail Error")
                            }
                        }
                    }
                }
            }

            is FourMadzhabUiState.Success -> {
                item {
                    AnimatedVisibility(visible = true) {
                        FourMadzhabAnswerCards(
                            answer = aiState.answer,
                            onCopyFeedback = onCopyFeedback
                        )
                    }
                }
                if (matchedPdfKitab.isNotEmpty()) {
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "PDF Kitab Terkait di Pustaka",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = onOpenPustaka) {
                                        Text("Lihat Semua")
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    matchedPdfKitab.forEach { k ->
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
                                            Text(k.titleLatin.take(26))
                                        }
                                    }
                                }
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
fun FourMadzhabAnswerCards(
    answer: FourMadzhabAnswer,
    onCopyFeedback: (String) -> Unit = {}
) {
    val clipboard = LocalClipboardManager.current
    val displayed = remember(answer) { answer.selectedAnswers() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Summary + honest source badge
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (answer.isGroundedInVerifiedChunks) Emerald50 else Gold50,
            border = BorderStroke(1.dp, if (answer.isGroundedInVerifiedChunks) Emerald100 else Gold200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BahtsulBadge(
                        if (answer.isGroundedInVerifiedChunks) "Rujukan Terverifikasi" else "Ibaroh Referensi AI • Wajib Tashih",
                        if (answer.isGroundedInVerifiedChunks) Emerald700 else Gold700,
                        PureWhite
                    )
                    Text(answer.fanIlmu, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
                Text(
                    answer.problemSummary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                Text(
                    answer.sourceStatusNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (answer.isGroundedInVerifiedChunks) Emerald900 else Gold700
                )
            }
        }

        // Individual Madzhab Cards (only those selected by user)
        displayed.forEach { m ->
            val (bg, accent) = madzhabCardColors(m.mazhabCode)
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Text(
                                "Madzhab ${m.mazhabLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                        Text(
                            m.arabicLabel,
                            fontFamily = ArabicFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            color = accent
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            m.hukum,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    if (m.penjelasan.isNotBlank()) {
                        Text(
                            m.penjelasan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Bare-Arabic (gundul) Ibaroh Kitab blocks
                    if (m.ibarohList.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Ibaroh Kitab (${m.ibarohList.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            m.ibarohList.forEachIndexed { idx, ib ->
                                IbarohQuoteCard(
                                    quote = ib,
                                    accent = accent,
                                    testTag = "ibaroh_copy_${m.mazhabCode.lowercase()}_$idx",
                                    onCopy = {
                                        val copyText = buildString {
                                            append("[Madzhab ${m.mazhabLabel}]\n")
                                            if (ib.arabicText.isNotBlank()) append("${stripHarakat(ib.arabicText)}\n\n")
                                            if (ib.translationId.isNotBlank()) append("Terjemahan: ${ib.translationId}\n")
                                            if (ib.kitabSource.isNotBlank()) append("Sumber: ${ib.kitabSource}\n")
                                            append(
                                                if (ib.isVerified) "(Status: Rujukan Terverifikasi)"
                                                else "(Status: Ibaroh Referensi AI — Wajib Tashih)"
                                            )
                                        }
                                        clipboard.setText(AnnotatedString(copyText))
                                        onCopyFeedback("Ibaroh ${m.mazhabLabel} disalin.")
                                    }
                                )
                            }
                        }
                    }

                    if (m.referensi.isNotEmpty()) {
                        Text(
                            "Referensi Pendukung: " + m.referensi.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Comparison & deliberation notes
        val showComparison = displayed.size > 1 && answer.perbandingan.isNotBlank()
        if (showComparison || answer.poinMusyawarah.isNotBlank()) {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (showComparison) {
                        Text("Perbandingan & Titik Ikhtilaf", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Emerald900)
                        Text(answer.perbandingan, style = MaterialTheme.typography.bodySmall)
                    }
                    if (answer.poinMusyawarah.isNotBlank()) {
                        if (showComparison) HorizontalDivider()
                        Text("Catatan Tashih Mushohih", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Gold700)
                        Text(answer.poinMusyawarah, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (answer.modelUsed.isNotBlank()) {
                        Text(
                            "Model: ${answer.modelUsed} • Analisis Awal AI (Bukan Fatwa Resmi)",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IbarohQuoteCard(
    quote: IbarohQuote,
    accent: Color,
    testTag: String,
    onCopy: () -> Unit
) {
    val bareArabic = remember(quote.arabicText) { stripHarakat(quote.arabicText) }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SoftCream,
        border = BorderStroke(1.dp, OutlineStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier.weight(1f).padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BahtsulBadge(
                        if (quote.isVerified) "Terverifikasi" else "AI • Wajib Tashih",
                        if (quote.isVerified) StatusSuccessBg else Gold50,
                        if (quote.isVerified) StatusSuccess else Gold700
                    )
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag(testTag)
                    ) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = "Salin ibaroh",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (bareArabic.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = bareArabic,
                            fontFamily = ArabicFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            color = InkDark,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth().padding(end = 6.dp)
                        )
                    }
                }
                if (quote.translationId.isNotBlank()) {
                    Text(
                        text = "\"${quote.translationId}\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = InkDark,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
                if (quote.kitabSource.isNotBlank()) {
                    Text(
                        text = "Kitab: ${quote.kitabSource}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
        }
    }
}

private fun madzhabCardColors(code: String): Pair<Color, Color> = when (code) {
    MazhabOption.SYAFIYYAH.code -> Emerald50 to Emerald800
    MazhabOption.HANAFIYAH.code -> Gold50 to Gold700
    MazhabOption.MALIKIYAH.code -> StatusInfoBg to StatusInfo
    MazhabOption.HANABILAH.code -> SoftCream to InkDark
    else -> Emerald50 to Emerald800
}

@Composable
private fun FourMadzhabMajelis2D(
    isActive: Boolean,
    activeCodes: Set<String> = MazhabOption.fourMazhab.map { it.code }.toSet()
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(Brush.verticalGradient(listOf(Emerald950, Emerald900)))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isActive) "Majelis Aktif Membahas (${activeCodes.size} Madzhab)"
                else "Aula Majelis 4 Madzhab (Mode 2D Ringan)",
                style = MaterialTheme.typography.labelMedium,
                color = Gold200,
                fontWeight = FontWeight.Bold
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SeatBadge2D("Syafi'iyah", "الشافعية", Emerald600, MazhabOption.SYAFIYYAH.code in activeCodes, isActive)
                SeatBadge2D("Hanafiyah", "الحنفية", Gold500, MazhabOption.HANAFIYAH.code in activeCodes, isActive)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SeatBadge2D("Malikiyah", "المالكية", StatusInfo, MazhabOption.MALIKIYAH.code in activeCodes, isActive)
                SeatBadge2D("Hanabilah", "الحنابلة", Emerald100, MazhabOption.HANABILAH.code in activeCodes, isActive)
            }
            Text(
                "Centang madzhab di bawah untuk jawaban & ibaroh Arab gundul",
                style = MaterialTheme.typography.labelSmall,
                color = Emerald100,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SeatBadge2D(label: String, arab: String, accent: Color, selected: Boolean, active: Boolean) {
    val bgAlpha = when {
        selected && active -> 0.22f
        selected -> 0.14f
        else -> 0.04f
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = bgAlpha),
        border = BorderStroke(
            if (selected && active) 2.dp else 1.dp,
            if (selected) accent else accent.copy(alpha = 0.25f)
        ),
        modifier = Modifier.width(142.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                arab,
                fontFamily = ArabicFontFamily,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) PureWhite else PureWhite.copy(alpha = 0.35f)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else accent.copy(alpha = 0.35f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun buildFourMadzhab3dHtml(
    isActive: Boolean,
    activeCodes: Set<String> = MazhabOption.fourMazhab.map { it.code }.toSet()
): String {
    val pulseSpeed = if (isActive) "0.06" else "0.018"
    val centerLabel = if (activeCodes.size == 4) "AI 4M" else "AI ${activeCodes.size}M"
    val sy = MazhabOption.SYAFIYYAH.code in activeCodes
    val ha = MazhabOption.HANAFIYAH.code in activeCodes
    val ma = MazhabOption.MALIKIYAH.code in activeCodes
    val hb = MazhabOption.HANABILAH.code in activeCodes
    return """
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
<style>
  body { margin:0; background:#072A20; overflow:hidden; font-family:sans-serif; }
  canvas { width:100%; height:100%; display:block; }
  .hint { position:absolute; bottom:6px; left:0; right:0; text-align:center; font-size:11px; color:#D8E9DF; opacity:0.85; pointer-events:none; }
</style>
</head>
<body>
<canvas id="c"></canvas>
<div class="hint">Majelis 4 Madzhab 3D • Geser untuk memutar sudut ruang</div>
<script>
try {
  const c = document.getElementById('c');
  const ctx = c.getContext('2d');
  if (!ctx) throw new Error('NO_CTX');
  let W, H, angle = 0.55, drag = false, lastX = 0, t = 0;
  function resize(){ W = c.width = window.innerWidth * devicePixelRatio; H = c.height = window.innerHeight * devicePixelRatio; }
  resize(); window.addEventListener('resize', resize);
  c.addEventListener('touchstart', e => { drag = true; lastX = e.touches[0].clientX; });
  c.addEventListener('touchmove', e => { if(!drag) return; angle += (e.touches[0].clientX - lastX) * 0.01; lastX = e.touches[0].clientX; });
  c.addEventListener('touchend', () => drag = false);
  const seats = [
    { name: "Syafi'iyah", arab: "الشافعية", x: -1.45, z: -1.15, col: "#22C58B", sel: $sy },
    { name: "Hanafiyah", arab: "الحنفية", x: 1.45, z: -1.15, col: "#E5B95C", sel: $ha },
    { name: "Malikiyah", arab: "المالكية", x: -1.45, z: 1.15, col: "#60A5FA", sel: $ma },
    { name: "Hanabilah", arab: "الحنابلة", x: 1.45, z: 1.15, col: "#D1FAE5", sel: $hb }
  ];
  function proj(x, y, z) {
    const ca = Math.cos(angle), sa = Math.sin(angle);
    const rx = x * ca - z * sa;
    const rz = x * sa + z * ca + 5.1;
    const s = Math.min(W, H) * 0.96 / rz;
    return [W/2 + rx * s, H*0.52 - y * s, s, rz];
  }
  function draw() {
    t += $pulseSpeed;
    if (!drag) angle += 0.0022;
    const g = ctx.createLinearGradient(0, 0, 0, H);
    g.addColorStop(0, '#072A20'); g.addColorStop(1, '#0F4C3A');
    ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
    const fp = proj(0, -0.38, 0);
    ctx.beginPath(); ctx.ellipse(fp[0], fp[1], fp[2]*2.45, fp[2]*0.86, 0, 0, Math.PI*2);
    ctx.fillStyle = 'rgba(20,108,81,0.55)'; ctx.fill();
    ctx.strokeStyle = 'rgba(229,185,92,0.5)'; ctx.lineWidth = 2; ctx.stroke();
    const cp = proj(0, 0.06, 0);
    ctx.beginPath(); ctx.ellipse(cp[0], cp[1], cp[2]*0.62, cp[2]*0.24, 0, 0, Math.PI*2);
    ctx.fillStyle = '#E5B95C'; ctx.fill();
    ctx.fillStyle = '#072A20'; ctx.font = 'bold ' + Math.round(cp[2]*0.15) + 'px sans-serif';
    ctx.textAlign = 'center'; ctx.fillText('$centerLabel', cp[0], cp[1] + cp[2]*0.055);
    seats.map(s => ({...s, p: proj(s.x, s.sel ? Math.sin(t + s.x)*0.045 : -0.05, s.z)}))
      .sort((a,b) => b.p[3] - a.p[3])
      .forEach(s => {
        const [x, y, sc] = s.p;
        ctx.save();
        ctx.globalAlpha = s.sel ? 1.0 : 0.28;
        ctx.beginPath(); ctx.arc(x, y - sc*0.32, sc*0.26, 0, Math.PI*2);
        ctx.fillStyle = s.col; ctx.fill();
        ctx.beginPath(); ctx.roundRect(x - sc*0.42, y - sc*0.02, sc*0.84, sc*0.32, sc*0.08);
        ctx.fillStyle = 'rgba(7,42,32,0.92)'; ctx.fill();
        ctx.strokeStyle = s.col; ctx.lineWidth = s.sel ? 2.5 : 1.5; ctx.stroke();
        ctx.fillStyle = '#FFFFFF'; ctx.font = 'bold ' + Math.round(sc*0.14) + 'px sans-serif';
        ctx.fillText(s.name, x, y + sc*0.19);
        ctx.restore();
      });
    requestAnimationFrame(draw);
  }
  draw();
} catch(e) { console.log('WEBGL_UNSUPPORTED'); }
</script>
</body>
</html>
    """.trimIndent()
}
