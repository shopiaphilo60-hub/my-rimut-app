package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.cloud.CloudWorkspaceConfig
import com.example.data.cloud.GoogleWorkspaceSyncService
import com.example.data.model.RoleAccess
import com.example.data.model.UserRole
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun WorkspaceIntegrationCard(vm: MainViewModel) {
    val context = LocalContext.current
    val role by vm.currentRole.collectAsStateWithLifecycle()
    if (!RoleAccess.canManageUsers(role)) return

    val config by vm.workspaceConfig.collectAsStateWithLifecycle()
    val isSyncing by vm.isSyncingWorkspace.collectAsStateWithLifecycle()
    val dispatchLogs by vm.dispatchLogs.collectAsStateWithLifecycle()

    var webAppUrl by remember(config.webAppUrl) { mutableStateOf(config.webAppUrl) }
    var syncToken by remember(config.syncToken) { mutableStateOf(config.syncToken) }
    var showToken by remember { mutableStateOf(false) }
    var autoSheets by remember(config.autoSyncSheets) { mutableStateOf(config.autoSyncSheets) }
    var emailTx by remember(config.emailTransaksiEnabled) { mutableStateOf(config.emailTransaksiEnabled) }
    var emailWali by remember(config.emailPerkembanganWaliEnabled) { mutableStateOf(config.emailPerkembanganWaliEnabled) }
    var emailUstaz by remember(config.emailAktivitasUstazEnabled) { mutableStateOf(config.emailAktivitasUstazEnabled) }
    var emailKomunitas by remember(config.emailKomunitasEnabled) { mutableStateOf(config.emailKomunitasEnabled) }
    var confirmPurgeDemo by remember { mutableStateOf(false) }
    var confirmArchiveLogs by remember { mutableStateOf(false) }

    ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.TableView, contentDescription = "Integrasi Google Sheets", tint = Emerald800)
                    Text("Google Sheets & Gmail Otomatis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                val isReady = GoogleWorkspaceSyncService.isValidWebAppUrl(config.webAppUrl)
                StatusPill(
                    if (isReady) "Terhubung" else "Belum Diatur",
                    if (isReady) StatusSuccessBg else StatusWarningBg,
                    if (isReady) StatusSuccess else StatusWarning
                )
            }
            Text(
                "Simpan data induk & ringkasan aktif di cloud agar kuota akun Admin/Super Admin tetap aman; aktivitas detail Ustaz, Wali Santri, Alumni, dan Jama'ah langsung dikirim real-time ke Gmail terkait & tab ArsipAktivitas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("MY RIMUT Code.gs", GoogleWorkspaceSyncService.APPS_SCRIPT_TEMPLATE))
                    vm.showMessage("Skrip Code.gs disalin! Tempel ke Spreadsheet -> Ekstensi -> Apps Script.")
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("copy_apps_script_btn")
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Salin Templat Skrip Apps Script (Code.gs)")
            }

            OutlinedTextField(
                value = webAppUrl,
                onValueChange = { webAppUrl = it },
                label = { Text("URL Web App Google Apps Script") },
                placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("workspace_webapp_url_input")
            )
            OutlinedTextField(
                value = syncToken,
                onValueChange = { syncToken = it },
                label = { Text("Token Rahasia Sinkron (Opsional)") },
                singleLine = true,
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(if (showToken) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = "Tampilkan token")
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("workspace_sync_token_input")
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Auto-Push Perubahan ke Sheets", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Switch(checked = autoSheets, onCheckedChange = { autoSheets = it })
            }
            Text("Kategori Email Real-Time ke Gmail Terkait:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            ToggleLine("Transaksi, Zakat, Shodaqoh & Verifikasi", emailTx) { emailTx = it }
            ToggleLine("Absensi, Izin, Hafalan & Nilai ke Wali", emailWali) { emailWali = it }
            ToggleLine("Salinan Input Kelas ke Gmail Ustaz", emailUstaz) { emailUstaz = it }
            ToggleLine("Daftar, Profil & Pengumuman Komunitas", emailKomunitas) { emailKomunitas = it }

            Button(
                onClick = {
                    vm.saveWorkspaceConfig(
                        CloudWorkspaceConfig(
                            webAppUrl = webAppUrl.trim(),
                            syncToken = syncToken.trim(),
                            autoSyncSheets = autoSheets,
                            emailTransaksiEnabled = emailTx,
                            emailPerkembanganWaliEnabled = emailWali,
                            emailAktivitasUstazEnabled = emailUstaz,
                            emailKomunitasEnabled = emailKomunitas,
                            lastPushLabel = config.lastPushLabel,
                            lastPullLabel = config.lastPullLabel
                        )
                    )
                },
                enabled = !isSyncing,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_workspace_config_btn")
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Simpan Pengaturan Integrasi")
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { vm.testWorkspaceConnectionAndEmail() },
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("test_workspace_btn")
                ) {
                    Text("Uji Koneksi & Gmail", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { vm.pullAllDirectoriesFromSheets() },
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pull_sheets_btn")
                ) {
                    Text("Tarik Ulang Sheets", maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = { vm.pushAllDirectoriesToSheets() },
                enabled = !isSyncing,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("push_all_sheets_btn")
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Dorong Semua Data (6 Tab + Keuangan) ke Sheets")
            }

            Text(
                "Push terakhir: ${config.lastPushLabel.ifBlank { "Belum pernah" }}  •  Pull terakhir: ${config.lastPullLabel.ifBlank { "Belum pernah" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (dispatchLogs.isNotEmpty()) {
                HorizontalDivider()
                Text("Riwayat Kirim Ringkas (${dispatchLogs.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                dispatchLogs.take(4).forEach { log ->
                    val (bg, fg) = when (log.status) {
                        "Terkirim" -> StatusSuccessBg to StatusSuccess
                        "Gagal" -> StatusDangerBg to StatusDanger
                        else -> StatusWarningBg to StatusWarning
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${log.kind.label}: ${log.targetLabel}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(log.summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        StatusPill(log.status, bg, fg)
                    }
                }
            }

            HorizontalDivider()
            Text("Keamanan & Pembersihan Penyimpanan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { confirmPurgeDemo = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("purge_demo_cache_btn")
                ) {
                    Text("Bersihkan Cache", maxLines = 1)
                }
                if (role == UserRole.SUPER_ADMIN) {
                    OutlinedButton(
                        onClick = { confirmArchiveLogs = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("archive_old_logs_btn")
                    ) {
                        Text("Arsipkan Log", maxLines = 1)
                    }
                }
            }
        }
    }

    if (confirmPurgeDemo) {
        AlertDialog(
            onDismissRequest = { confirmPurgeDemo = false },
            title = { Text("Bersihkan Cache Lokal?") },
            text = { Text("Seluruh cache demo lokal akan dihapus agar perangkat hanya menampilkan data nyata hasil sinkronisasi online Firestore.") },
            confirmButton = {
                Button(onClick = {
                    confirmPurgeDemo = false
                    vm.purgeLocalDemoCache()
                }) { Text("Bersihkan") }
            },
            dismissButton = { TextButton(onClick = { confirmPurgeDemo = false }) { Text("Batal") } }
        )
    }

    if (confirmArchiveLogs) {
        AlertDialog(
            onDismissRequest = { confirmArchiveLogs = false },
            title = { Text("Arsipkan & Bersihkan Log Audit?") },
            text = { Text("Log audit cloud lama akan dikirim ke tab ArsipAktivitas di Google Sheets lalu dibersihkan dari Firestore agar penyimpanan akun Super Admin tetap ringan.") },
            confirmButton = {
                Button(onClick = {
                    confirmArchiveLogs = false
                    vm.archiveAndPruneOldAuditLogs()
                }) { Text("Arsipkan Sekarang") }
            },
            dismissButton = { TextButton(onClick = { confirmArchiveLogs = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ToggleLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
