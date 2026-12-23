package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.util.ExportHelper
import com.example.util.Formatters

private enum class ExploreTab(val label: String, val sheetTab: String, val icon: ImageVector) {
    SANTRI("Santri", "Santri", Icons.Outlined.Groups),
    USTAZ("Ustaz", "Ustaz", Icons.Outlined.School),
    ORANG_TUA("Orang Tua", "OrangTua", Icons.Outlined.FamilyRestroom),
    PIMPINAN("Pimpinan", "Pimpinan", Icons.Outlined.AdminPanelSettings),
    ALUMNI("Alumni", "Alumni", Icons.Outlined.WorkspacePremium),
    JAMAAH("Jama'ah", "Jamaah", Icons.Outlined.Diversity3)
}

private data class ExploreEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val phone: String,
    val email: String,
    val filterTag: String,
    val details: List<Pair<String, String>>,
    val rawSantri: Santri? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EksplorasiDataScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val role by vm.currentRole.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()

    if (!RoleAccess.canExploreAllData(role)) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                "Akses Dibatasi",
                "Halaman Eksplorasi & Ekspor 6 kelompok data hanya tersedia untuk Super Admin, Admin Terpadu, dan Pimpinan."
            )
        }
        return
    }

    val santriList by vm.santriList.collectAsStateWithLifecycle()
    val ustazList by vm.ustazList.collectAsStateWithLifecycle()
    val alumniList by vm.alumniList.collectAsStateWithLifecycle()
    val jamaahList by vm.jamaahList.collectAsStateWithLifecycle()
    val cloudAlumni by vm.cloudAlumni.collectAsStateWithLifecycle()
    val cloudJamaah by vm.cloudJamaah.collectAsStateWithLifecycle()
    val cloudUsers by vm.cloudUsers.collectAsStateWithLifecycle()
    val localUsers by vm.users.collectAsStateWithLifecycle()
    val absensiList by vm.absensiList.collectAsStateWithLifecycle()
    val penilaianList by vm.penilaianList.collectAsStateWithLifecycle()
    val hafalanList by vm.hafalanList.collectAsStateWithLifecycle()
    val pembinaanList by vm.pembinaanList.collectAsStateWithLifecycle()
    val bills by vm.bills.collectAsStateWithLifecycle()
    val kirimanList by vm.kirimanUangList.collectAsStateWithLifecycle()
    val isSyncingSheets by vm.isSyncingWorkspace.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(ExploreTab.SANTRI) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    var detailEntry by remember { mutableStateOf<ExploreEntry?>(null) }
    var raporTargetSantri by remember { mutableStateOf<Santri?>(null) }

    // Combine Orang Tua & Pimpinan cleanly from cloudUsers + fallback localUsers deduplicated by email
    val orangTuaList = remember(cloudUsers, localUsers) {
        val cloudWali = cloudUsers.filter { it.roleCode == UserRole.WALI_SANTRI.code }
        val seenEmails = cloudWali.map { it.email.lowercase() }.toSet()
        val extraLocal = localUsers.filter {
            it.roleCode == UserRole.WALI_SANTRI.code && it.email.lowercase() !in seenEmails
        }
        cloudWali.map { u ->
            val extraTags = listOfNotNull(
                "Juga Alumni".takeIf { u.isAlsoAlumni },
                "Juga Jama'ah".takeIf { u.isAlsoJamaah }
            )
            val badgeText = if (extraTags.isNotEmpty()) "${u.status} • ${extraTags.joinToString(" + ")}" else u.status
            ExploreEntry(
                id = "w_${u.uid}",
                title = u.fullName,
                subtitle = u.linkedSantriNames.ifBlank { "Belum tertaut santri" },
                badge = badgeText,
                phone = u.phone,
                email = u.email,
                filterTag = if (u.linkedSantriNis.isNotBlank()) "Tersinkron" else "Belum Tertaut",
                details = listOf(
                    "Email Gmail" to u.email,
                    "No. HP / WA" to u.phone.ifBlank { "-" },
                    "NIS Santri Tertaut" to u.linkedSantriNis.ifBlank { "-" },
                    "Nama Anak" to u.linkedSantriNames.ifBlank { "-" },
                    "Pendataan Ganda" to extraTags.joinToString(" & ").ifBlank { "Hanya Wali Santri" },
                    "Status Akun" to u.status
                )
            )
        } + extraLocal.map { u ->
            ExploreEntry(
                id = "wl_${u.id}",
                title = u.fullName,
                subtitle = u.linkedSantriIds.ifBlank { "Belum tertaut santri" },
                badge = if (u.isActive) "Aktif" else "Nonaktif",
                phone = u.phone,
                email = u.email,
                filterTag = if (u.linkedSantriIds.isNotBlank()) "Tersinkron" else "Belum Tertaut",
                details = listOf(
                    "Email" to u.email,
                    "No. HP / WA" to u.phone.ifBlank { "-" },
                    "Tautan Santri" to u.linkedSantriIds.ifBlank { "-" }
                )
            )
        }
    }

    val pimpinanList = remember(cloudUsers, localUsers) {
        val cloudPimp = cloudUsers.filter { it.roleCode == UserRole.PIMPINAN.code }
        val seenEmails = cloudPimp.map { it.email.lowercase() }.toSet()
        val extraLocal = localUsers.filter {
            it.roleCode == UserRole.PIMPINAN.code && it.email.lowercase() !in seenEmails
        }
        cloudPimp.map { u: CloudUserProfile ->
            ExploreEntry(
                id = "p_${u.uid}",
                title = u.fullName,
                subtitle = u.email,
                badge = u.status,
                phone = u.phone,
                email = u.email,
                filterTag = if (u.status == "APPROVED") "Aktif" else u.status,
                details = listOf(
                    "Peran" to "Pimpinan Pesantren (Pengawas)",
                    "Email Gmail" to u.email,
                    "No. HP / WA" to u.phone.ifBlank { "-" },
                    "Status Akun" to u.status,
                    "Disetujui Oleh" to u.approvedBy.ifBlank { "-" }
                )
            )
        } + extraLocal.map { u ->
            ExploreEntry(
                id = "pl_${u.id}",
                title = u.fullName,
                subtitle = u.email,
                badge = if (u.isActive) "Aktif" else "Nonaktif",
                phone = u.phone,
                email = u.email,
                filterTag = if (u.isActive) "Aktif" else "Nonaktif",
                details = listOf(
                    "Peran" to "Pimpinan Pesantren",
                    "Email" to u.email,
                    "No. HP / WA" to u.phone.ifBlank { "-" }
                )
            )
        }
    }

    val allEntriesByTab = remember(santriList, ustazList, cloudUsers, orangTuaList, pimpinanList, alumniList, jamaahList, cloudAlumni, cloudJamaah) {
        mapOf(
            ExploreTab.SANTRI to santriList.map { s ->
                val waliLabel = listOf(s.namaAyah, s.namaIbu).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" }
                ExploreEntry(
                    id = "s_${s.id}_${s.nis}",
                    title = s.namaLengkap,
                    subtitle = "${s.nis} • Kelas ${s.kelas} • ${s.kelompokKajian}",
                    badge = s.status,
                    phone = s.noHpWali,
                    email = "",
                    filterTag = s.status,
                    details = listOf(
                        "NIS" to s.nis,
                        "Jenis Kelamin" to if (s.jenisKelamin == "P") "Putri" else "Putra",
                        "Kelas" to s.kelas,
                        "Kelompok Kajian" to s.kelompokKajian,
                        "Ustaz Pembimbing" to s.ustazPengampuNama.ifBlank { "-" },
                        "Orang Tua / Wali" to waliLabel,
                        "No. HP Wali" to s.noHpWali.ifBlank { "-" },
                        "Alamat" to s.alamat.ifBlank { "-" }
                    ),
                    rawSantri = s
                )
            },
            ExploreTab.USTAZ to ustazList.map { u ->
                val linkedEmail = cloudUsers.firstOrNull {
                    it.roleCode == UserRole.USTAZ.code && it.fullName.equals(u.namaLengkap, ignoreCase = true)
                }?.email.orEmpty()
                ExploreEntry(
                    id = "u_${u.id}_${u.kodeUstaz}",
                    title = u.namaLengkap,
                    subtitle = "${u.kodeUstaz} • ${u.kelompokKajian}",
                    badge = if (u.isActive) "Aktif" else "Nonaktif",
                    phone = u.noHp,
                    email = linkedEmail,
                    filterTag = if (u.isActive) "Aktif" else "Nonaktif",
                    details = listOf(
                        "Kode Ustaz" to u.kodeUstaz,
                        "Keahlian" to u.keahlian.ifBlank { "-" },
                        "Kelompok Kajian" to u.kelompokKajian,
                        "Email" to linkedEmail.ifBlank { "-" },
                        "No. HP / WA" to u.noHp.ifBlank { "-" },
                        "Alamat" to u.alamat.ifBlank { "-" }
                    )
                )
            },
            ExploreTab.ORANG_TUA to orangTuaList,
            ExploreTab.PIMPINAN to pimpinanList,
            ExploreTab.ALUMNI to (alumniList.map { a ->
                ExploreEntry(
                    id = "a_${a.id}_${a.nis}",
                    title = a.namaLengkap,
                    subtitle = "${a.angkatan} • ${a.kotaDomisili.ifBlank { "Kota -" }}",
                    badge = if (a.isVerified) "Terverifikasi" else "Menunggu",
                    phone = a.noHp,
                    email = a.email,
                    filterTag = if (a.isVerified) "Terverifikasi" else "Menunggu",
                    details = listOf(
                        "NIS / Kode" to a.nis,
                        "Tahun Masuk / Lulus" to "${a.tahunMasuk.ifBlank { "-" }} - ${a.tahunLulus}",
                        "Kelas Terakhir" to a.kelasTerakhir.ifBlank { "-" },
                        "Pekerjaan / Instansi" to "${a.pekerjaan.ifBlank { "-" }} (${a.instansi.ifBlank { "-" }})",
                        "Kota Domisili" to a.kotaDomisili.ifBlank { "-" },
                        "No. HP / WA" to a.noHp.ifBlank { "-" },
                        "Email" to a.email.ifBlank { "-" },
                        "Testimoni" to a.pesanTestimoni.ifBlank { "-" }
                    )
                )
            } + cloudAlumni.filter { ca ->
                alumniList.none { it.nis.equals(ca.nis, true) || it.namaLengkap.equals(ca.namaLengkap, true) }
            }.map { ca ->
                val isDualWali = ca.primaryRoleCode == UserRole.WALI_SANTRI.code
                val linkedWali = cloudUsers.firstOrNull { it.uid == ca.userId }
                ExploreEntry(
                    id = "ac_${ca.id}_${ca.nis}",
                    title = ca.namaLengkap,
                    subtitle = "${ca.angkatan} • ${ca.kotaDomisili.ifBlank { "Kota -" }}" + if (isDualWali) " • Juga Wali Santri" else "",
                    badge = if (isDualWali) "Juga Wali Santri" else if (ca.verified) "Terverifikasi" else "Menunggu",
                    phone = linkedWali?.phone.orEmpty(),
                    email = linkedWali?.email.orEmpty(),
                    filterTag = if (ca.verified) "Terverifikasi" else "Menunggu",
                    details = listOf(
                        "NIS / Kode" to ca.nis,
                        "Status Afiliasi" to if (isDualWali) "Wali Santri & Alumni (Fitur Wali)" else "Alumni",
                        "Tahun Lulus" to ca.tahunLulus,
                        "Angkatan" to ca.angkatan,
                        "Kota Domisili" to ca.kotaDomisili.ifBlank { "-" },
                        "No. HP / WA" to (linkedWali?.phone?.ifBlank { "-" } ?: "-"),
                        "Email" to (linkedWali?.email?.ifBlank { "-" } ?: "-")
                    )
                )
            }),
            ExploreTab.JAMAAH to (jamaahList.map { j ->
                ExploreEntry(
                    id = "j_${j.id}_${j.kodeJamaah}",
                    title = j.namaLengkap,
                    subtitle = "${j.kelompokMajelis} • ${j.kotaDomisili.ifBlank { "Kota -" }}",
                    badge = j.statusKeaktifan,
                    phone = j.noHp,
                    email = j.email,
                    filterTag = j.statusKeaktifan,
                    details = listOf(
                        "Kode Jama'ah" to j.kodeJamaah,
                        "Majelis" to j.kelompokMajelis,
                        "Tahun Bergabung" to j.tahunBergabung,
                        "Pekerjaan / Instansi" to "${j.pekerjaan.ifBlank { "-" }} (${j.instansi.ifBlank { "-" }})",
                        "Kota Domisili" to j.kotaDomisili.ifBlank { "-" },
                        "No. HP / WA" to j.noHp.ifBlank { "-" },
                        "Email" to j.email.ifBlank { "-" },
                        "Testimoni" to j.pesanTestimoni.ifBlank { "-" }
                    )
                )
            } + cloudJamaah.filter { cj ->
                jamaahList.none { it.kodeJamaah.equals(cj.kodeJamaah, true) || it.namaLengkap.equals(cj.namaLengkap, true) }
            }.map { cj ->
                val isDualWali = cj.primaryRoleCode == UserRole.WALI_SANTRI.code
                val linkedWali = cloudUsers.firstOrNull { it.uid == cj.userId }
                ExploreEntry(
                    id = "jc_${cj.id}_${cj.kodeJamaah}",
                    title = cj.namaLengkap,
                    subtitle = "${cj.kelompokMajelis} • ${cj.kotaDomisili.ifBlank { "Kota -" }}" + if (isDualWali) " • Juga Wali Santri" else "",
                    badge = if (isDualWali) "Juga Wali Santri" else cj.statusKeaktifan,
                    phone = linkedWali?.phone.orEmpty(),
                    email = linkedWali?.email.orEmpty(),
                    filterTag = cj.statusKeaktifan,
                    details = listOf(
                        "Kode Jama'ah" to cj.kodeJamaah,
                        "Status Afiliasi" to if (isDualWali) "Wali Santri & Jama'ah (Fitur Wali)" else "Jama'ah",
                        "Majelis" to cj.kelompokMajelis,
                        "Tahun Bergabung" to cj.tahunBergabung,
                        "Kota Domisili" to cj.kotaDomisili.ifBlank { "-" },
                        "No. HP / WA" to (linkedWali?.phone?.ifBlank { "-" } ?: "-"),
                        "Email" to (linkedWali?.email?.ifBlank { "-" } ?: "-")
                    )
                )
            })
        )
    }

    val currentEntries = allEntriesByTab[selectedTab].orEmpty()
    val filterOptions = remember(currentEntries) {
        listOf("Semua") + currentEntries.map { it.filterTag }.filter { it.isNotBlank() }.distinct()
    }
    LaunchedEffect(selectedTab) { selectedFilter = "Semua" }

    val filtered = remember(currentEntries, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        currentEntries.filter { e ->
            val matchFilter = selectedFilter == "Semua" || e.filterTag == selectedFilter
            val matchQuery = q.isBlank() ||
                e.title.lowercase().contains(q) ||
                e.subtitle.lowercase().contains(q) ||
                e.phone.contains(q) ||
                e.email.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    // Export launchers (SAF zero-permission)
    val exportPdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            val rows = filtered.map { it.title to "${it.subtitle} | ${it.phone.ifBlank { it.email }} | ${it.badge}" }
            val ok = ExportHelper.writeDirectoryPdf(
                context = context,
                uri = uri,
                reportTitle = "DIREKTORI ${selectedTab.label.uppercase()} — MY RIMUT",
                subtitle = "Total ${filtered.size} data • Filter: $selectedFilter",
                officerName = currentUser?.fullName ?: "Pengelola",
                rows = rows
            )
            vm.showMessage(if (ok) "PDF ${selectedTab.label} berhasil disimpan." else "Gagal menyimpan PDF.")
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val headers = listOf("ID", "Nama", "Keterangan", "Status", "NoHP", "Email")
            val rows = filtered.map { listOf(it.id, it.title, it.subtitle, it.badge, it.phone, it.email) }
            val ok = ExportHelper.writeCsv(context, uri, headers, rows)
            vm.showMessage(if (ok) "CSV ${selectedTab.label} berhasil disimpan." else "Gagal menyimpan CSV.")
        }
    }

    val exportAllCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val headers = listOf("Kelompok", "Nama", "Keterangan", "Status", "NoHP", "Email")
            val rows = ExploreTab.entries.flatMap { tab ->
                allEntriesByTab[tab].orEmpty().map { e ->
                    listOf(tab.label, e.title, e.subtitle, e.badge, e.phone, e.email)
                }
            }
            val ok = ExportHelper.writeCsv(context, uri, headers, rows)
            vm.showMessage(if (ok) "CSV gabungan 6 kelompok (${rows.size} baris) berhasil disimpan." else "Gagal menyimpan CSV gabungan.")
        }
    }

    val exportRaporLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val s = raporTargetSantri
        if (uri != null && s != null) {
            val sAbsen = absensiList.filter { it.santriId == s.id }
            val sNilai = penilaianList.filter { it.santriId == s.id }
            val sHafalan = hafalanList.filter { it.santriId == s.id }
            val sPembinaan = pembinaanList.filter { it.santriId == s.id }
            val sBills = bills.filter { it.santriId == s.id }
            val sKiriman = kirimanList.filter { it.santriId == s.id && it.status == "Diterima" }
            val ok = ExportHelper.writeStudentReportCardPdf(
                context = context,
                uri = uri,
                studentName = s.namaLengkap,
                nis = s.nis,
                kelas = s.kelas,
                kelompokKajian = s.kelompokKajian,
                ustazName = s.ustazPengampuNama,
                waliName = listOf(s.namaAyah, s.namaIbu).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" },
                periodeLabel = sNilai.firstOrNull()?.periode ?: "Berjalan",
                absensiSummary = "Hadir ${sAbsen.count { it.status == "Hadir" }} • Izin ${sAbsen.count { it.status == "Izin" }} • Sakit ${sAbsen.count { it.status == "Sakit" }} • Alpa ${sAbsen.count { it.status == "Alpa" }}",
                penilaianRows = sNilai.map { Triple(it.periode, "${it.rataRata} (${it.predikat})", it.catatanUstaz) },
                hafalanRows = sHafalan.map { it.kitabNama to "${it.targetHafalan} • Nilai ${it.nilai} (${it.predikat})" },
                pembinaanNotes = sPembinaan.map { "${it.jenisPelanggaran} (${it.tingkat}): ${it.kronologi}" },
                keuanganRows = listOf(
                    "Total Uang Bulanan Diterima" to Formatters.formatRupiah(
                        sKiriman.filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_BULANAN }.sumOf { it.nominal }
                    ),
                    "Total Uang Jajan Diterima" to Formatters.formatRupiah(
                        sKiriman.filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_JAJAN }.sumOf { it.nominal }
                    ),
                    "Sisa Tagihan Belum Lunas" to Formatters.formatRupiah(sBills.sumOf { (it.nominal - it.terbayar).coerceAtLeast(0L) })
                )
            )
            vm.showMessage(if (ok) "Rapor PDF ${s.namaLengkap} berhasil disimpan." else "Gagal membuat Rapor PDF.")
            raporTargetSantri = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Branded Header Banner
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Emerald950, Emerald800)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pusat Eksplorasi & Ekspor", style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                        Text(
                            "Telusuri, cari, dan ekspor seluruh 6 kelompok warga Pondok Pesantren Riyadlul Muttaqien (PDF, CSV & Google Sheets).",
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { exportAllCsvLauncher.launch("MYRIMUT_6Kelompok_${Formatters.todayIso()}.csv") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold200),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("explore_export_all_csv_btn")
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CSV Semua", maxLines = 1)
                            }
                            if (RoleAccess.canManageUsers(role)) {
                                Button(
                                    onClick = { vm.pushAllDirectoriesToSheets() },
                                    enabled = !isSyncingSheets,
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("explore_push_all_sheets_btn")
                                ) {
                                    if (isSyncingSheets) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Emerald950)
                                    } else {
                                        Icon(Icons.Outlined.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sinkron Sheets", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6-Group Scrollable Tab Selector
        item {
            ScrollableTabRow(
                selectedTabIndex = ExploreTab.entries.indexOf(selectedTab),
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                ExploreTab.entries.forEach { tab ->
                    val count = allEntriesByTab[tab]?.size ?: 0
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text("${tab.label} ($count)", maxLines = 1) },
                        icon = { Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("explore_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        // Search + Per-tab Export Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama, NIS/kode, kota, HP atau email...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("explore_search_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = true,
                        onClick = {
                            exportPdfLauncher.launch("MYRIMUT_${selectedTab.sheetTab}_${Formatters.todayIso()}.pdf")
                        },
                        label = { Text("PDF (${filtered.size})") },
                        leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("explore_export_tab_pdf")
                    )
                    FilterChip(
                        selected = true,
                        onClick = {
                            exportCsvLauncher.launch("MYRIMUT_${selectedTab.sheetTab}_${Formatters.todayIso()}.csv")
                        },
                        label = { Text("CSV") },
                        leadingIcon = { Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("explore_export_tab_csv")
                    )
                    if (RoleAccess.canManageUsers(role)) {
                        FilterChip(
                            selected = false,
                            onClick = { vm.pushDirectoryTabToSheets(selectedTab.sheetTab) },
                            label = { Text("Kirim Sheets") },
                            leadingIcon = { Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("explore_push_tab_sheets")
                        )
                    }
                }
                if (filterOptions.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterOptions.take(4).forEach { opt ->
                            FilterChip(
                                selected = selectedFilter == opt,
                                onClick = { selectedFilter = opt },
                                label = { Text(opt, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    "Belum Ada Data ${selectedTab.label}",
                    "Mode online aktif tanpa data contoh. Tambahkan data baru atau jalankan Tarik Ulang dari Google Sheets."
                )
            }
        } else {
            items(filtered, key = { it.id }) { entry ->
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_item_${entry.id}")
                        .clickable { detailEntry = entry }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Emerald50),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(selectedTab.icon, contentDescription = selectedTab.label, tint = Emerald800)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (entry.email.isNotBlank() || entry.phone.isNotBlank()) {
                                Text(
                                    listOfNotNull(entry.phone.ifBlank { null }, entry.email.ifBlank { null }).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald700,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        val pillColors = if (entry.badge in listOf("Aktif", "APPROVED", "Terverifikasi")) {
                            StatusSuccessBg to StatusSuccess
                        } else {
                            StatusWarningBg to StatusWarning
                        }
                        StatusPill(entry.badge, pillColors.first, pillColors.second)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    detailEntry?.let { entry ->
        ModalBottomSheet(onDismissRequest = { detailEntry = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(entry.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${selectedTab.label} • ${entry.badge}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                HorizontalDivider()
                entry.details.forEach { (k, v) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.widthIn(max = 220.dp))
                    }
                }
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (entry.phone.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                val waNum = entry.phone.filter { it.isDigit() }.let { if (it.startsWith("0")) "62" + it.drop(1) else it }
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNum"))
                                runCatching { context.startActivity(intent) }
                                    .onFailure { vm.showMessage("Tidak dapat membuka WhatsApp.") }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", maxLines = 1)
                        }
                    }
                    entry.rawSantri?.let { s ->
                        Button(
                            onClick = {
                                raporTargetSantri = s
                                detailEntry = null
                                exportRaporLauncher.launch("Rapor_${s.nis}_${Formatters.todayIso()}.pdf")
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("explore_detail_rapor_pdf_btn")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Rapor PDF", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
