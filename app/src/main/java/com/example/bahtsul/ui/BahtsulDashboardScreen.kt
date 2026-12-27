package com.example.bahtsul.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bahtsul.data.*
import com.example.ui.theme.*

@Composable
fun BahtsulDashboardScreen(
    effectiveRoleLabel: String,
    kitabList: List<KitabEntry>,
    chunks: List<KitabChunk>,
    problems: List<BahtsulProblem>,
    sessions: List<BahtsulSession>,
    decisions: List<BahtsulDecision>,
    aiSettings: BahtsulAiSettings,
    canManageAi: Boolean,
    onSelectMenu: (BahtsulMenu) -> Unit
) {
    val metadataOnly = kitabList.count { it.sourceStatus == KitabSourceStatus.METADATA_ONLY.code }
    val sourceLinked = kitabList.count { it.sourceStatus == KitabSourceStatus.SOURCE_LINKED.code }
    val verifiedIndexed = kitabList.count { it.sourceStatus == KitabSourceStatus.VERIFIED_INDEXED.code }
    val textImported = kitabList.count { it.sourceStatus == KitabSourceStatus.TEXT_IMPORTED.code }
    val ratifiedCount = decisions.count { it.status == DecisionStatus.DISAHKAN.code || it.status == DecisionStatus.DIARSIPKAN.code }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Emerald950, Emerald800)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BahtsulBadge("Ahlussunnah wal Jama'ah", Gold500.copy(alpha = 0.25f), Gold200)
                            BahtsulBadge(
                                if (aiSettings.paidModeEnabled) "Mode Berbayar (Disetujui)" else "Mode Gratis Aman",
                                if (aiSettings.paidModeEnabled) StatusWarningBg else Emerald100,
                                if (aiSettings.paidModeEnabled) StatusWarning else Emerald900
                            )
                        }
                        Text(
                            "MY RIMUT BAHTSUL MASAIL AI 3D",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Pusat kajian ilmiah kitab kuning, pencarian ibarat, musyawarah virtual 3D/2D, dan dokumentasi keputusan pesantren.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                        Text(
                            "Peran aktif: $effectiveRoleLabel • Kuota AI: ${aiSettings.dailyPerUserLimit}/hari per akun",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold200
                        )
                    }
                }
            }
        }

        // Honest Library Status Dashboard
        item {
            Text("Status Kejujuran Perpustakaan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStatCard("Katalog", kitabList.size.toString(), "$metadataOnly metadata", Emerald700, Modifier.weight(1f))
                MiniStatCard("Tautan", sourceLinked.toString(), "PDF eksternal", Gold700, Modifier.weight(1f))
                MiniStatCard("Terindeks", (verifiedIndexed + textImported).toString(), "${chunks.size} ibarat", StatusSuccess, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStatCard("Masalah", problems.size.toString(), "${sessions.size} sesi aktif", StatusInfo, Modifier.weight(1f))
                MiniStatCard("Keputusan", decisions.size.toString(), "$ratifiedCount disahkan", Emerald900, Modifier.weight(1f))
            }
        }

        // Quick 12 Menu Navigation Grid
        item {
            Text("12 Menu Bahtsul Masail", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            val tiles = listOfNotNull(
                MenuTile(BahtsulMenu.ROOM_3D, Icons.Outlined.ViewInAr, Emerald800),
                MenuTile(BahtsulMenu.TANYA_AI, Icons.Outlined.Psychology, Emerald700),
                MenuTile(BahtsulMenu.TANYA_SATU_KITAB, Icons.Outlined.MenuBook, Gold700),
                MenuTile(BahtsulMenu.CARI_IBARAT, Icons.Outlined.SavedSearch, StatusInfo),
                MenuTile(BahtsulMenu.EMPAT_MAZHAB, Icons.Outlined.AccountBalance, Emerald600),
                MenuTile(BahtsulMenu.PERPUSTAKAAN, Icons.Outlined.LibraryBooks, FundSantri),
                MenuTile(BahtsulMenu.FORUM, Icons.Outlined.Forum, StatusInfo),
                MenuTile(BahtsulMenu.PENGAJUAN, Icons.Outlined.HelpOutline, Gold600),
                MenuTile(BahtsulMenu.KEPUTUSAN, Icons.Outlined.Gavel, Emerald900),
                MenuTile(BahtsulMenu.ARSIP, Icons.Outlined.Archive, FundZakat),
                if (canManageAi) MenuTile(BahtsulMenu.PENGATURAN_AI, Icons.Outlined.Tune, StatusDanger) else null
            )
            val rows = tiles.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 84.dp)
                                    .testTag("bahtsul_tile_${tile.menu.name.lowercase()}")
                                    .clickable { onSelectMenu(tile.menu) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(tile.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tile.icon, contentDescription = tile.menu.label, tint = tile.accent, modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tile.menu.shortLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            tile.menu.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Gold50,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = Gold700, modifier = Modifier.size(18.dp))
                    Text(
                        "Prinsip Kejujuran Data: Tidak ada PDF palsu atau kutipan karangan. AI hanya menganalisis potongan teks yang benar-benar tersedia di perpustakaan. Keputusan resmi hanya dapat disahkan Pimpinan atau Super Admin.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold700,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

private data class MenuTile(val menu: BahtsulMenu, val icon: ImageVector, val accent: Color)

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
