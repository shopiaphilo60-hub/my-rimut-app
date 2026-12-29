package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.RekeningChannels
import com.example.data.model.RekeningPesantren
import com.example.data.model.Santri
import com.example.ui.theme.*
import com.example.ui.viewmodel.ChildKirimanAllocation
import com.example.util.Formatters

/**
 * Multi-child batch transfer dialog for Wali Santri with 2+ children.
 * Splits a single transfer proof automatically into separate KirimanUang entries per child,
 * sharing one batchGroupId so each child's ledger, bills, and receipt stay strictly isolated.
 */
@Composable
fun MultiChildKirimanDialog(
    children: List<Santri>,
    rekeningList: List<RekeningPesantren>,
    onDismiss: () -> Unit,
    onSubmit: (
        allocations: List<ChildKirimanAllocation>,
        metode: String,
        rekening: RekeningPesantren?,
        catatan: String,
        buktiUri: String
    ) -> Unit
) {
    val jenisChoices = listOf("SPP Bulanan", "Uang Makan", "Uang Jajan Anak")

    val selectedMap = remember(children) {
        mutableStateMapOf<Int, Boolean>().apply { children.forEach { put(it.id, true) } }
    }
    val jenisMap = remember(children) {
        mutableStateMapOf<Int, String>().apply { children.forEach { put(it.id, jenisChoices.first()) } }
    }
    val nominalMap = remember(children) {
        mutableStateMapOf<Int, String>().apply { children.forEach { put(it.id, "") } }
    }

    var totalBagiRataInput by remember { mutableStateOf("") }
    var selectedRekening by remember(rekeningList) { mutableStateOf(rekeningList.firstOrNull()) }
    var metode by remember { mutableStateOf(if (rekeningList.isNotEmpty()) "Transfer Bank" else "Tunai") }
    var catatan by remember { mutableStateOf("") }
    var buktiUri by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val proofPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) buktiUri = uri.toString()
    }

    val checkedChildren = children.filter { selectedMap[it.id] == true }
    val totalAllocated = checkedChildren.sumOf { nominalMap[it.id]?.toLongOrNull() ?: 0L }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.CallSplit, contentDescription = null, tint = Emerald700)
                Text("Kiriman Gabungan Multi-Anak", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Satu bukti transfer otomatis dipecah menjadi transaksi terpisah per anak agar saldo & tagihan tiap anak tidak tercampur.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald900,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Quick equal-split helper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = totalBagiRataInput,
                        onValueChange = { totalBagiRataInput = it.filter(Char::isDigit) },
                        label = { Text("Total Transfer (Bagi Rata)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("batch_split_total_input")
                    )
                    FilledTonalButton(
                        enabled = checkedChildren.isNotEmpty() && (totalBagiRataInput.toLongOrNull() ?: 0L) > 0L,
                        onClick = {
                            val total = totalBagiRataInput.toLongOrNull() ?: 0L
                            val count = checkedChildren.size
                            val each = total / count
                            val remainder = total % count
                            checkedChildren.forEachIndexed { idx, child ->
                                nominalMap[child.id] = (each + if (idx == 0) remainder else 0L).toString()
                            }
                            formError = null
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("batch_split_even_btn")
                    ) {
                        Text("Bagi Rata")
                    }
                }

                // Per-child allocation cards
                children.forEach { child ->
                    val checked = selectedMap[child.id] == true
                    val selectedJenis = jenisMap[child.id] ?: jenisChoices.first()
                    val nominalText = nominalMap[child.id].orEmpty()

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (checked) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        selectedMap[child.id] = it
                                        formError = null
                                    },
                                    modifier = Modifier.testTag("batch_child_cb_${child.nis}")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(child.namaLengkap, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${child.nis} • Kelas ${child.kelas}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (checked) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    jenisChoices.forEach { j ->
                                        FilterChip(
                                            selected = selectedJenis == j,
                                            onClick = { jenisMap[child.id] = j },
                                            label = { Text(j.replace(" Anak", ""), style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = nominalText,
                                    onValueChange = {
                                        nominalMap[child.id] = it.filter(Char::isDigit)
                                        formError = null
                                    },
                                    label = { Text("Nominal untuk ${child.namaLengkap.split(" ").first()}") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("batch_nominal_${child.nis}")
                                )
                            }
                        }
                    }
                }

                // Destination account
                if (rekeningList.isNotEmpty()) {
                    Text("Rekening / E-Wallet Tujuan Pesantren", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    rekeningList.forEach { rek ->
                        val isWallet = RekeningChannels.isEWallet(rek.namaBank, rek.tipeAkun)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            RadioButton(
                                selected = selectedRekening?.id == rek.id,
                                onClick = {
                                    selectedRekening = rek
                                    metode = RekeningChannels.paymentMethodLabel(rek.namaBank, rek.tipeAkun)
                                }
                            )
                            Text(
                                "${if (isWallet) "[E-Wallet] " else ""}${rek.namaBank} (${rek.peruntukan}) • ${rek.nomorRekening} (${rek.atasNama})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Proof picker
                OutlinedButton(
                    onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("batch_pick_proof_btn")
                ) {
                    Icon(if (buktiUri.isNotBlank()) Icons.Outlined.CheckCircle else Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (buktiUri.isNotBlank()) "Bukti Transfer Terpilih" else "Pilih Foto Bukti Transfer")
                }

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Transfer (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Summary box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Transfer (${checkedChildren.size} anak)", style = MaterialTheme.typography.labelSmall)
                            Text(
                                Formatters.formatRupiah(totalAllocated),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald900
                            )
                        }
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = Emerald800)
                    }
                }

                if (!formError.isNullOrBlank()) {
                    Text(formError.orEmpty(), color = StatusDanger, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (checkedChildren.isEmpty()) {
                        formError = "Pilih minimal 1 anak."
                        return@Button
                    }
                    val allocs = checkedChildren.mapNotNull { child ->
                        val nom = nominalMap[child.id]?.toLongOrNull() ?: 0L
                        val j = jenisMap[child.id] ?: jenisChoices.first()
                        if (nom <= 0L) null else ChildKirimanAllocation(
                            santri = child,
                            jenis = j,
                            nominal = nom,
                            nominalBulanan = if (j == "SPP Bulanan") nom else 0L,
                            nominalUangMakan = if (j == "Uang Makan") nom else 0L
                        )
                    }
                    if (allocs.size != checkedChildren.size) {
                        formError = "Isi nominal lebih dari Rp 0 untuk setiap anak yang dicentang."
                        return@Button
                    }
                    onSubmit(allocs, metode, selectedRekening, catatan, buktiUri)
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("batch_submit_btn")
            ) {
                Text("Kirim Gabungan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Batal")
            }
        }
    )
}
