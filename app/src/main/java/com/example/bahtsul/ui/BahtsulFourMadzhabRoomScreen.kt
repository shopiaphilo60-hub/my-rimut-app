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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.bahtsul.data.*
import com.example.ui.theme.*

/**
 * Combined 3D/2D 4-Madzhab Majelis Hall + direct Question Form.
 * Asking any question queries Firebase AI Logic and immediately displays
 * structured answers from Syafi'iyah, Hanafiyah, Malikiyah, and Hanabilah
 * with book references, automatically saved to the user's private archive.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BahtsulFourMadzhabRoomScreen(
    kitabList: List<KitabEntry>,
    roomViewMode: RoomViewMode,
    aiState: FourMadzhabUiState,
    initialQuestion: String = "",
    onChangeMode: (RoomViewMode) -> Unit,
    onAskQuestion: (String) -> Unit,
    onResetState: () -> Unit,
    onOpenPustaka: () -> Unit
) {
    val context = LocalContext.current
    var question by remember(initialQuestion) { mutableStateOf(initialQuestion) }
    var webGlFailed by remember { mutableStateOf(false) }
    val effectiveMode = if (webGlFailed) RoomViewMode.FALLBACK_2D else roomViewMode

    val activeHighlight = aiState is FourMadzhabUiState.Generating || aiState is FourMadzhabUiState.Success

    val matchedPdfKitab = remember(aiState, kitabList) {
        if (aiState !is FourMadzhabUiState.Success) emptyList()
        else {
            val allRefs = aiState.answer.allFour()
                .flatMap { it.referensi }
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
                    val html = remember(activeHighlight) { buildFourMadzhab3dHtml(activeHighlight) }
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
                    FourMadzhabMajelis2D(isActive = activeHighlight)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onAskQuestion(question) },
                            enabled = question.trim().length >= 5 &&
                                aiState !is FourMadzhabUiState.CheckingQuota &&
                                aiState !is FourMadzhabUiState.Generating,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bahtsul_4m_submit_btn")
                        ) {
                            Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ajukan ke 4 Madzhab")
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
                                    else "Menyusun jawaban 4 madzhab...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Emerald900,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Syafi'iyah • Hanafiyah • Malikiyah • Hanabilah",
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
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusDangerBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusDanger,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            is FourMadzhabUiState.Success -> {
                item {
                    AnimatedVisibility(visible = true) {
                        FourMadzhabAnswerCards(answer = aiState.answer)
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
fun FourMadzhabAnswerCards(answer: FourMadzhabAnswer) {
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
                        if (answer.isGroundedInVerifiedChunks) "Rujukan Terverifikasi" else "Rujukan Umum AI",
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

        // 4 Individual Madzhab Cards
        answer.allFour().forEach { m ->
            val (bg, accent) = madzhabCardColors(m.mazhabCode)
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    if (m.referensi.isNotEmpty()) {
                        Text(
                            "Referensi: " + m.referensi.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Comparison & deliberation notes
        if (answer.perbandingan.isNotBlank() || answer.poinMusyawarah.isNotBlank()) {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (answer.perbandingan.isNotBlank()) {
                        Text("Perbandingan & Titik Ikhtilaf", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Emerald900)
                        Text(answer.perbandingan, style = MaterialTheme.typography.bodySmall)
                    }
                    if (answer.poinMusyawarah.isNotBlank()) {
                        HorizontalDivider()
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

private fun madzhabCardColors(code: String): Pair<Color, Color> = when (code) {
    MazhabOption.SYAFIYYAH.code -> Emerald50 to Emerald800
    MazhabOption.HANAFIYAH.code -> Gold50 to Gold700
    MazhabOption.MALIKIYAH.code -> StatusInfoBg to StatusInfo
    MazhabOption.HANABILAH.code -> SoftCream to InkDark
    else -> Emerald50 to Emerald800
}

@Composable
private fun FourMadzhabMajelis2D(isActive: Boolean) {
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
                if (isActive) "Majelis 4 Madzhab Aktif Membahas" else "Aula Majelis 4 Madzhab (Mode 2D Ringan)",
                style = MaterialTheme.typography.labelMedium,
                color = Gold200,
                fontWeight = FontWeight.Bold
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SeatBadge2D("Syafi'iyah", "الشافعية", Emerald600, isActive)
                SeatBadge2D("Hanafiyah", "الحنفية", Gold500, isActive)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SeatBadge2D("Malikiyah", "المالكية", StatusInfo, isActive)
                SeatBadge2D("Hanabilah", "الحنابلة", Emerald100, isActive)
            }
            Text(
                "Ajukan pertanyaan di formulir bawah untuk jawaban langsung 4 madzhab",
                style = MaterialTheme.typography.labelSmall,
                color = Emerald100,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SeatBadge2D(label: String, arab: String, accent: Color, active: Boolean) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = if (active) 0.18f else 0.1f),
        border = BorderStroke(if (active) 1.5.dp else 1.dp, accent),
        modifier = Modifier.width(142.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(arab, fontFamily = ArabicFontFamily, style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

private fun buildFourMadzhab3dHtml(isActive: Boolean): String {
    val pulseSpeed = if (isActive) "0.06" else "0.018"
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
    { name: "Syafi'iyah", arab: "الشافعية", x: -1.1, z: -0.9, col: "#22C58B" },
    { name: "Hanafiyah", arab: "الحنفية", x: 1.1, z: -0.9, col: "#E5B95C" },
    { name: "Malikiyah", arab: "المالكية", x: -1.1, z: 0.9, col: "#60A5FA" },
    { name: "Hanabilah", arab: "الحنابلة", x: 1.1, z: 0.9, col: "#D1FAE5" }
  ];
  function proj(x, y, z) {
    const ca = Math.cos(angle), sa = Math.sin(angle);
    const rx = x * ca - z * sa;
    const rz = x * sa + z * ca + 4.3;
    const s = Math.min(W, H) * 0.95 / rz;
    return [W/2 + rx * s, H*0.54 - y * s, s, rz];
  }
  function draw() {
    t += $pulseSpeed;
    if (!drag) angle += 0.0025;
    const g = ctx.createLinearGradient(0, 0, 0, H);
    g.addColorStop(0, '#072A20'); g.addColorStop(1, '#0F4C3A');
    ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
    // Floor rug ellipse
    const fp = proj(0, -0.35, 0);
    ctx.beginPath(); ctx.ellipse(fp[0], fp[1], fp[2]*2.05, fp[2]*0.78, 0, 0, Math.PI*2);
    ctx.fillStyle = 'rgba(20,108,81,0.55)'; ctx.fill();
    ctx.strokeStyle = 'rgba(229,185,92,0.5)'; ctx.lineWidth = 2; ctx.stroke();
    // Central podium
    const cp = proj(0, 0.05, 0);
    ctx.beginPath(); ctx.ellipse(cp[0], cp[1], cp[2]*0.65, cp[2]*0.26, 0, 0, Math.PI*2);
    ctx.fillStyle = '#E5B95C'; ctx.fill();
    ctx.fillStyle = '#072A20'; ctx.font = 'bold ' + Math.round(cp[2]*0.16) + 'px sans-serif';
    ctx.textAlign = 'center'; ctx.fillText('AI 4M', cp[0], cp[1] + cp[2]*0.06);
    // Depth-sorted seats
    seats.map(s => ({...s, p: proj(s.x, Math.sin(t + s.x)*0.05, s.z)}))
      .sort((a,b) => b.p[3] - a.p[3])
      .forEach(s => {
        const [x, y, sc] = s.p;
        ctx.beginPath(); ctx.arc(x, y - sc*0.32, sc*0.26, 0, Math.PI*2);
        ctx.fillStyle = s.col; ctx.fill();
        ctx.beginPath(); ctx.roundRect(x - sc*0.42, y - sc*0.02, sc*0.84, sc*0.32, sc*0.08);
        ctx.fillStyle = 'rgba(7,42,32,0.92)'; ctx.fill();
        ctx.strokeStyle = s.col; ctx.lineWidth = 2; ctx.stroke();
        ctx.fillStyle = '#FFFFFF'; ctx.font = 'bold ' + Math.round(sc*0.14) + 'px sans-serif';
        ctx.fillText(s.name, x, y + sc*0.19);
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
