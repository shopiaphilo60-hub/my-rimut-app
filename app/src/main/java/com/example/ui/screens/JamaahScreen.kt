package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Jamaah
import com.example.data.model.KirimanUang
import com.example.data.model.RoleAccess
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.util.ExportHelper
import com.example.util.Formatters

@Composable
fun JamaahScreen(
    vm: MainViewModel,
    onOpenKirimUang: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val role by vm.currentRole.collectAsStateWithLifecycle()
    val jamaahList by vm.jamaahList.collectAsStateWithLifecycle()
    val allKiriman by vm.kirimanUangList.collectAsStateWithLifecycle()

    if (!RoleAccess.canViewJamaah(role)) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                "Akses Khusus Jama'ah & Pengurus",
                "Menu Jama'ah tersedia untuk Super Admin (Pengembang), Admin Terpadu, Pimpinan, Ustaz, Alumni, dan Jama'ah Pesantren.",
                Icons.Outlined.Lock
            )
        }
        return
    }

    val canManage = RoleAccess.canManageJamaah(role)
    val isSelfJamaah = RoleAccess.canSelfUpdateJamaah(role)
    val isMonitor = RoleAccess.isReadOnlyMonitor(role)
    val canDelete = RoleAccess.canDeleteData(role)

    val jamaahContributions = remember(allKiriman) {
        allKiriman.filter { it.nis == "JAMAAH" && it.santriId == 0 }
    }
    val totalJamaahKontribusi = jamaahContributions.filter { it.status == "Diterima" }.sumOf { it.nominal }

    var search by remember { mutableStateOf("") }
    var filterMajelis by remember { mutableStateOf("Semua") }
    var showAddJamaah by remember { mutableStateOf(false) }
    var editingJamaah by remember { mutableStateOf<Jamaah?>(null) }
    var deleteJamaahTarget by remember { mutableStateOf<Jamaah?>(null) }
    var deleteKirimanTarget by remember { mutableStateOf<KirimanUang?>(null) }
    var proofPreview by remember { mutableStateOf<KirimanUang?>(null) }

    val majelisList = remember(jamaahList) {
        listOf("Semua") + jamaahList.map { it.kelompokMajelis }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val filtered = remember(jamaahList, search, filterMajelis) {
        jamaahList.filter { j ->
            val matchQ = search.isBlank() ||
                j.namaLengkap.contains(search, true) ||
                j.kelompokMajelis.contains(search, true) ||
                j.pekerjaan.contains(search, true) ||
                j.kotaDomisili.contains(search, true)
            val matchM = filterMajelis == "Semua" || j.kelompokMajelis == filterMajelis
            matchQ && matchM
        }
    }
    val totalKota = jamaahList.map { it.kotaDomisili }.filter { it.isNotBlank() }.distinct().size
    val totalMajelis = jamaahList.map { it.kelompokMajelis }.filter { it.isNotBlank() }.distinct().size

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Emerald950, Emerald700)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("KOMUNITAS & MAJELIS BINAAN", style = MaterialTheme.typography.labelSmall, color = Gold200)
                        Text("Jama'ah Riyadlul Muttaqien", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                        Text(
                            "Direktori jama'ah majelis ta'lim, silaturahmi lintas wilayah, serta penyaluran Zakat & Shodaqoh terpisah dari keuangan santri.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                    }
                }
            }

            if (isMonitor) {
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = StatusInfoBg, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Mode Kontrol Pimpinan: hanya dapat memantau direktori dan kontribusi jama'ah.",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusInfo,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RimutStatCard(
                        "Total Jama'ah",
                        jamaahList.size.toString(),
                        "$totalMajelis majelis • $totalKota kota",
                        Icons.Outlined.Diversity3,
                        Emerald700,
                        Modifier.weight(1f)
                    )
                    RimutStatCard(
                        "Zakat & Shodaqoh",
                        Formatters.formatRupiahCompact(totalJamaahKontribusi),
                        "${jamaahContributions.size} kiriman",
                        Icons.Outlined.VolunteerActivism,
                        Gold600,
                        Modifier.weight(1f)
                    )
                }
            }

            // Kirim Uang Jama'ah (Zakat / Shodaqoh terisolasi)
            if (!isMonitor) {
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Salurkan Zakat & Shodaqoh", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Tercatat terpisah pada pos Dana Zakat / Shodaqoh lengkap dengan bukti transfer.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenKirimUang("Zakat") },
                                    modifier = Modifier.weight(1f).testTag("jamaah_kirim_zakat")
                                ) {
                                    Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Kirim Zakat", maxLines = 1)
                                }
                                FilledTonalButton(
                                    onClick = { onOpenKirimUang("Shodaqoh") },
                                    modifier = Modifier.weight(1f).testTag("jamaah_kirim_shodaqoh")
                                ) {
                                    Icon(Icons.Outlined.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Kirim Shodaqoh", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            if (jamaahContributions.isNotEmpty()) {
                item {
                    SectionHeader("Riwayat Zakat & Shodaqoh Jama'ah", "Kiriman dana umat terverifikasi & menunggu pengecekan")
                }
                items(jamaahContributions.take(5), key = { "jkrm_${it.id}" }) { k ->
                    OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${k.keperluan} — ${k.jenisKiriman}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${k.waliNama} • ${Formatters.formatShortDateId(k.tanggal)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val (bg, fg) = semanticStatusColors(k.status)
                                StatusPill(k.status, bg, fg)
                            }
                            Text(Formatters.formatRupiah(k.nominal), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            if (k.buktiUri.isNotBlank()) {
                                ProofImageThumbnail(
                                    uri = k.buktiUri,
                                    label = "Bukti ${k.keperluan} (${k.nomorKiriman})",
                                    onClick = { proofPreview = k }
                                )
                            }
                            if (canDelete) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(
                                        onClick = { deleteKirimanTarget = k },
                                        modifier = Modifier.testTag("delete_jamaah_kiriman_${k.id}")
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { SectionHeader("Direktori Jama'ah", "Cari sesama jama'ah berdasarkan majelis atau kota") }
            item { SearchBarField(search, { search = it }, "Cari nama, majelis, profesi, atau kota...") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(majelisList) { maj ->
                        FilterChip(selected = filterMajelis == maj, onClick = { filterMajelis = maj }, label = { Text(maj) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item { EmptyStateCard("Belum Ada Data Jama'ah", "Data jama'ah yang sesuai filter belum tersedia.", Icons.Outlined.Diversity3) }
            } else {
                items(filtered, key = { "jm_${it.id}" }) { j ->
                    val canEditThis = canManage || (isSelfJamaah && j.userId == user?.id)
                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(StatusInfoBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(j.namaLengkap.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = StatusInfo, fontWeight = FontWeight.Bold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(j.namaLengkap, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${j.kelompokMajelis} • Gabung ${j.tahunBergabung}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                StatusPill(j.statusKeaktifan.ifBlank { "Aktif" }, StatusSuccessBg, StatusSuccess)
                            }
                            if (j.pekerjaan.isNotBlank() || j.instansi.isNotBlank()) {
                                Text(
                                    "${j.pekerjaan}${if (j.instansi.isNotBlank()) " — ${j.instansi}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                "Domisili: ${j.kotaDomisili.ifBlank { "-" }} • HP: ${j.noHp.ifBlank { "-" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (j.pesanTestimoni.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "\"${j.pesanTestimoni}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (j.noHp.isNotBlank()) {
                                    OutlinedButton(onClick = {
                                        val msg = "Assalamu'alaikum ${j.namaLengkap} (${j.kelompokMajelis}), salam silaturahmi dari Jama'ah MY RIMUT Pondok Pesantren Riyadlul Muttaqien."
                                        ExportHelper.shareTextWhatsAppOrChooser(context, msg, "Hubungi Jama'ah")
                                    }) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Silaturahmi WA")
                                    }
                                }
                                if (canEditThis) {
                                    TextButton(onClick = { editingJamaah = j }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit Profil")
                                    }
                                }
                                if (canDelete) {
                                    TextButton(
                                        onClick = { deleteJamaahTarget = j },
                                        modifier = Modifier.testTag("delete_jamaah_${j.id}")
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (canManage) {
            ExtendedFloatingActionButton(
                onClick = { showAddJamaah = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Jama'ah") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("fab_add_jamaah")
            )
        }
    }

    if (showAddJamaah) {
        JamaahFormDialog(
            initial = null,
            ownerUserId = 0,
            onDismiss = { showAddJamaah = false },
            onSave = { newItem ->
                vm.addJamaah(newItem)
                showAddJamaah = false
            }
        )
    }

    deleteKirimanTarget?.let { k ->
        ConfirmDeleteDialog(
            title = "Hapus Riwayat ${k.keperluan}?",
            message = "Kiriman ${k.nomorKiriman} sebesar ${Formatters.formatRupiah(k.nominal)} dari ${k.waliNama} akan dihapus permanen.",
            confirmTag = "confirm_delete_jamaah_kiriman",
            onDismiss = { deleteKirimanTarget = null },
            onConfirm = {
                vm.deleteKirimanUang(k)
                deleteKirimanTarget = null
            }
        )
    }

    deleteJamaahTarget?.let { j ->
        ConfirmDeleteDialog(
            title = "Hapus Data Jama'ah?",
            message = "Data jama'ah \"${j.namaLengkap}\" (${j.kelompokMajelis}) akan dihapus permanen dari daftar lokal & cloud.",
            confirmTag = "confirm_delete_jamaah",
            onDismiss = { deleteJamaahTarget = null },
            onConfirm = {
                vm.deleteJamaah(j)
                deleteJamaahTarget = null
            }
        )
    }

    editingJamaah?.let { existing ->
        JamaahFormDialog(
            initial = existing,
            ownerUserId = existing.userId,
            onDismiss = { editingJamaah = null },
            onSave = { updated ->
                vm.updateJamaah(updated)
                editingJamaah = null
            }
        )
    }

    proofPreview?.let { item ->
        ProofFullscreenDialog(
            uri = item.buktiUri,
            title = "Bukti ${item.keperluan} ${item.nomorKiriman}",
            subtitle = "${item.waliNama} • ${Formatters.formatRupiah(item.nominal)} (${item.jenisKiriman})",
            onDismiss = { proofPreview = null }
        )
    }
}

@Composable
private fun JamaahFormDialog(
    initial: Jamaah?,
    ownerUserId: Int,
    onDismiss: () -> Unit,
    onSave: (Jamaah) -> Unit
) {
    var kode by remember { mutableStateOf(initial?.kodeJamaah ?: "JM-2026-${(100..999).random()}") }
    var nama by remember { mutableStateOf(initial?.namaLengkap ?: "") }
    var jk by remember { mutableStateOf(initial?.jenisKelamin ?: "L") }
    var majelis by remember { mutableStateOf(initial?.kelompokMajelis ?: "Majelis Ta'lim Ahad Pagi") }
    var tahun by remember { mutableStateOf(initial?.tahunBergabung ?: "2026") }
    var pekerjaan by remember { mutableStateOf(initial?.pekerjaan ?: "") }
    var instansi by remember { mutableStateOf(initial?.instansi ?: "") }
    var kota by remember { mutableStateOf(initial?.kotaDomisili ?: "") }
    var hp by remember { mutableStateOf(initial?.noHp ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var status by remember { mutableStateOf(initial?.statusKeaktifan ?: "Aktif") }
    var pesan by remember { mutableStateOf(initial?.pesanTestimoni ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Data Jama'ah" else "Edit Profil Jama'ah") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(kode, { kode = it }, label = { Text("Kode Jama'ah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(jk == "L", { jk = "L" }, label = { Text("Ikhwan (L)") })
                    FilterChip(jk == "P", { jk = "P" }, label = { Text("Akhwat (P)") })
                }
                OutlinedTextField(majelis, { majelis = it }, label = { Text("Kelompok Majelis / Kajian") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tahun, { tahun = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Tahun Bergabung") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pekerjaan, { pekerjaan = it }, label = { Text("Pekerjaan / Profesi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(instansi, { instansi = it }, label = { Text("Instansi / Usaha") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(kota, { kota = it }, label = { Text("Kota Domisili") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hp, { hp = it }, label = { Text("No. HP / WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("Email (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(status == "Aktif", { status = "Aktif" }, label = { Text("Aktif") })
                    FilterChip(status == "Tidak Aktif", { status = "Tidak Aktif" }, label = { Text("Tidak Aktif") })
                }
                OutlinedTextField(pesan, { pesan = it }, label = { Text("Pesan / Doa untuk Pesantren") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = nama.isNotBlank() && majelis.isNotBlank(),
                onClick = {
                    val saved = (initial ?: Jamaah(
                        userId = ownerUserId,
                        kodeJamaah = kode.trim(),
                        namaLengkap = nama.trim(),
                        kelompokMajelis = majelis.trim(),
                        tahunBergabung = tahun.trim().ifBlank { "2026" }
                    )).copy(
                        kodeJamaah = kode.trim(),
                        namaLengkap = nama.trim(),
                        jenisKelamin = jk,
                        kelompokMajelis = majelis.trim(),
                        tahunBergabung = tahun.trim().ifBlank { "2026" },
                        pekerjaan = pekerjaan.trim(),
                        instansi = instansi.trim(),
                        kotaDomisili = kota.trim(),
                        noHp = hp.trim(),
                        email = email.trim(),
                        statusKeaktifan = status,
                        pesanTestimoni = pesan.trim()
                    )
                    onSave(saved)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
