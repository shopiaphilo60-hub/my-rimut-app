package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bahtsul.ui.BahtsulAccessDeniedView
import com.example.data.cloud.CloudUserProfile
import com.example.data.kalkulator.*
import com.example.data.model.RoleAccess
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KalkulatorSyariahScreen(
    vm: MainViewModel,
    role: UserRole,
    cloudProfile: CloudUserProfile?
) {
    // Strictly hidden and blocked for Wali Santri & Jama'ah (unless dual role Ustaz)
    if (!RoleAccess.canViewPustakaAndKalkulator(role, cloudProfile?.isAlsoUstaz == true)) {
        BahtsulAccessDeniedView(roleLabel = role.label)
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Zakat", "Waris (Faraid)")

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("kalkulator_tab_$idx")
                    )
                }
            }
        }
        if (selectedTab == 0) ZakatCalculatorTab(vm) else FaraidCalculatorTab(vm)
    }
}

@Composable
private fun ZakatCalculatorTab(vm: MainViewModel) {
    val context = LocalContext.current
    var type by remember { mutableStateOf(ZakatType.MAAL) }
    var hargaEmas by remember { mutableStateOf("1400000") }
    var hargaPerak by remember { mutableStateOf("18000") }
    var hargaBeras by remember { mutableStateOf("15000") }
    var sudahHaul by remember { mutableStateOf(true) }

    var inputA by remember { mutableStateOf("150000000") }
    var inputB by remember { mutableStateOf("0") }
    var inputC by remember { mutableStateOf("0") }
    var inputD by remember { mutableStateOf("0") }
    var isGabah by remember { mutableStateOf(true) }
    var irigasiBerbayar by remember { mutableStateOf(false) }

    val result = remember(type, hargaEmas, hargaPerak, hargaBeras, sudahHaul, inputA, inputB, inputC, inputD, isGabah, irigasiBerbayar) {
        val emasRp = hargaEmas.filter { it.isDigit() }.toLongOrNull() ?: 1_400_000L
        val perakRp = hargaPerak.filter { it.isDigit() }.toLongOrNull() ?: 18_000L
        val berasRp = hargaBeras.filter { it.isDigit() }.toLongOrNull() ?: 15_000L
        val aLong = inputA.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val bLong = inputB.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val cLong = inputC.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val dLong = inputD.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val aDouble = inputA.replace(',', '.').toDoubleOrNull() ?: 0.0
        val bDouble = inputB.replace(',', '.').toDoubleOrNull() ?: 0.0

        when (type) {
            ZakatType.MAAL -> ZakatCalculator.calculateMaal(aLong, bLong, emasRp, sudahHaul)
            ZakatType.EMAS_PERAK -> ZakatCalculator.calculateEmasPerak(aDouble, bDouble, emasRp, perakRp, sudahHaul)
            ZakatType.PROFESI -> ZakatCalculator.calculateProfesi(aLong, bLong, emasRp)
            ZakatType.PERDAGANGAN -> ZakatCalculator.calculatePerdagangan(aLong, bLong, cLong, dLong, emasRp, sudahHaul)
            ZakatType.PERTANIAN -> ZakatCalculator.calculatePertanian(aDouble, isGabah, irigasiBerbayar, berasRp)
            ZakatType.FITRAH -> ZakatCalculator.calculateFitrah(aLong.toInt(), berasRp)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IbadahHeroBanner(
                eyebrow = "Kalkulator Syariah • Fiqh Syafi'iyah",
                title = "Hitung Zakat Lengkap",
                subtitle = "Maal, emas/perak, penghasilan, perdagangan, pertanian & fitrah lengkap dengan nishab, haul, dan dalil."
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ZakatType.entries.forEach { zt ->
                    FilterChip(
                        selected = type == zt,
                        onClick = {
                            type = zt
                            inputA = when (zt) {
                                ZakatType.MAAL -> "150000000"
                                ZakatType.EMAS_PERAK -> "100"
                                ZakatType.PROFESI -> "12000000"
                                ZakatType.PERDAGANGAN -> "120000000"
                                ZakatType.PERTANIAN -> "1000"
                                ZakatType.FITRAH -> "4"
                            }
                            inputB = "0"; inputC = "0"; inputD = "0"
                        },
                        label = { Text(zt.label.substringBefore(" (")) }
                    )
                }
            }
        }
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(type.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    when (type) {
                        ZakatType.MAAL -> {
                            NumField("Total Harta / Tabungan (Rp)", inputA) { inputA = it }
                            NumField("Hutang Jatuh Tempo (Rp)", inputB) { inputB = it }
                            NumField("Harga Emas per Gram (Rp)", hargaEmas) { hargaEmas = it }
                            HaulSwitch(sudahHaul) { sudahHaul = it }
                        }
                        ZakatType.EMAS_PERAK -> {
                            NumField("Berat Emas Murni (gram)", inputA) { inputA = it }
                            NumField("Berat Perak Murni (gram)", inputB) { inputB = it }
                            NumField("Harga Emas per Gram (Rp)", hargaEmas) { hargaEmas = it }
                            NumField("Harga Perak per Gram (Rp)", hargaPerak) { hargaPerak = it }
                            HaulSwitch(sudahHaul) { sudahHaul = it }
                        }
                        ZakatType.PROFESI -> {
                            NumField("Penghasilan per Bulan (Rp)", inputA) { inputA = it }
                            NumField("Kebutuhan Pokok / Hutang Bulanan (Rp)", inputB) { inputB = it }
                            NumField("Harga Emas per Gram (Rp)", hargaEmas) { hargaEmas = it }
                        }
                        ZakatType.PERDAGANGAN -> {
                            NumField("Modal & Nilai Stok Barang (Rp)", inputA) { inputA = it }
                            NumField("Keuntungan Bersih (Rp)", inputB) { inputB = it }
                            NumField("Piutang Lancar (Rp)", inputC) { inputC = it }
                            NumField("Hutang Jatuh Tempo (Rp)", inputD) { inputD = it }
                            NumField("Harga Emas per Gram (Rp)", hargaEmas) { hargaEmas = it }
                            HaulSwitch(sudahHaul) { sudahHaul = it }
                        }
                        ZakatType.PERTANIAN -> {
                            NumField("Hasil Panen Bersih (kg)", inputA) { inputA = it }
                            NumField("Harga Jual per kg (Rp)", hargaBeras) { hargaBeras = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = isGabah, onClick = { isGabah = true }, label = { Text("Gabah (653 kg)") })
                                FilterChip(selected = !isGabah, onClick = { isGabah = false }, label = { Text("Beras (520 kg)") })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Irigasi berbayar / pompa (5%)", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = irigasiBerbayar, onCheckedChange = { irigasiBerbayar = it })
                            }
                        }
                        ZakatType.FITRAH -> {
                            NumField("Jumlah Jiwa (Orang)", inputA) { inputA = it }
                            NumField("Harga Beras per kg (Rp)", hargaBeras) { hargaBeras = it }
                        }
                    }
                }
            }
        }
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (result.isWajib) Emerald50 else Gold50
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        result.statusTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (result.isWajib) Emerald900 else Gold700
                    )
                    Text(
                        result.zakatDisplayValue,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (result.isWajib) Emerald950 else InkDark
                    )
                    Text("Nishab: ${result.nishabDisplayValue} • ${result.assetSummary}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    HorizontalDivider()
                    Text("Penjelasan Perhitungan Ulama:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    result.explanationSteps.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Rujukan: ${result.dalilNote}", style = MaterialTheme.typography.labelSmall, color = Emerald800)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("Hasil Hitung ${result.type.label}")
                                    appendLine("Status: ${result.statusTitle}")
                                    appendLine("Zakat: ${result.zakatDisplayValue}")
                                    appendLine("Nishab: ${result.nishabDisplayValue}")
                                    result.explanationSteps.forEach { appendLine("- $it") }
                                    appendLine("Dalil: ${result.dalilNote}")
                                }
                                IbadahShareHelper.copyText(context, "Hasil Zakat", text)
                                vm.showMessage("Ringkasan zakat disalin.")
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Salin")
                        }
                        Button(
                            onClick = {
                                val text = "${result.type.label}: ${result.statusTitle} (${result.zakatDisplayValue}). ${result.dalilNote}"
                                IbadahShareHelper.shareText(context, result.type.label, text)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bagikan")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun FaraidCalculatorTab(vm: MainViewModel) {
    val context = LocalContext.current
    var tirkah by remember { mutableStateOf("120000000") }
    var tajhiz by remember { mutableStateOf("0") }
    var hutang by remember { mutableStateOf("0") }
    var wasiat by remember { mutableStateOf("0") }
    var gender by remember { mutableStateOf(PewarisGender.LAKI_LAKI) }

    var hasSpouse by remember { mutableStateOf(true) }
    var spouseCount by remember { mutableIntStateOf(1) }
    var sons by remember { mutableIntStateOf(1) }
    var daughters by remember { mutableIntStateOf(1) }
    var hasFather by remember { mutableStateOf(false) }
    var hasMother by remember { mutableStateOf(true) }
    var hasGrandfather by remember { mutableStateOf(false) }
    var hasGmMat by remember { mutableStateOf(false) }
    var hasGmPat by remember { mutableStateOf(false) }
    var fullBro by remember { mutableIntStateOf(0) }
    var fullSis by remember { mutableIntStateOf(0) }
    var patBro by remember { mutableIntStateOf(0) }
    var patSis by remember { mutableIntStateOf(0) }
    var matSib by remember { mutableIntStateOf(0) }

    var result by remember { mutableStateOf<FaraidResult?>(null) }
    var expandSteps by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IbadahHeroBanner(
                eyebrow = "Ilmu Faraid • Mazhab Syafi'i (Ar-Rahbiyah)",
                title = "Kalkulator Waris (Faraid)",
                subtitle = "Hitung otomatis Hijab, Asal Masalah, 'Aul, Radd (non-pasangan), Gharawain & penjelasan dalil."
            )
        }
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Data Harta Peninggalan (Tirkah)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    NumField("Total Harta Waris / Tirkah (Rp)", tirkah) { tirkah = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { NumField("Tajhiz/Makam", tajhiz) { tajhiz = it } }
                        Box(Modifier.weight(1f)) { NumField("Hutang", hutang) { hutang = it } }
                    }
                    NumField("Wasiat (dibatasi otomatis maks. 1/3 sisa)", wasiat) { wasiat = it }
                    Text("Jenis Kelamin Pewaris:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PewarisGender.entries.forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g; if (g == PewarisGender.PEREMPUAN) spouseCount = 1 }, label = { Text(g.label) })
                        }
                    }
                }
            }
        }
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("2. Pilih Ahli Waris yang Hidup", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ToggleRow(if (gender == PewarisGender.LAKI_LAKI) "Ada Istri" else "Ada Suami", hasSpouse) { hasSpouse = it }
                    if (hasSpouse && gender == PewarisGender.LAKI_LAKI) {
                        StepperRow("Jumlah Istri (1–4)", spouseCount, 1..4) { spouseCount = it }
                    }
                    StepperRow("Anak Laki-laki", sons, 0..15) { sons = it }
                    StepperRow("Anak Perempuan", daughters, 0..15) { daughters = it }
                    ToggleRow("Ayah", hasFather) { hasFather = it }
                    ToggleRow("Ibu", hasMother) { hasMother = it }
                    ToggleRow("Kakek (Bapak dari Bapak)", hasGrandfather) { hasGrandfather = it }
                    ToggleRow("Nenek dari Ibu", hasGmMat) { hasGmMat = it }
                    ToggleRow("Nenek dari Bapak", hasGmPat) { hasGmPat = it }
                    HorizontalDivider()
                    Text("Ahli Waris Kalalah (Saudara):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = InkMuted)
                    StepperRow("Saudara Laki-laki Kandung", fullBro, 0..15) { fullBro = it }
                    StepperRow("Saudara Perempuan Kandung", fullSis, 0..15) { fullSis = it }
                    StepperRow("Saudara Laki-laki Seayah", patBro, 0..15) { patBro = it }
                    StepperRow("Saudara Perempuan Seayah", patSis, 0..15) { patSis = it }
                    StepperRow("Saudara Seibu (L/P setara)", matSib, 0..15) { matSib = it }

                    Button(
                        onClick = {
                            result = FaraidEngine.calculate(
                                FaraidInput(
                                    totalTirkah = tirkah.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                    biayaTajhiz = tajhiz.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                    hutang = hutang.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                    wasiatDiminta = wasiat.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                    pewarisGender = gender,
                                    hasSpouse = hasSpouse,
                                    spouseCount = spouseCount,
                                    sons = sons,
                                    daughters = daughters,
                                    hasFather = hasFather,
                                    hasMother = hasMother,
                                    hasPaternalGrandfather = hasGrandfather,
                                    hasMaternalGrandmother = hasGmMat,
                                    hasPaternalGrandmother = hasGmPat,
                                    fullBrothers = fullBro,
                                    fullSisters = fullSis,
                                    paternalBrothers = patBro,
                                    paternalSisters = patSis,
                                    maternalSiblings = matSib
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("faraid_calculate_btn")
                    ) {
                        Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hitung Pembagian Waris (Syafi'iyah)")
                    }
                }
            }
        }

        result?.let { res ->
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Emerald50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Hasil Perhitungan Faraid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Emerald900)
                        Text(
                            "Harta Siap Bagi: Rp ${"%,d".format(res.hartaWarisBersih).replace(',', '.')}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(onClick = {}, label = { Text("Asal: ${res.asalMasalahAwal}→${res.asalMasalahAkhir}") })
                            if (res.isAul) AssistChip(onClick = {}, label = { Text("'Aul") })
                            if (res.isRadd) AssistChip(onClick = {}, label = { Text("Radd") })
                            if (res.isGharawain) AssistChip(onClick = {}, label = { Text("Gharawain") })
                        }
                        res.shares.forEach { row ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (row.isBlocked) SoftCream else PureWhite,
                                border = BorderStroke(1.dp, if (row.isBlocked) OutlineStone else Emerald100),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${row.heirLabel} (${row.count} org)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(row.shareLabel, style = MaterialTheme.typography.labelMedium, color = if (row.isBlocked) InkMuted else Emerald900, fontWeight = FontWeight.Bold)
                                    }
                                    if (!row.isBlocked) {
                                        Text(
                                            "Total: Rp ${"%,d".format(row.totalRupiah).replace(',', '.')} (${row.totalFraction.display()})" +
                                                if (row.count > 1) " • Per orang: Rp ${"%,d".format(row.perPersonRupiah).replace(',', '.')}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Emerald800
                                        )
                                    }
                                    Text(row.reason, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                }
                            }
                        }

                        if (res.baitulMalRemainderRupiah > 0L) {
                            Text(
                                "Sisa Baitul Mal: Rp ${"%,d".format(res.baitulMalRemainderRupiah).replace(',', '.')}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Gold700
                            )
                        }

                        TextButton(onClick = { expandSteps = !expandSteps }) {
                            Text(if (expandSteps) "Sembunyikan Penjelasan Ulama" else "Lihat Penjelasan & Langkah Ulama")
                        }
                        AnimatedVisibility(visible = expandSteps) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Langkah Perhitungan:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                res.explanationSteps.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                Spacer(Modifier.height(4.dp))
                                res.specialNotes.forEach { Text("Catatan: $it", style = MaterialTheme.typography.labelSmall, color = InkMuted) }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val txt = buildFaraidShareText(res)
                                    IbadahShareHelper.copyText(context, "Hasil Waris Faraid", txt)
                                    vm.showMessage("Ringkasan faraid disalin.")
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salin")
                            }
                            Button(
                                onClick = { IbadahShareHelper.shareText(context, "Pembagian Waris Faraid", buildFaraidShareText(res)) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Bagikan")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

private fun buildFaraidShareText(res: FaraidResult): String = buildString {
    appendLine("Ringkasan Pembagian Waris (Fiqh Syafi'iyah)")
    appendLine("Harta Siap Bagi: Rp ${"%,d".format(res.hartaWarisBersih).replace(',', '.')}")
    appendLine("Asal Masalah: ${res.asalMasalahAwal} -> ${res.asalMasalahAkhir}")
    res.shares.forEach { r ->
        appendLine("- ${r.heirLabel} (${r.count} org): ${r.shareLabel} | Rp ${"%,d".format(r.totalRupiah).replace(',', '.')}")
    }
    res.explanationSteps.forEach { appendLine("• $it") }
}

@Composable
private fun NumField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { c -> c.isDigit() || c == '.' || c == ',' }) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun HaulSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Sudah mencapai haul (1 tahun qamariyah)", style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun StepperRow(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (value > range.first) onChange(value - 1) }) {
                Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Kurangi $label")
            }
            Text("$value", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = { if (value < range.last) onChange(value + 1) }) {
                Icon(Icons.Outlined.AddCircleOutline, contentDescription = "Tambah $label")
            }
        }
    }
}
