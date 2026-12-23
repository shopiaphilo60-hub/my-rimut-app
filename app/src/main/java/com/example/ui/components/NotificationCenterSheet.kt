package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AppRoute
import com.example.data.model.InAppNotificationItem
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    items: List<InAppNotificationItem>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (InAppNotificationItem, AppRoute) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Semua") }
    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == "Semua") items else items.filter { it.category == selectedCategory }
    }
    val unreadCount = items.count { !it.isRead }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Pusat Notifikasi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (unreadCount > 0) "$unreadCount notifikasi belum dibaca" else "Semua notifikasi telah dibaca",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (unreadCount > 0) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("btn_mark_all_notif_read")
                    ) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tandai Dibaca")
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(InAppNotificationItem.categories, key = { "ncat_$it" }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("chip_notif_${cat.lowercase()}")
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    title = "Belum Ada Notifikasi",
                    description = "Informasi baru seperti pengumuman, jadwal, kajian, quotes, tagihan, dan penilaian akan muncul otomatis di sini.",
                    icon = Icons.Outlined.NotificationsNone
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { notif ->
                        val route = runCatching { AppRoute.valueOf(notif.routeName) }
                            .getOrDefault(AppRoute.PENGUMUMAN)
                        val icon = when (notif.category) {
                            "Pengumuman" -> Icons.Outlined.Campaign
                            "Jadwal" -> Icons.Outlined.Event
                            "Kajian" -> Icons.Outlined.MenuBook
                            "Quotes" -> Icons.Outlined.FormatQuote
                            "Tagihan" -> Icons.Outlined.ReceiptLong
                            "Penilaian" -> Icons.Outlined.Grading
                            "Kiriman" -> Icons.Outlined.Payments
                            else -> Icons.Outlined.Notifications
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (notif.isRead) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            } else {
                                Emerald50
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenNotification(notif, route) }
                                .testTag("notif_item_${notif.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (notif.isRead) MaterialTheme.colorScheme.surface
                                            else Emerald800
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = notif.category,
                                        tint = if (notif.isRead) Emerald800 else PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            notif.category.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald800,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                notif.dateLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (!notif.isRead) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Gold600)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        notif.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold
                                    )
                                    Text(
                                        notif.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    if (notif.targetAudience.isNotBlank()) {
                                        Text(
                                            "Target: ${notif.targetAudience}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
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
}
