package com.example.bahtsul.ui

import androidx.compose.animation.AnimatedVisibility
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
import com.example.bahtsul.data.MazhabOption
import com.example.bahtsul.data.PrivateQaEntry
import com.example.ui.theme.*

@Composable
fun BahtsulPrivateArchiveScreen(
    entries: List<PrivateQaEntry>,
    onAskAgain: (String, List<MazhabOption>) -> Unit,
    onDelete: (String) -> Unit,
    onCopyFeedback: (String) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<PrivateQaEntry?>(null) }

    val filtered = remember(entries, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) entries
        else entries.filter { e ->
            e.question.lowercase().contains(q) ||
                e.fanIlmu.lowercase().contains(q) ||
                e.syafiiyahHukum.lowercase().contains(q) ||
                e.hanafiyahHukum.lowercase().contains(q) ||
                e.malikiyahHukum.lowercase().contains(q) ||
                e.hanabilahHukum.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Emerald700, modifier = Modifier.size(20.dp))
                        Text(
                            "Arsip Pertanyaan Pribadi (${entries.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "Tersinkron pribadi hanya ke akun Anda sendiri — tidak muncul di akun lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Cari riwayat pertanyaan atau fan ilmu...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = SoftCream, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (entries.isEmpty()) "Belum ada pertanyaan tersimpan. Ajukan masalah di tab Tanya 4 Madzhab untuk mulai mengisi arsip pribadi Anda."
                        else "Tidak ada riwayat yang cocok dengan kata kunci tersebut.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val isExpanded = expandedId == item.id
                val mazhabOptions = remember(item.selectedMazhabCodes) {
                    item.effectiveMazhabCodes().map { MazhabOption.fromCode(it) }
                }
                val mazhabTag = remember(mazhabOptions) {
                    if (mazhabOptions.size == 4) "4 Madzhab"
                    else mazhabOptions.joinToString(" • ") { it.label }
                }
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                BahtsulBadge(item.fanIlmu, Gold50, Gold700)
                                BahtsulBadge(mazhabTag, Emerald50, Emerald800)
                            }
                            Text(
                                item.createdAtLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            item.question,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { expandedId = if (isExpanded) null else item.id },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("archive_toggle_${item.id}")
                            ) {
                                Icon(
                                    if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (isExpanded) "Tutup" else "Lihat ${mazhabOptions.size} Madzhab")
                            }
                            OutlinedButton(
                                onClick = { onAskAgain(item.question, mazhabOptions) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Tanya Lagi")
                            }
                            IconButton(
                                onClick = { deleteTarget = item },
                                modifier = Modifier.testTag("archive_delete_${item.id}")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus riwayat", tint = StatusDanger)
                            }
                        }
                        AnimatedVisibility(visible = isExpanded) {
                            Box(modifier = Modifier.padding(top = 6.dp)) {
                                FourMadzhabAnswerCards(
                                    answer = item.toFourMadzhabAnswer(),
                                    onCopyFeedback = onCopyFeedback
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Riwayat Pribadi?") },
            text = { Text("Pertanyaan \"${target.question.take(80)}\" akan dihapus dari arsip akun Anda.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}
