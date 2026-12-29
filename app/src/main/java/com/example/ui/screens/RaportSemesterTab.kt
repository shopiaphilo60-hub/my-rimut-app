package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.HafalanKitab
import com.example.data.model.Kitab
import com.example.data.model.PenilaianSantri
import com.example.data.model.Santri
import com.example.data.raport.FanIlmuGradeRow
import com.example.data.raport.RaportSemesterEngine
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.semanticStatusColors
import com.example.ui.theme.*
import com.example.util.ExportHelper
import com.example.util.Formatters

@Composable
private fun raportPredikatColorPair(predikat: String): Pair<Color, Color> = when {
    predikat.startsWith("Mumtaz") -> StatusSuccessBg to StatusSuccess
    predikat.startsWith("Jayyid Jiddan") -> Emerald50 to Emerald800
    predikat.startsWith("Jayyid") -> StatusInfoBg to StatusInfo
    predikat.startsWith("Maqbul") -> StatusWarningBg to StatusWarning
    predikat.startsWith("Belum") -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    else -> StatusDangerBg to StatusDanger
}

/**
 * Adds the full Raport Semester (12 Fan Ilmu) section directly into the parent [LazyColumn].
 * Data is aggregated automatically from existing [PenilaianSantri] and [HafalanKitab] records.
 */
fun LazyListScope.raportSemesterTabItems(
    scopedSantri: List<Santri>,
    allEvaluations: List<PenilaianSantri>,
    allHafalan: List<HafalanKitab>,
    kitabCatalog: List<Kitab>,
    selectedSantriId: Int,
    onSelectSantri: (Int) -> Unit,
    selectedTahunAjaran: String,
    tahunAjaranOptions: List<String>,
    onSelectTahunAjaran: (String) -> Unit,
    selectedSemester: String,
    onSelectSemester: (String) -> Unit,
    onlyStudied: Boolean,
    onToggleOnlyStudied: (Boolean) -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    if (scopedSantri.isEmpty()) {
        item(key = "raport_empty_santri") {
            EmptyStateCard(
                "Belum Ada Data Santri",
                "Pilih atau tambahkan santri aktif terlebih dahulu untuk melihat Raport Semester 12 Fan Ilmu.",
                Icons.Outlined.School
            )
        }
        return
    }

    val activeSantri = scopedSantri.firstOrNull { it.id == selectedSantriId } ?: scopedSantri.first()
    val summary = RaportSemesterEngine.buildReport(
        santri = activeSantri,
        tahunAjaran = selectedTahunAjaran,
        semester = selectedSemester,
        allEvaluations = allEvaluations,
        allHafalan = allHafalan,
        kitabCatalog = kitabCatalog
    )
    val displayRows = if (onlyStudied) {
        summary.fanRows.filter { it.assessmentCount > 0 || it.isStudied }
    } else {
        summary.fanRows
    }

    item(key = "raport_controls_card") {
        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Filter Raport Semester",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                if (scopedSantri.size > 1) {
                    Text(
                        "Santri:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(scopedSantri, key = { "rp_s_${it.id}" }) { s ->
                            FilterChip(
                                selected = s.id == activeSantri.id,
                                onClick = { onSelectSantri(s.id) },
                                label = { Text(s.namaLengkap.split(" ").take(2).joinToString(" ")) },
                                modifier = Modifier.testTag("raport_santri_${s.id}")
                            )
                        }
                    }
                }

                Text(
                    "Tahun Ajaran:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tahunAjaranOptions, key = { "rp_ta_$it" }) { ta ->
                        FilterChip(
                            selected = ta == selectedTahunAjaran,
                            onClick = { onSelectTahunAjaran(ta) },
                            label = { Text(ta) },
                            modifier = Modifier.testTag("raport_ta_$ta")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Ganjil", "Genap").forEach { sem ->
                        FilterChip(
                            selected = selectedSemester == sem,
                            onClick = { onSelectSemester(sem) },
                            label = { Text("Semester $sem") },
                            modifier = Modifier.testTag("raport_sem_$sem")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !onlyStudied,
                        onClick = { onToggleOnlyStudied(false) },
                        label = { Text("Semua 12 Fan") },
                        modifier = Modifier.testTag("raport_mode_all12")
                    )
                    FilterChip(
                        selected = onlyStudied,
                        onClick = { onToggleOnlyStudied(true) },
                        label = { Text("Hanya yang Dikaji") },
                        modifier = Modifier.testTag("raport_mode_studied")
                    )
                }
            }
        }
    }

    item(key = "raport_header_card") {
        val avg = summary.semesterAverage
        val (pBg, pFg) = raportPredikatColorPair(summary.semesterPredikat)
        val context = LocalContext.current
        @Suppress("DEPRECATION")
        val clipboard = LocalClipboardManager.current

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Emerald900,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "RAPORT SEMESTER SANTRI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold200,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Pondok Pesantren Riyadlul Muttaqien",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                        Text(
                            "TA ${summary.tahunAjaran} • Semester ${summary.semester}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = avg?.toString() ?: "-",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Gold200
                            )
                            Text(
                                text = "Rata-rata",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            summary.santri.namaLengkap,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "NIS ${summary.santri.nis} • ${summary.santri.kelas} • ${summary.santri.kelompokKajian}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    StatusPill(summary.semesterPredikat, pBg, pFg)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Fan Dinilai", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${summary.assessedFanCount}/12 Fan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Total Penilaian", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${summary.totalAssessments} Data",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Hafalan Kitab", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${summary.hafalanSummary.size} Setor",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Gold200
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val text = RaportSemesterEngine.formatShareText(summary, onlyStudied)
                            ExportHelper.shareTextWhatsAppOrChooser(
                                context,
                                text,
                                "Bagikan Raport Semester ${summary.semester}"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = InkDark),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("raport_share_wa")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Bagikan raport ke WhatsApp", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan WA", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val text = RaportSemesterEngine.formatShareText(summary, onlyStudied)
                            clipboard.setText(AnnotatedString(text))
                            onCopiedMessage("Raport semester berhasil disalin.")
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("raport_copy_btn")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin teks raport", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Salin Raport")
                    }
                }
            }
        }
    }

    item(key = "raport_fan_header") {
        SectionHeader(
            if (onlyStudied) "Daftar Fan Ilmu yang Dikaji" else "Rekap Nilai 12 Fan Ilmu",
            "Nilai ditarik otomatis dari penilaian santri tanpa input ganda"
        )
    }

    if (displayRows.isEmpty()) {
        item(key = "raport_empty_fan") {
            EmptyStateCard(
                "Belum Ada Fan yang Dikaji",
                "Belum ada penilaian pada Semester ${summary.semester} ${summary.tahunAjaran}. Alihkan ke 'Semua 12 Fan' atau tambah penilaian di tab Penilaian.",
                Icons.Outlined.MenuBook
            )
        }
    } else {
        items(displayRows, key = { "rp_fan_${it.fanIlmu}" }) { row ->
            FanGradeCard(row)
        }
    }

    if (summary.avgAdab != null) {
        item(key = "raport_character_card") {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Rata-Rata 5 Aspek Pembinaan Karakter",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    RaportScoreBar("Adab & Akhlak", summary.avgAdab, Emerald700)
                    RaportScoreBar("Ibadah & Disiplin", summary.avgIbadah ?: 0, FundZakat)
                    RaportScoreBar("Keilmuan & Kitab", summary.avgAkademik ?: 0, FundPembangunan)
                    RaportScoreBar("Hafalan Kitab/Qur'an", summary.avgHafalan ?: 0, Gold600)
                    RaportScoreBar("Kebersihan & Mandiri", summary.avgKebersihan ?: 0, FundWakaf)
                }
            }
        }
    }

    if (summary.hafalanSummary.isNotEmpty()) {
        item(key = "raport_hafalan_card") {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Ringkasan Setoran Hafalan Kitab (${summary.hafalanSummary.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    summary.hafalanSummary.take(8).forEach { h ->
                        val (bg, fg) = semanticStatusColors(h.status)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(h.kitabNama, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${h.babBagian} • ${Formatters.formatShortDateId(h.tanggalSetoran)} • Nilai ${h.nilai}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(h.status, bg, fg)
                        }
                    }
                }
            }
        }
    }

    if (summary.latestCatatan.isNotBlank() || summary.latestTindakLanjut.isNotBlank()) {
        item(key = "raport_notes_card") {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Catatan Wali Kelas / Ustaz",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (summary.latestCatatan.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(10.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                summary.latestCatatan,
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald900,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (summary.latestTindakLanjut.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(10.dp), color = Gold50, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Tindak Lanjut: ${summary.latestTindakLanjut}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold700,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FanGradeCard(row: FanIlmuGradeRow) {
    val (bg, fg) = raportPredikatColorPair(row.predikat)
    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        row.fanIlmu,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        when {
                            row.kitabNames.isNotEmpty() -> row.kitabNames.joinToString(", ")
                            row.assessmentCount > 0 -> "${row.assessmentCount} penilaian tercatat"
                            else -> "Belum ada penilaian pada semester ini"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (row.averageScore != null) {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${row.averageScore}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                        StatusPill(row.predikat, bg, fg)
                    }
                } else {
                    StatusPill("Belum Dinilai", bg, fg)
                }
            }
            if (row.averageScore != null) {
                LinearProgressIndicator(
                    progress = { (row.averageScore.coerceIn(0, 100)) / 100f },
                    color = fg,
                    trackColor = bg,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
private fun RaportScoreBar(label: String, score: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.46f), maxLines = 1)
        LinearProgressIndicator(
            progress = { (score.coerceIn(0, 100)) / 100f },
            color = color,
            trackColor = color.copy(alpha = 0.14f),
            modifier = Modifier.weight(0.42f).height(7.dp).clip(RoundedCornerShape(4.dp))
        )
        Text(
            score.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.weight(0.12f)
        )
    }
}
