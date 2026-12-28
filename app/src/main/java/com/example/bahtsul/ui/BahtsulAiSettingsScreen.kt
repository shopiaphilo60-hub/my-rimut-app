package com.example.bahtsul.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bahtsul.data.BahtsulAiSettings
import com.example.bahtsul.data.BahtsulAiUsageLog
import com.example.data.cloud.CloudUserProfile
import com.example.ui.theme.*

@Composable
fun BahtsulAiSettingsScreen(
    settings: BahtsulAiSettings,
    usageLogs: List<BahtsulAiUsageLog>,
    allUsers: List<CloudUserProfile>,
    canManageAi: Boolean,
    onSaveSettings: (BahtsulAiSettings) -> Unit,
    onToggleDualUstaz: (targetUid: String, enabled: Boolean) -> Unit
) {
    if (!canManageAi) {
        BahtsulAccessDeniedView(roleLabel = "Non-Super Admin")
        return
    }

    var globalLimit by remember(settings.dailyGlobalLimit) { mutableStateOf(settings.dailyGlobalLimit.toString()) }
    var userLimit by remember(settings.dailyPerUserLimit) { mutableStateOf(settings.dailyPerUserLimit.toString()) }
    var paidMode by remember(settings.paidModeEnabled) { mutableStateOf(settings.paidModeEnabled) }
    var showPaidConfirmDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pengaturan AI & Pengaman Biaya", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(12.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Provider: Firebase AI Logic (Zero API Key di APK/Frontend)\nModel Utama: ${settings.primaryModel}\nFallback Otomatis: ${settings.fallbackModel}\nData santri & keuangan tidak pernah dikirim ke AI.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald900,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    var tokenCheckBusy by remember { mutableStateOf(false) }
                    var tokenCheckResult by remember { mutableStateOf<String?>(null) }
                    var tokenCheckIsError by remember { mutableStateOf(false) }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (com.example.bahtsul.ai.AppCheckDiagnostics.isInstalled) StatusInfoBg else Gold50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Status App Check Perangkat",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (com.example.bahtsul.ai.AppCheckDiagnostics.isInstalled) StatusInfo else Gold700
                            )
                            Text(
                                com.example.bahtsul.ai.AppCheckDiagnostics.summaryLine(),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkDark
                            )
                            Text(
                                "Untuk APK Release GitHub Actions, pastikan SHA-1/SHA-256 keystore rilis & kunci reCAPTCHA Enterprise Android aktif di Firebase Console.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                            OutlinedButton(
                                onClick = {
                                    tokenCheckBusy = true
                                    tokenCheckResult = null
                                    tokenCheckIsError = false
                                    runCatching {
                                        com.google.firebase.appcheck.FirebaseAppCheck.getInstance()
                                            .getAppCheckToken(true)
                                            .addOnSuccessListener { result ->
                                                tokenCheckBusy = false
                                                tokenCheckIsError = false
                                                val prefix = result.token.take(8)
                                                val expiry = java.text.SimpleDateFormat(
                                                    "HH:mm:ss",
                                                    java.util.Locale.getDefault()
                                                ).format(java.util.Date(result.expireTimeMillis))
                                                tokenCheckResult = "Token valid didapat (awal=$prefix..., kedaluwarsa $expiry)."
                                            }
                                            .addOnFailureListener { err ->
                                                tokenCheckBusy = false
                                                tokenCheckIsError = true
                                                tokenCheckResult = "Gagal ambil token: ${err.localizedMessage ?: err.javaClass.simpleName}"
                                            }
                                    }.onFailure { err ->
                                        tokenCheckBusy = false
                                        tokenCheckIsError = true
                                        tokenCheckResult = "Gagal panggil App Check: ${err.localizedMessage ?: err.javaClass.simpleName}"
                                    }
                                },
                                enabled = !tokenCheckBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("test_app_check_token_button")
                            ) {
                                if (tokenCheckBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Menguji Token App Check...")
                                } else {
                                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tes Token App Check Asli")
                                }
                            }
                            tokenCheckResult?.let { msg ->
                                Text(
                                    msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (tokenCheckIsError) MaterialTheme.colorScheme.error else Emerald800
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = globalLimit,
                        onValueChange = { globalLimit = it.filter { c -> c.isDigit() } },
                        label = { Text("Kuota Harian Global") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userLimit,
                        onValueChange = { userLimit = it.filter { c -> c.isDigit() } },
                        label = { Text("Kuota Harian Per Pengguna") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Izinkan Mode Berbayar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Bawaan MATI. Tidak pernah auto-billing tanpa persetujuan Super Admin.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = paidMode,
                            onCheckedChange = { checked ->
                                if (checked) showPaidConfirmDialog = true
                                else paidMode = false
                            }
                        )
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    dailyGlobalLimit = globalLimit.toIntOrNull()?.coerceIn(0, 100000) ?: 100,
                                    dailyPerUserLimit = userLimit.toIntOrNull()?.coerceIn(0, 1000) ?: 15,
                                    paidModeEnabled = paidMode,
                                    paidApprovalNote = if (paidMode) "Diaktifkan eksplisit oleh Super Admin" else "Mode gratis aktif (tanpa fallback berbayar)."
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan Pengaturan Kuota & AI")
                    }
                }
            }
        }

        // Dual role Ustaz assignment (for Wali Santri who is also Ustaz)
        if (allUsers.isNotEmpty()) {
            item { Text("Hak Akses Ganda (Wali Santri / Jama'ah yang juga Ustaz)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
            items(allUsers.filter { it.roleCode in listOf("WALI_SANTRI", "JAMAAH") && it.status == "APPROVED" }.take(20), key = { it.uid }) { u ->
                OutlinedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.fullName.ifBlank { u.email }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${u.roleCode} • isAlsoUstaz=${u.isAlsoUstaz}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = u.isAlsoUstaz,
                            onCheckedChange = { onToggleDualUstaz(u.uid, it) }
                        )
                    }
                }
            }
        }

        item { Text("Log Penggunaan AI Terbaru (${usageLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
        items(usageLogs.take(20), key = { it.id }) { log ->
            Surface(shape = RoundedCornerShape(10.dp), color = SoftCream, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("${log.mode} • ${log.userName} (${log.userRole})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkDark)
                    Text("Model: ${log.modelUsed} • Sumber: ${log.retrievedChunks} • Status: ${log.status} • ${log.createdAtLabel}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showPaidConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showPaidConfirmDialog = false },
            title = { Text("Konfirmasi Biaya Mode Berbayar") },
            text = {
                Text(
                    "Mengaktifkan mode berbayar dapat menimbulkan tagihan API pada proyek Firebase/Google Cloud Anda sesuai pemakaian (Blaze plan). Pastikan Anda telah meninjau batas kuota harian. Lanjutkan?",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(onClick = {
                    paidMode = true
                    showPaidConfirmDialog = false
                }) { Text("Ya, Saya Setuju") }
            },
            dismissButton = {
                TextButton(onClick = { showPaidConfirmDialog = false }) { Text("Tetap Mode Gratis") }
            }
        )
    }
}
