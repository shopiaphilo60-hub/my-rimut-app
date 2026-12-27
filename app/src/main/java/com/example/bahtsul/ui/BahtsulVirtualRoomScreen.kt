package com.example.bahtsul.ui

import android.annotation.SuppressLint
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.bahtsul.data.*
import com.example.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Interactive 3D Pesantren Majelis Hall rendered via self-contained WebGL/Canvas inside WebView
 * (zero external CDN needed, works offline) with a native Jetpack Compose 2D Fallback toggle.
 * Avatars explicitly represent HUMAN participants (never AI ulama).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BahtsulVirtualRoomScreen(
    sessions: List<BahtsulSession>,
    activeSessionId: String,
    problems: List<BahtsulProblem>,
    discussions: List<BahtsulMessage>,
    roomViewMode: RoomViewMode,
    canCreateSession: Boolean,
    onChangeMode: (RoomViewMode) -> Unit,
    onSelectSession: (String) -> Unit,
    onCreateSession: (title: String, problem: BahtsulProblem?, mazhab: String) -> Unit,
    onJoinOrSpeak: (BahtsulSession, seatRole: String, requestSpeaker: Boolean) -> Unit,
    onPostRoomMessage: (session: BahtsulSession, content: String) -> Unit
) {
    val activeSession = sessions.firstOrNull { it.id == activeSessionId } ?: sessions.firstOrNull()
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("Peserta") }
    var roomMessage by remember { mutableStateOf("") }
    var webGlFailed by remember { mutableStateOf(false) }

    val effectiveMode = if (webGlFailed) RoomViewMode.FALLBACK_2D else roomViewMode

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ruang Musyawarah Virtual 3D", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Avatar merepresentasikan peserta manusia (bukan AI ulama)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = effectiveMode == RoomViewMode.VIRTUAL_3D,
                        onClick = {
                            webGlFailed = false
                            onChangeMode(RoomViewMode.VIRTUAL_3D)
                        },
                        label = { Text("3D") },
                        modifier = Modifier.testTag("bahtsul_room_mode_3d")
                    )
                    FilterChip(
                        selected = effectiveMode == RoomViewMode.FALLBACK_2D,
                        onClick = { onChangeMode(RoomViewMode.FALLBACK_2D) },
                        label = { Text("2D") },
                        modifier = Modifier.testTag("bahtsul_room_mode_2d")
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sessions.forEach { s ->
                    FilterChip(
                        selected = activeSession?.id == s.id,
                        onClick = { onSelectSession(s.id) },
                        label = { Text(s.title) }
                    )
                }
                if (canCreateSession) {
                    AssistChip(
                        onClick = { showCreateDialog = true },
                        label = { Text("+ Sesi Baru") },
                        leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        if (activeSession == null) {
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.ViewInAr, contentDescription = null, tint = Emerald700, modifier = Modifier.size(40.dp))
                        Text("Belum Ada Sesi Musyawarah Aktif", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (canCreateSession) "Tekan tombol + Sesi Baru untuk membuka aula musyawarah pesantren 3D/2D."
                            else "Menunggu Ustaz, Admin Terpadu, atau Pimpinan membuka sesi musyawarah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        if (effectiveMode == RoomViewMode.VIRTUAL_3D) {
                            val seatsJson = remember(activeSession.participantSeats, activeSession.activeSpeakerUid) {
                                val arr = JSONArray()
                                activeSession.participantSeats.forEach { m ->
                                    arr.put(
                                        JSONObject().apply {
                                            put("uid", m["uid"].orEmpty())
                                            put("name", m["name"].orEmpty())
                                            put("role", m["role"].orEmpty())
                                            put("seat", m["seat"].orEmpty())
                                            put("speaking", m["uid"] == activeSession.activeSpeakerUid)
                                        }
                                    )
                                }
                                arr.toString()
                            }
                            val html = remember(seatsJson, activeSession.title) {
                                buildMajelis3dHtml(activeSession.title, seatsJson)
                            }
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        webChromeClient = object : WebChromeClient() {
                                            override fun onConsoleMessage(msg: ConsoleMessage?): Boolean {
                                                if (msg?.message()?.contains("CANVAS_FALLBACK") == true) {
                                                    webGlFailed = true
                                                }
                                                return true
                                            }
                                        }
                                        loadDataWithBaseURL("https://localhost/", html, "text/html", "UTF-8", null)
                                    }
                                },
                                update = { webView ->
                                    webView.loadDataWithBaseURL("https://localhost/", html, "text/html", "UTF-8", null)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp)
                                    .testTag("bahtsul_3d_webview")
                            )
                        } else {
                            Majelis2dFallbackHall(activeSession)
                        }

                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(activeSession.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                BahtsulBadge(MazhabOption.fromCode(activeSession.mazhab).label, Emerald50, Emerald800)
                            }
                            if (activeSession.activeSpeakerName.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = Gold50, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.Mic, contentDescription = null, tint = Gold700, modifier = Modifier.size(16.dp))
                                        Text("Pembicara Aktif: ${activeSession.activeSpeakerName}", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Pimpinan", "Moderator", "Mushohih", "Perumus", "Peserta").forEach { r ->
                                    FilterChip(selected = selectedRole == r, onClick = { selectedRole = r }, label = { Text(r) })
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onJoinOrSpeak(activeSession, selectedRole, false) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Ambil Kursi") }
                                Button(
                                    onClick = { onJoinOrSpeak(activeSession, selectedRole, true) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Bicara")
                                }
                            }
                        }
                    }
                }
            }

            // Room live discussion panel
            val sessionMsgs = discussions.filter { it.sessionId == activeSession.id }
            item {
                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Diskusi Langsung Sesi (${sessionMsgs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = roomMessage,
                                onValueChange = { roomMessage = it },
                                label = { Text("Tulis catatan / pendapat...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (roomMessage.isNotBlank()) {
                                        onPostRoomMessage(activeSession, roomMessage)
                                        roomMessage = ""
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) { Text("Kirim") }
                        }
                        sessionMsgs.take(10).forEach { msg ->
                            Surface(shape = RoundedCornerShape(10.dp), color = SoftCream, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${msg.authorName} • ${msg.authorRole}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Emerald900)
                                    Text(msg.content, style = MaterialTheme.typography.bodySmall, color = InkDark)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var mazhab by remember { mutableStateOf(MazhabOption.SYAFIYYAH) }
        var chosenProblem by remember { mutableStateOf(problems.firstOrNull()) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buka Sesi Majelis 3D/2D") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Nama Sesi *") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MazhabOption.fourMazhab.forEach { m ->
                            FilterChip(selected = mazhab == m, onClick = { mazhab = m }, label = { Text(m.label) })
                        }
                    }
                    if (problems.isNotEmpty()) {
                        Text("Masalah terkait: ${chosenProblem?.title ?: "-"}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateSession(title, chosenProblem, mazhab.code)
                        showCreateDialog = false
                    }
                }) { Text("Buka Sesi") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun Majelis2dFallbackHall(session: BahtsulSession) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Emerald950)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BahtsulBadge("Tampilan 2D Ringan • Aula Majelis Pesantren", Gold500.copy(alpha = 0.25f), Gold200)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Emerald800,
            border = BorderStroke(1.dp, Gold500),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Meja Utama Mushohih / Pimpinan / Moderator",
                color = PureWhite,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(10.dp)
            )
        }
        val seats = session.participantSeats
        if (seats.isEmpty()) {
            Text("Belum ada peserta duduk di majelis.", color = Emerald100, style = MaterialTheme.typography.bodySmall)
        } else {
            val rows = seats.chunked(3)
            rows.forEach { r ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    r.forEach { m ->
                        val isSpeaking = m["uid"] == session.activeSpeakerUid
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSpeaking) Gold500.copy(alpha = 0.28f) else Emerald900,
                            border = BorderStroke(1.dp, if (isSpeaking) Gold200 else Emerald700),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (isSpeaking) Gold500 else Emerald600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        m["name"].orEmpty().take(1).uppercase().ifBlank { "?" },
                                        color = Emerald950,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(m["name"].orEmpty(), color = PureWhite, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                Text(m["role"].orEmpty(), color = Gold200, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                    repeat(3 - r.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/**
 * Self-contained interactive isometric 3D-projected majelis hall (HTML5 Canvas).
 * Runs smoothly offline inside Android WebView with drag-to-orbit camera,
 * pesantren emerald carpet, wooden majelis tables, role-colored seats,
 * human avatars, and glowing active speaker ring.
 */
private fun buildMajelis3dHtml(roomTitle: String, seatsJson: String): String {
    val safeTitle = roomTitle.replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    return """
<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width,initial-scale=1.0,user-scalable=no" />
<style>
  html, body { margin:0; padding:0; width:100%; height:100%; background:#062C20; overflow:hidden; font-family:sans-serif; }
  canvas { display:block; width:100%; height:100%; touch-action:none; }
  .hud { position:fixed; top:8px; left:10px; right:10px; display:flex; justify-content:space-between; pointer-events:none; }
  .pill { background:rgba(6,44,32,0.78); border:1px solid rgba(212,175,55,0.55); color:#F0DF9E; font-size:11px; padding:4px 10px; border-radius:999px; }
</style>
</head>
<body>
<div class="hud">
  <span class="pill">Aula 3D: $safeTitle</span>
  <span class="pill">Geser untuk putar kamera</span>
</div>
<canvas id="c"></canvas>
<script>
try {
  const seats = $seatsJson;
  const c = document.getElementById('c');
  const ctx = c.getContext('2d');
  let yaw = 0.52, pitch = 0.55, dragging = false, lastX = 0, t = 0;

  function resize() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    c.width = window.innerWidth * dpr;
    c.height = window.innerHeight * dpr;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  window.addEventListener('resize', resize);
  resize();

  c.addEventListener('pointerdown', e => { dragging = true; lastX = e.clientX; });
  window.addEventListener('pointerup', () => { dragging = false; });
  window.addEventListener('pointermove', e => {
    if (!dragging) return;
    yaw += (e.clientX - lastX) * 0.01;
    lastX = e.clientX;
  });

  function proj(x, y, z) {
    const cy = Math.cos(yaw), sy = Math.sin(yaw);
    const rx = x * cy - z * sy;
    const rz = x * sy + z * cy;
    const cp = Math.cos(pitch), sp = Math.sin(pitch);
    const ry = y * cp - rz * sp;
    const tz = y * sp + rz * cp + 11;
    const f = Math.min(window.innerWidth, window.innerHeight) * 0.95;
    const s = f / Math.max(tz, 2);
    return { x: window.innerWidth / 2 + rx * s, y: window.innerHeight / 2 + 22 - ry * s, s, z: tz };
  }

  function poly(pts, fill, stroke) {
    ctx.beginPath();
    pts.forEach((p, i) => i ? ctx.lineTo(p.x, p.y) : ctx.moveTo(p.x, p.y));
    ctx.closePath();
    ctx.fillStyle = fill;
    ctx.fill();
    if (stroke) { ctx.strokeStyle = stroke; ctx.lineWidth = 1; ctx.stroke(); }
  }

  function drawBox(cx, cy, cz, w, h, d, topCol, sideCol, edgeCol) {
    const hw = w/2, hh = h/2, hd = d/2;
    const p = [
      proj(cx-hw, cy-hh, cz-hd), proj(cx+hw, cy-hh, cz-hd),
      proj(cx+hw, cy-hh, cz+hd), proj(cx-hw, cy-hh, cz+hd),
      proj(cx-hw, cy+hh, cz-hd), proj(cx+hw, cy+hh, cz-hd),
      proj(cx+hw, cy+hh, cz+hd), proj(cx-hw, cy+hh, cz+hd)
    ];
    poly([p[0], p[1], p[5], p[4]], sideCol, edgeCol);
    poly([p[1], p[2], p[6], p[5]], sideCol, edgeCol);
    poly([p[2], p[3], p[7], p[6]], sideCol, edgeCol);
    poly([p[3], p[0], p[4], p[7]], sideCol, edgeCol);
    poly([p[4], p[5], p[6], p[7]], topCol, edgeCol);
  }

  function render() {
    t += 0.04;
    if (!dragging) yaw += 0.0022;
    const w = window.innerWidth, h = window.innerHeight;
    const grad = ctx.createLinearGradient(0, 0, 0, h);
    grad.addColorStop(0, '#0B4F3A');
    grad.addColorStop(1, '#051F16');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    // Emerald majelis carpet floor
    const fPts = [proj(-4.6, 0, -3.8), proj(4.6, 0, -3.8), proj(4.6, 0, 3.8), proj(-4.6, 0, 3.8)];
    poly(fPts, '#0E5D43', '#D4AF37');
    const innerPts = [proj(-3.8, 0.01, -3.0), proj(3.8, 0.01, -3.0), proj(3.8, 0.01, 3.0), proj(-3.8, 0.01, 3.0)];
    poly(innerPts, '#146C51', 'rgba(240,223,158,0.4)');

    // Main pesantren wooden majelis table
    drawBox(0, 0.35, -1.6, 4.2, 0.7, 1.0, '#7D542B', '#5C3B1C', '#3F2711');
    drawBox(-2.8, 0.25, 0.6, 0.9, 0.5, 2.8, '#7D542B', '#5C3B1C', '#3F2711');
    drawBox(2.8, 0.25, 0.6, 0.9, 0.5, 2.8, '#7D542B', '#5C3B1C', '#3F2711');

    // Compute seat positions (human participants)
    const placed = seats.map((s, idx) => {
      let x = 0, z = 0;
      if (idx < 3) { x = (idx - 1) * 1.4; z = -2.45; }
      else if (idx % 2 === 1) { x = -3.6; z = -0.3 + Math.floor((idx - 3) / 2) * 0.95; }
      else { x = 3.6; z = -0.3 + Math.floor((idx - 4) / 2) * 0.95; }
      const p = proj(x, 0.9, z);
      return { ...s, x, z, p };
    }).sort((a, b) => b.p.z - a.p.z);

    placed.forEach(a => {
      const base = proj(a.x, 0.02, a.z);
      if (a.speaking) {
        const pulse = 1 + Math.sin(t * 2.5) * 0.14;
        ctx.beginPath();
        ctx.ellipse(base.x, base.y, 18 * pulse, 9 * pulse, 0, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(212,175,55,0.38)';
        ctx.fill();
        ctx.strokeStyle = '#F0DF9E';
        ctx.lineWidth = 1.6;
        ctx.stroke();
      }
      const col = a.role === 'Pimpinan' ? '#D4AF37' : a.role === 'Mushohih' ? '#2F5597' : a.role === 'Moderator' ? '#1E6E78' : '#1B8463';
      drawBox(a.x, 0.52, a.z, 0.42, 0.72, 0.34, col, col, '#062C20');
      const head = proj(a.x, 1.05, a.z);
      ctx.beginPath();
      ctx.arc(head.x, head.y, Math.max(6, head.s * 0.22), 0, Math.PI * 2);
      ctx.fillStyle = '#F5D6B8';
      ctx.fill();
      ctx.strokeStyle = a.speaking ? '#F0DF9E' : '#062C20';
      ctx.stroke();
      // Name label (human user)
      ctx.font = 'bold 10px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillStyle = a.speaking ? '#F0DF9E' : '#FFFFFF';
      ctx.fillText((a.name || 'Peserta').slice(0, 12), head.x, head.y - 12);
    });

    requestAnimationFrame(render);
  }
  render();
} catch (err) {
  console.error('CANVAS_FALLBACK', err);
}
</script>
</body>
</html>
""".trimIndent()
}
