package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.WaliChildSwitcherBar
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.util.AdzanToneOptions
import com.example.util.ExportHelper
import com.example.util.Formatters
import com.example.util.GoogleCalendarSyncHelper
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    vm: MainViewModel,
    cloudProfile: com.example.data.cloud.CloudUserProfile? = null,
    onNavigate: (AppRoute) -> Unit
) {
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val role by vm.currentRole.collectAsStateWithLifecycle()
    val santriList by vm.santriList.collectAsStateWithLifecycle()
    val ustazList by vm.ustazList.collectAsStateWithLifecycle()
    val absensiList by vm.absensiList.collectAsStateWithLifecycle()
    val perizinanList by vm.perizinanList.collectAsStateWithLifecycle()
    val kitabList by vm.kitabList.collectAsStateWithLifecycle()
    val hafalanList by vm.hafalanList.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val bills by vm.bills.collectAsStateWithLifecycle()
    val zakatReceipts by vm.zakatReceipts.collectAsStateWithLifecycle()
    val zakatDistributions by vm.zakatDistributions.collectAsStateWithLifecycle()
    val shodaqohReceipts by vm.shodaqohReceipts.collectAsStateWithLifecycle()
    val devProjects by vm.devProjects.collectAsStateWithLifecycle()
    val devDonations by vm.devDonations.collectAsStateWithLifecycle()
    val devExpenses by vm.devExpenses.collectAsStateWithLifecycle()
    val quotes by vm.quotes.collectAsStateWithLifecycle()
    val articles by vm.articles.collectAsStateWithLifecycle()
    val pengumumanList by vm.pengumumanList.collectAsStateWithLifecycle()
    val visiblePengumuman = remember(pengumumanList, role, cloudProfile, user) {
        pengumumanList.filter { vm.matchesPengumumanAudience(it.targetPenerima) }
    }
    val prayerSettings by vm.prayerSettings.collectAsStateWithLifecycle()
    val kirimanList by vm.kirimanUangList.collectAsStateWithLifecycle()
    val alumniList by vm.alumniList.collectAsStateWithLifecycle()
    val jamaahList by vm.jamaahList.collectAsStateWithLifecycle()
    val penilaianList by vm.penilaianList.collectAsStateWithLifecycle()
    val cloudUsers by vm.cloudUsers.collectAsStateWithLifecycle()
    val localUsers by vm.users.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var raporTargetChild by remember { mutableStateOf<Santri?>(null) }
    val raporPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val s = raporTargetChild
        if (uri != null && s != null) {
            val sAbsen = absensiList.filter { it.santriId == s.id }
            val sNilai = penilaianList.filter { it.santriId == s.id }
            val sHafalan = hafalanList.filter { it.santriId == s.id }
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
                waliName = listOf(s.namaAyah, s.namaIbu).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { user?.fullName.orEmpty() },
                periodeLabel = sNilai.firstOrNull()?.periode ?: "Berjalan",
                absensiSummary = "Hadir ${sAbsen.count { it.status == "Hadir" }} • Izin ${sAbsen.count { it.status == "Izin" }} • Sakit ${sAbsen.count { it.status == "Sakit" }} • Alpa ${sAbsen.count { it.status == "Alpa" }}",
                penilaianRows = sNilai.map { Triple(it.periode, "${it.rataRata} (${it.predikat})", it.catatanUstaz) },
                hafalanRows = sHafalan.map { it.kitabNama to "${it.targetHafalan} • Nilai ${it.nilai} (${it.predikat})" },
                pembinaanNotes = emptyList(),
                keuanganRows = listOf(
                    "Uang Bulanan Diterima" to Formatters.formatRupiah(
                        sKiriman.filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_BULANAN }.sumOf { it.nominal }
                    ),
                    "Uang Jajan Diterima" to Formatters.formatRupiah(
                        sKiriman.filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_JAJAN }.sumOf { it.nominal }
                    ),
                    "Sisa Tagihan" to Formatters.formatRupiah(sBills.sumOf { (it.nominal - it.terbayar).coerceAtLeast(0L) })
                )
            )
            vm.showMessage(if (ok) "Rapor PDF ${s.namaLengkap} berhasil disimpan." else "Gagal membuat Rapor PDF.")
            raporTargetChild = null
        }
    }

    // Live countdown ticker + synced Gregorian/Hijri date
    val todaySchedule = remember(prayerSettings) { PrayerTimeCalculator.calculate(prayerSettings) }
    var nextPrayer by remember(prayerSettings) { mutableStateOf(PrayerTimeCalculator.getNextPrayerAndCountdown(prayerSettings)) }
    var hijriInfo by remember(prayerSettings, todaySchedule) {
        mutableStateOf(Formatters.resolveHijriDisplay(prayerSettings, todaySchedule.maghrib))
    }
    LaunchedEffect(prayerSettings) {
        while (true) {
            nextPrayer = PrayerTimeCalculator.getNextPrayerAndCountdown(prayerSettings)
            hijriInfo = Formatters.resolveHijriDisplay(prayerSettings, todaySchedule.maghrib)
            delay(1000L)
        }
    }

    val activeSantri = santriList.count { it.status == "Aktif" }
    val opsTxs = transactions.filter { !it.isVoided && it.fundType == FundType.OPERASIONAL.code }
    val opsMasuk = opsTxs.filter { it.tipe == "MASUK" }.sumOf { it.nominal }
    val opsKeluar = opsTxs.filter { it.tipe == "KELUAR" }.sumOf { it.nominal }
    val opsSaldo = opsMasuk - opsKeluar

    val totalZakatMasuk = zakatReceipts.sumOf { it.nominal }
    val totalZakatKeluar = zakatDistributions.sumOf { it.nominal }
    val saldoZakat = totalZakatMasuk - totalZakatKeluar

    val saldoShodaqoh = shodaqohReceipts.sumOf { it.nominal }
    val devTarget = devProjects.sumOf { it.targetAnggaran }
    val devMasuk = devDonations.sumOf { it.nominal }
    val devKeluar = devExpenses.sumOf { it.nominal }
    val devSaldo = devMasuk - devKeluar
    val tunggakanTotal = bills.sumOf { (it.nominal - it.terbayar).coerceAtLeast(0L) }

    val kirimanAnakDiterima = kirimanList.filter { it.status == "Diterima" && SantriFinanceHelper.isKeuanganSantri(it.keperluan) }
    val santriBulananTotal = kirimanAnakDiterima
        .filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_BULANAN }
        .sumOf { it.nominal }
    val santriJajanTotal = kirimanAnakDiterima
        .filter { SantriFinanceHelper.classifyJenis(it.jenisKiriman) == SantriFinanceHelper.KATEGORI_JAJAN }
        .sumOf { it.nominal }
    val keuanganSantriTotal = santriBulananTotal + santriJajanTotal

    val waliSync = remember(santriList, cloudUsers, localUsers) {
        computeWaliSyncSummary(santriList, cloudUsers, localUsers)
    }

    val selectedChildId by vm.selectedChildId.collectAsStateWithLifecycle()
    val linkedIds = vm.linkedSantriIdsForCurrent()
    val myChildren = remember(santriList, linkedIds, selectedChildId) {
        val all = santriList.filter { it.id in linkedIds }
        if (selectedChildId != null && all.any { it.id == selectedChildId }) {
            all.filter { it.id == selectedChildId }
        } else all
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting + Hero Mosque Banner + Next Prayer Countdown
        item {
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pesantren_hero),
                        contentDescription = "Masjid Pesantren Riyadlul Muttaqien",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Emerald950.copy(alpha = 0.90f),
                                        Emerald900.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Assalamu'alaikum,",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Gold200
                                )
                                Text(
                                    user?.fullName ?: "Pengguna",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val masehiLabel = Formatters.formatDateId(
                                    Formatters.todayIso(java.util.TimeZone.getTimeZone(prayerSettings.timezoneId))
                                )
                                Text(
                                    "${role.label} • $masehiLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald100
                                )
                                Text(
                                    buildString {
                                        append(hijriInfo.first)
                                        if (hijriInfo.second) append(" (Ba'da Maghrib)")
                                        if (prayerSettings.googleTimeSynced) append(" • Google ✓")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold200
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Gold500.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    when (role) {
                                        UserRole.SUPER_ADMIN -> "Pengembang"
                                        UserRole.ADMIN -> "Admin Terpadu"
                                        else -> role.label.split(" ").first()
                                    },
                                    color = Gold200,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Personal Prayer Countdown Strip
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_next_prayer_card")
                                .clickable { onNavigate(AppRoute.JADWAL_SHOLAT) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = "Waktu sholat berikutnya", tint = Gold200)
                                    Column {
                                        Text(
                                            "Berikutnya: ${nextPrayer.first} ${nextPrayer.second}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite
                                        )
                                        Text(
                                            "${prayerSettings.city} • ${AdzanToneOptions.labelFor(prayerSettings.soundMode, prayerSettings.customAdzanName)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald100,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    nextPrayer.third,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Gold200,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Compact 5-Daily Prayer Times Strip
                        val fivePrayers = remember(todaySchedule) {
                            listOf(
                                "Subuh" to todaySchedule.subuh,
                                "Dzuhur" to todaySchedule.dzuhur,
                                "Ashar" to todaySchedule.ashar,
                                "Maghrib" to todaySchedule.maghrib,
                                "Isya" to todaySchedule.isya
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_five_prayers_strip")
                                .clickable { onNavigate(AppRoute.JADWAL_SHOLAT) },
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fivePrayers.forEach { (label, timeStr) ->
                                val isNext = nextPrayer.first.equals(label, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isNext) Gold500.copy(alpha = 0.28f) else PureWhite.copy(alpha = 0.10f),
                                    border = if (isNext) androidx.compose.foundation.BorderStroke(1.dp, Gold200.copy(alpha = 0.7f)) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isNext) Gold200 else Emerald100,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                        Text(
                                            timeStr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pondok Pesantren Riyadlul Muttaqien Profile Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_pesantren_profile_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Emerald50,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_myrimut_logo),
                                contentDescription = "Logo Pondok Pesantren Riyadlul Muttaqien",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "Pondok Pesantren Riyadlul Muttaqien",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Pendidikan Salafiyah, Tahfidz, Kitab Kuning & Pembinaan Umat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.LocationOn,
                                    contentDescription = "Lokasi pondok",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    "Sumedang, Jawa Barat • ${if (todaySchedule.isOnlineSynced) "Jadwal Online" else "Hisab Lokal"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                GoogleCalendarSyncHelper.openPesantrenInGoogleMaps(context)
                                    .onFailure { vm.showMessage("Tidak dapat membuka Google Maps") }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_open_maps_button")
                        ) {
                            Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lihat Lokasi", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { onNavigate(AppRoute.KEGIATAN) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_open_agenda_button")
                        ) {
                            Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Agenda Pondok", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Role-Specific Dashboard Content
        if (RoleAccess.isReadOnlyMonitor(role)) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = StatusInfoBg, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = StatusInfo, modifier = Modifier.size(18.dp))
                        Text("Mode Kontrol Pimpinan: Anda dapat memantau seluruh laporan, progres, dan bukti transaksi tanpa mengubah data.", style = MaterialTheme.typography.labelSmall, color = StatusInfo)
                    }
                }
            }
        }

        when (role) {
            UserRole.WALI_SANTRI -> {
                item(key = "dashboard_child_switcher") {
                    WaliChildSwitcherBar(vm = vm, santriList = santriList, allowAllOption = true)
                }
                item {
                    SectionHeader("Progres Anak Anda", "Data keuangan, tagihan, absensi & hafalan dipisah per anak")
                }
                if (myChildren.isEmpty()) {
                    item {
                        EmptyStateCard(
                            "Belum Ada Santri Tertaut",
                            "Hubungi Admin Terpadu untuk menautkan akun Wali Santri dengan data anak Anda."
                        )
                    }
                } else {
                    items(myChildren, key = { "child_${it.id}" }) { child ->
                        val childBills = bills.filter { it.santriId == child.id }
                        val unpaid = childBills.sumOf { (it.nominal - it.terbayar).coerceAtLeast(0L) }
                        val childHafalan = hafalanList.filter { it.santriId == child.id }
                        val latestHafalan = childHafalan.firstOrNull()
                        val latestAbsen = absensiList.firstOrNull { it.santriId == child.id }
                        val latestKiriman = kirimanList.firstOrNull { it.santriId == child.id }
                        ElevatedCard(
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(child.namaLengkap, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${child.nis} • Kelas ${child.kelas} • ${child.kelompokKajian}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (child.ustazPengampuNama.isNotBlank()) {
                                            Text("Pembimbing: ${child.ustazPengampuNama}", style = MaterialTheme.typography.labelSmall, color = Emerald700)
                                        }
                                    }
                                    val (bg, fg) = semanticStatusColors(child.status)
                                    StatusPill(child.status, bg, fg)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Absensi Terbaru", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(latestAbsen?.let { "${it.status} (${it.sesi})" } ?: "Belum ada", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Perkembangan Kitab", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(latestHafalan?.let { "Nilai ${it.nilai} (${it.predikat})" } ?: "${childHafalan.size} catatan", style = MaterialTheme.typography.labelLarge, color = Emerald700)
                                    }
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                        Text("Sisa Tagihan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            if (unpaid == 0L) "Lunas" else Formatters.formatRupiah(unpaid),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (unpaid == 0L) StatusSuccess else StatusDanger
                                        )
                                    }
                                }
                                latestKiriman?.let { k ->
                                    Surface(shape = RoundedCornerShape(10.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "Kiriman Terakhir: ${k.jenisKiriman} ${Formatters.formatRupiah(k.nominal)} • ${k.status}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald900,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                penilaianList.firstOrNull { it.santriId == child.id }?.let { pn ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Gold50,
                                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppRoute.PENILAIAN) }
                                    ) {
                                        Text(
                                            "Penilaian Ustaz (${pn.periode}): Rata-rata ${pn.rataRata} • ${pn.predikat}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Gold700,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                val childKitab = remember(kitabList, child, childHafalan) {
                                    val grp = child.kelompokKajian.trim().lowercase()
                                    val ust = child.ustazPengampuNama.substringBefore(",").trim().lowercase()
                                    val hIds = childHafalan.map { it.kitabId }.toSet()
                                    val hNames = childHafalan.map { it.kitabNama.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
                                    kitabList.filter { k ->
                                        k.id in hIds ||
                                            k.namaKitab.trim().lowercase() in hNames ||
                                            (grp.isNotBlank() && k.kelompokKajian.trim().lowercase() == grp) ||
                                            (ust.isNotBlank() && k.ustazPengampu.lowercase().contains(ust))
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Emerald50,
                                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppRoute.KITAB_KUNING) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Kitab Kajian Anak (${childKitab.size})",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Emerald900
                                            )
                                            Text(
                                                "Lihat Semua →",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Emerald700
                                            )
                                        }
                                        if (childKitab.isEmpty()) {
                                            Text(
                                                "Belum ada kitab yang ditautkan ke kelompok ${child.kelompokKajian.ifBlank { "anak" }}.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkMuted
                                            )
                                        } else {
                                            childKitab.take(3).forEach { ck ->
                                                val pdfTag = if (ck.sourceUrl.startsWith("https://")) " • PDF" else ""
                                                Text(
                                                    "• ${ck.namaKitab} (${ck.bidang})$pdfTag",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Emerald800
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onNavigate(AppRoute.KIRIMAN_UANG) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text("Kirim Uang Anak", maxLines = 1)
                                    }
                                    OutlinedButton(onClick = { onNavigate(AppRoute.KEUANGAN) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text("Tagihan Bulanan", maxLines = 1)
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        raporTargetChild = child
                                        raporPdfLauncher.launch("Rapor_${child.nis}_${Formatters.todayIso()}.pdf")
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("wali_child_rapor_pdf_${child.id}")
                                ) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cetak Rapor Perkembangan PDF")
                                }
                            }
                        }
                    }
                }
            }
            UserRole.USTAZ -> {
                val uProf = vm.currentUstazProfile(ustazList)
                val mySantri = vm.santriForCurrentRole(santriList, ustazList)
                val myIds = mySantri.map { it.id }.toSet()
                val myAbsen = absensiList.filter { it.santriId in myIds }
                val myHafalan = hafalanList.filter { it.santriId in myIds }
                val myPenilaian = penilaianList.filter { it.santriId in myIds || (uProf != null && it.ustazId == uProf.id) }
                item {
                    SectionHeader(
                        "Kelompok Kelas Anda",
                        uProf?.kelompokKajian ?: "Kelola materi, absensi, penilaian, dan perkembangan santri binaan"
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard("Santri Binaan", mySantri.size.toString(), "${myAbsen.count { it.status == "Hadir" }} hadir", Icons.Outlined.Groups, Emerald700, Modifier.weight(1f))
                        RimutStatCard("Penilaian", myPenilaian.size.toString(), "${myHafalan.size} setoran kitab", Icons.Outlined.Grading, Gold600, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onNavigate(AppRoute.PENILAIAN) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Grading, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nilai Santri Binaan", maxLines = 1)
                        }
                        FilledTonalButton(onClick = { onNavigate(AppRoute.ABSENSI) }, modifier = Modifier.weight(1f)) {
                            Text("Absensi Kelas", maxLines = 1)
                        }
                    }
                }
            }
            UserRole.ALUMNI -> {
                val kotaCount = alumniList.map { it.kotaDomisili }.filter { it.isNotBlank() }.distinct().size
                val myKirimanTotal = kirimanList.filter { it.status == "Diterima" && it.santriId == 0 }.sumOf { it.nominal }
                item {
                    SectionHeader("Jejaring Alumni Pesantren", "Terhubung & berkontribusi Zakat/Shodaqoh untuk Riyadlul Muttaqien")
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard("Total Alumni", alumniList.size.toString(), "$kotaCount kota sebaran", Icons.Outlined.School, Emerald700, Modifier.weight(1f))
                        RimutStatCard("Zakat/Shodaqoh", Formatters.formatRupiahCompact(myKirimanTotal), "Dana Alumni", Icons.Outlined.VolunteerActivism, Gold600, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.requestKirimanPreset("Zakat"); onNavigate(AppRoute.KIRIMAN_UANG) }, modifier = Modifier.weight(1f)) {
                            Text("Kirim Zakat", maxLines = 1)
                        }
                        FilledTonalButton(onClick = { vm.requestKirimanPreset("Shodaqoh"); onNavigate(AppRoute.KIRIMAN_UANG) }, modifier = Modifier.weight(1f)) {
                            Text("Kirim Shodaqoh", maxLines = 1)
                        }
                    }
                }
            }
            UserRole.JAMAAH -> {
                val majelisCount = jamaahList.map { it.kelompokMajelis }.filter { it.isNotBlank() }.distinct().size
                val myKirimanTotal = kirimanList.filter { it.status == "Diterima" && it.santriId == 0 }.sumOf { it.nominal }
                item {
                    SectionHeader("Komunitas Jama'ah", "Terhubung dalam pengajian & berdonasi Zakat/Shodaqoh untuk Riyadlul Muttaqien")
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard("Total Jama'ah", jamaahList.size.toString(), "$majelisCount majelis aktif", Icons.Outlined.Diversity3, Emerald700, Modifier.weight(1f).clickable { onNavigate(AppRoute.JAMAAH) })
                        RimutStatCard("Zakat/Shodaqoh", Formatters.formatRupiahCompact(myKirimanTotal), "Dana Jama'ah", Icons.Outlined.VolunteerActivism, Gold600, Modifier.weight(1f).clickable { onNavigate(AppRoute.KIRIMAN_UANG) })
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.requestKirimanPreset("Zakat"); onNavigate(AppRoute.KIRIMAN_UANG) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dashboard_jamaah_zakat_btn")
                        ) {
                            Text("Kirim Zakat", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { vm.requestKirimanPreset("Shodaqoh"); onNavigate(AppRoute.KIRIMAN_UANG) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dashboard_jamaah_shodaqoh_btn")
                        ) {
                            Text("Kirim Shodaqoh", maxLines = 1)
                        }
                    }
                }
            }
            else -> {
                // Super Admin / Admin Terpadu / Pimpinan KPI Grid
                item {
                    SectionHeader("Ringkasan Pesantren", "Pantau wali santri tersinkron, ustaz, alumni, jama'ah & santri")
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard(
                            "Wali Tersinkron",
                            waliSync.syncedWaliCount.toString(),
                            "${waliSync.syncedSantriCount} santri terhubung",
                            Icons.Outlined.FamilyRestroom,
                            StatusSuccess,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.PENGGUNA) }
                        )
                        RimutStatCard(
                            "Total Santri",
                            santriList.size.toString(),
                            "$activeSantri aktif",
                            Icons.Outlined.Groups,
                            Emerald700,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.SANTRI) }
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard(
                            "Jumlah Ustaz",
                            ustazList.size.toString(),
                            "${ustazList.count { it.isActive }} aktif • ${kitabList.size} kitab",
                            Icons.Outlined.School,
                            Gold600,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.USTAZ) }
                        )
                        RimutStatCard(
                            "Jumlah Alumni",
                            alumniList.size.toString(),
                            "${alumniList.map { it.kotaDomisili }.filter { it.isNotBlank() }.distinct().size} kota sebaran",
                            Icons.Outlined.WorkspacePremium,
                            StatusInfo,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.ALUMNI) }
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard(
                            "Jumlah Jama'ah",
                            jamaahList.size.toString(),
                            "${jamaahList.map { it.kelompokMajelis }.filter { it.isNotBlank() }.distinct().size} majelis • ${kirimanList.count { it.status == "Menunggu" }} kiriman menunggu",
                            Icons.Outlined.Diversity3,
                            Emerald600,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.JAMAAH) }
                        )
                        RimutStatCard(
                            "Izin Menunggu",
                            perizinanList.count { it.status == "Menunggu" }.toString(),
                            "${absensiList.count { it.status == "Hadir" }} hadir hari ini",
                            Icons.Outlined.Badge,
                            StatusWarning,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.PERIZINAN) }
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RimutStatCard(
                            "Belum Ada Wali",
                            waliSync.unsyncedSantriCount.toString(),
                            "Perlu sinkronisasi NIS/HP",
                            Icons.Outlined.SyncProblem,
                            if (waliSync.unsyncedSantriCount > 0) StatusDanger else StatusSuccess,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.PENGGUNA) }
                        )
                        RimutStatCard(
                            "Kiriman Menunggu",
                            kirimanList.count { it.status == "Menunggu" }.toString(),
                            "Verifikasi bendahara/admin",
                            Icons.Outlined.Payments,
                            Gold700,
                            Modifier.weight(1f).clickable { onNavigate(AppRoute.KIRIMAN_UANG) }
                        )
                    }
                }
            }
        }

        // Strict Fund Separation Summary (for Super Admin / Admin Terpadu / Pimpinan)
        if (role !in setOf(UserRole.WALI_SANTRI, UserRole.USTAZ, UserRole.ALUMNI, UserRole.JAMAAH)) {
            item {
                SectionHeader("Pemisahan Dana Wajib", "Keuangan Santri, Zakat, Shodaqoh & Operasional dicatat terpisah")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        FundMiniCard(
                            "Keuangan Santri",
                            keuanganSantriTotal,
                            FundSantri,
                            "Bulanan ${Formatters.formatRupiahCompact(santriBulananTotal)} • Jajan ${Formatters.formatRupiahCompact(santriJajanTotal)}"
                        ) {
                            onNavigate(AppRoute.KIRIMAN_UANG)
                        }
                    }
                    item {
                        FundMiniCard("Dana Zakat", saldoZakat, FundZakat, "${zakatReceipts.size} muzaki") {
                            onNavigate(AppRoute.ZAKAT)
                        }
                    }
                    item {
                        FundMiniCard("Dana Shodaqoh", saldoShodaqoh, FundShodaqoh, "${shodaqohReceipts.size} donasi") {
                            onNavigate(AppRoute.SHODAQOH)
                        }
                    }
                    item {
                        FundMiniCard("Operasional", opsSaldo, FundOperasional, "Masuk ${Formatters.formatRupiahCompact(opsMasuk)}") {
                            onNavigate(AppRoute.KEUANGAN)
                        }
                    }
                    item {
                        FundMiniCard(
                            "Pembangunan",
                            devSaldo,
                            FundPembangunan,
                            "Target ${if (devTarget > 0) "${(devMasuk * 100 / devTarget)}%" else "0%"}"
                        ) {
                            onNavigate(AppRoute.PEMBANGUNAN)
                        }
                    }
                }
            }

            if (RoleAccess.canViewKeuangan(role)) {
                item {
                    ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Grafik Arus Kas Operasional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Tunggakan: ${Formatters.formatRupiahCompact(tunggakanTotal)}", style = MaterialTheme.typography.labelSmall, color = StatusDanger)
                            }
                            BarMetricChart(
                                items = listOf(
                                    "Pemasukan" to opsMasuk.toFloat(),
                                    "Pengeluaran" to opsKeluar.toFloat(),
                                    "Saldo Kas" to opsSaldo.coerceAtLeast(0L).toFloat()
                                ),
                                colors = listOf(StatusSuccess, StatusDanger, Emerald700)
                            )
                        }
                    }
                }
            }
        }

        // Adaptive Main Module Grid (3 cols compact / 4 cols expanded)
        item {
            SectionHeader("Modul Utama MY RIMUT", "Navigasi cepat ke seluruh layanan pesantren")
        }
        item {
            val canViewPustakaAndKalkulator = RoleAccess.canViewPustakaAndKalkulator(
                role = role,
                isAlsoUstaz = cloudProfile?.isAlsoUstaz == true
            )
            val shortcuts = when (role) {
                UserRole.WALI_SANTRI -> listOfNotNull(
                    QuickShortcut("Kirim Uang", Icons.Outlined.Payments, StatusSuccess, AppRoute.KIRIMAN_UANG),
                    QuickShortcut("Penilaian", Icons.Outlined.Grading, Gold600, AppRoute.PENILAIAN),
                    QuickShortcut("Tagihan", Icons.Outlined.ReceiptLong, StatusDanger, AppRoute.KEUANGAN),
                    QuickShortcut("Pengumuman", Icons.Outlined.Campaign, Emerald800, AppRoute.PENGUMUMAN),
                    QuickShortcut("Al-Qur'an", Icons.Outlined.ImportContacts, Emerald900, AppRoute.AL_QURAN),
                    QuickShortcut("Maulid & Qosidah", Icons.Outlined.HistoryEdu, Gold700, AppRoute.BARZANJI),
                    QuickShortcut("Tawassul & Tahlil", Icons.Outlined.MenuBook, Emerald800, AppRoute.TAHLIL),
                    QuickShortcut("Sholawat", Icons.Outlined.AutoAwesome, Gold600, AppRoute.SHOLAWAT),
                    QuickShortcut("Jadwal Sholat", Icons.Outlined.Mosque, Gold700, AppRoute.JADWAL_SHOLAT),
                    QuickShortcut("Kitab Anak", Icons.Outlined.MenuBook, Emerald700, AppRoute.KITAB_KUNING),
                    QuickShortcut("Absensi Anak", Icons.Outlined.FactCheck, StatusInfo, AppRoute.ABSENSI),
                    if (canViewPustakaAndKalkulator) QuickShortcut("Pustaka Kitab", Icons.Outlined.LocalLibrary, Emerald900, AppRoute.PUSTAKA_KITAB) else null,
                    if (canViewPustakaAndKalkulator) QuickShortcut("Kalkulator", Icons.Outlined.Calculate, Gold700, AppRoute.KALKULATOR_SYARIAH) else null,
                    QuickShortcut("Kajian", Icons.Outlined.AutoStories, Emerald600, AppRoute.KAJIAN_ISLAMI)
                )
                UserRole.ALUMNI -> listOfNotNull(
                    QuickShortcut("Kirim Dana", Icons.Outlined.Payments, StatusSuccess, AppRoute.KIRIMAN_UANG),
                    QuickShortcut("Alumni", Icons.Outlined.WorkspacePremium, Emerald800, AppRoute.ALUMNI),
                    QuickShortcut("Pembangunan", Icons.Outlined.AccountBalance, FundPembangunan, AppRoute.PEMBANGUNAN),
                    QuickShortcut("Pengumuman", Icons.Outlined.Campaign, Emerald700, AppRoute.PENGUMUMAN),
                    QuickShortcut("Al-Qur'an", Icons.Outlined.ImportContacts, Emerald900, AppRoute.AL_QURAN),
                    QuickShortcut("Maulid & Qosidah", Icons.Outlined.HistoryEdu, Gold700, AppRoute.BARZANJI),
                    if (canViewPustakaAndKalkulator) QuickShortcut("Pustaka Kitab", Icons.Outlined.LocalLibrary, Emerald900, AppRoute.PUSTAKA_KITAB) else null,
                    if (canViewPustakaAndKalkulator) QuickShortcut("Kalkulator", Icons.Outlined.Calculate, Gold700, AppRoute.KALKULATOR_SYARIAH) else null,
                    QuickShortcut("Jadwal Sholat", Icons.Outlined.Mosque, Gold600, AppRoute.JADWAL_SHOLAT),
                    QuickShortcut("Tawassul & Tahlil", Icons.Outlined.MenuBook, Emerald800, AppRoute.TAHLIL),
                    QuickShortcut("Sholawat", Icons.Outlined.AutoAwesome, Gold600, AppRoute.SHOLAWAT),
                    QuickShortcut("Kajian Islami", Icons.Outlined.AutoStories, Emerald600, AppRoute.KAJIAN_ISLAMI),
                    QuickShortcut("Quotes", Icons.Outlined.FormatQuote, Gold700, AppRoute.QUOTES),
                    QuickShortcut("Agenda", Icons.Outlined.Event, StatusInfo, AppRoute.KEGIATAN)
                )
                UserRole.JAMAAH -> listOfNotNull(
                    QuickShortcut("Kirim Dana", Icons.Outlined.Payments, StatusSuccess, AppRoute.KIRIMAN_UANG),
                    QuickShortcut("Jama'ah", Icons.Outlined.Diversity3, Emerald800, AppRoute.JAMAAH),
                    QuickShortcut("Pembangunan", Icons.Outlined.AccountBalance, FundPembangunan, AppRoute.PEMBANGUNAN),
                    QuickShortcut("Pengumuman", Icons.Outlined.Campaign, Emerald700, AppRoute.PENGUMUMAN),
                    QuickShortcut("Al-Qur'an", Icons.Outlined.ImportContacts, Emerald900, AppRoute.AL_QURAN),
                    QuickShortcut("Maulid & Qosidah", Icons.Outlined.HistoryEdu, Gold700, AppRoute.BARZANJI),
                    if (canViewPustakaAndKalkulator) QuickShortcut("Pustaka Kitab", Icons.Outlined.LocalLibrary, Emerald900, AppRoute.PUSTAKA_KITAB) else null,
                    if (canViewPustakaAndKalkulator) QuickShortcut("Kalkulator", Icons.Outlined.Calculate, Gold700, AppRoute.KALKULATOR_SYARIAH) else null,
                    QuickShortcut("Jadwal Sholat", Icons.Outlined.Mosque, Gold600, AppRoute.JADWAL_SHOLAT),
                    QuickShortcut("Tawassul & Tahlil", Icons.Outlined.MenuBook, Emerald800, AppRoute.TAHLIL),
                    QuickShortcut("Sholawat", Icons.Outlined.AutoAwesome, Gold600, AppRoute.SHOLAWAT),
                    QuickShortcut("Kajian Islami", Icons.Outlined.AutoStories, Emerald600, AppRoute.KAJIAN_ISLAMI),
                    QuickShortcut("Quotes", Icons.Outlined.FormatQuote, Gold700, AppRoute.QUOTES),
                    QuickShortcut("Agenda", Icons.Outlined.Event, StatusInfo, AppRoute.KEGIATAN)
                )
                else -> listOfNotNull(
                    QuickShortcut("Al-Qur'an", Icons.Outlined.ImportContacts, Emerald900, AppRoute.AL_QURAN),
                    QuickShortcut("Maulid & Qosidah", Icons.Outlined.HistoryEdu, Gold700, AppRoute.BARZANJI),
                    if (canViewPustakaAndKalkulator) QuickShortcut("Pustaka Kitab", Icons.Outlined.LocalLibrary, Emerald800, AppRoute.PUSTAKA_KITAB) else null,
                    if (canViewPustakaAndKalkulator) QuickShortcut("Kalkulator", Icons.Outlined.Calculate, Gold600, AppRoute.KALKULATOR_SYARIAH) else null,
                    QuickShortcut("Pengumuman", Icons.Outlined.Campaign, Emerald800, AppRoute.PENGUMUMAN),
                    QuickShortcut("Jadwal Sholat", Icons.Outlined.Mosque, Gold600, AppRoute.JADWAL_SHOLAT),
                    QuickShortcut("Tawassul & Tahlil", Icons.Outlined.MenuBook, Emerald800, AppRoute.TAHLIL),
                    QuickShortcut("Sholawat", Icons.Outlined.AutoAwesome, Gold600, AppRoute.SHOLAWAT),
                    if (RoleAccess.canViewKirimanUang(role)) QuickShortcut("Kirim Uang", Icons.Outlined.Payments, StatusSuccess, AppRoute.KIRIMAN_UANG) else null,
                    if (RoleAccess.canViewPenilaian(role)) QuickShortcut("Penilaian", Icons.Outlined.Grading, Gold700, AppRoute.PENILAIAN) else null,
                    QuickShortcut("Kitab Kuning", Icons.Outlined.MenuBook, Emerald700, AppRoute.KITAB_KUNING),
                    QuickShortcut("Absensi", Icons.Outlined.FactCheck, Emerald600, AppRoute.ABSENSI),
                    if (RoleAccess.canViewAlumni(role)) QuickShortcut("Alumni", Icons.Outlined.WorkspacePremium, StatusInfo, AppRoute.ALUMNI) else null,
                    if (RoleAccess.canViewJamaah(role)) QuickShortcut("Jama'ah", Icons.Outlined.Diversity3, Emerald600, AppRoute.JAMAAH) else null,
                    QuickShortcut("Pembangunan", Icons.Outlined.AccountBalance, FundPembangunan, AppRoute.PEMBANGUNAN),
                    QuickShortcut("Zakat", Icons.Outlined.VolunteerActivism, FundZakat, AppRoute.ZAKAT),
                    QuickShortcut("Shodaqoh", Icons.Outlined.CardGiftcard, FundShodaqoh, AppRoute.SHODAQOH),
                    if (RoleAccess.canExploreAllData(role)) QuickShortcut("Eksplorasi", Icons.Outlined.ManageSearch, Emerald900, AppRoute.EKSPLORASI_DATA) else null,
                    QuickShortcut("Laporan PDF", Icons.Outlined.PictureAsPdf, StatusDanger, AppRoute.LAPORAN)
                )
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val cols = if (maxWidth >= 600.dp) 4 else 3
                val rows = shortcuts.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { sc ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 92.dp)
                                        .testTag("dashboard_module_${sc.route.name.lowercase()}")
                                        .clickable { onNavigate(sc.route) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(sc.color.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(sc.icon, contentDescription = sc.label, tint = sc.color, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            sc.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Daily Quote Spotlight
        quotes.firstOrNull()?.let { todayQuote ->
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppRoute.QUOTES) }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (todayQuote.imageUri.isNotBlank()) {
                            AsyncImage(
                                model = todayQuote.imageUri,
                                contentDescription = "Quotes Islami Hari Ini",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Emerald950.copy(alpha = 0.62f))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_quotes_bg),
                                contentDescription = "Quotes Islami Hari Ini",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("QUOTES ISLAMI HARI INI", style = MaterialTheme.typography.labelSmall, color = Gold200)
                            Text(
                                "“${todayQuote.kutipan}”",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "— ${todayQuote.sumber} (${todayQuote.referensi})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald100
                            )
                        }
                    }
                }
            }
        }

        // Latest Announcements (filtered to current user audience)
        item {
            SectionHeader("Pengumuman Terbaru", actionLabel = "Lihat Semua") { onNavigate(AppRoute.PENGUMUMAN) }
        }
        if (visiblePengumuman.isEmpty()) {
            item {
                OutlinedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Belum ada pengumuman untuk peran Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(visiblePengumuman.take(2), key = { "pengumuman_${it.id}" }) { info ->
                val targets = remember(info.targetPenerima) {
                    com.example.data.cloud.CloudPayloadMapper.parsePengumumanTargets(info.targetPenerima)
                }
                OutlinedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(info.judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            targets.forEach { target ->
                                StatusPill(target, Emerald50, Emerald800)
                            }
                        }
                        Text(info.isi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${Formatters.formatShortDateId(info.tanggal)} • ${info.pembuat}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Latest Article teaser
        articles.firstOrNull()?.let { art ->
            item {
                SectionHeader("Artikel Mini Pilihan", actionLabel = "Kajian Islami") { onNavigate(AppRoute.KAJIAN_ISLAMI) }
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppRoute.KAJIAN_ISLAMI) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(art.kategori, style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.SemiBold)
                        Text(art.judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${art.penulis} • ${art.estimasiMenit} menit baca", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

private data class QuickShortcut(val label: String, val icon: ImageVector, val color: Color, val route: AppRoute)

@Composable
private fun FundMiniCard(
    title: String,
    saldo: Long,
    accent: Color,
    subtitle: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(172.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                Formatters.formatRupiahCompact(saldo),
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
