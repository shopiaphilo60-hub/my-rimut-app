package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.data.model.Santri
import com.example.data.model.UserRole
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.viewmodel.MainViewModel

/**
 * Reusable global Active Child Switcher bar for multi-child Wali Santri accounts.
 * Selecting a child updates MainViewModel.selectedChildId so Dashboard, Tagihan,
 * Kiriman Uang, Nilai, Absensi, Perizinan, Pembinaan, and Hafalan stay strictly per-child.
 */
@Composable
fun WaliChildSwitcherBar(
    vm: MainViewModel,
    santriList: List<Santri>,
    modifier: Modifier = Modifier,
    allowAllOption: Boolean = false
) {
    val role by vm.currentRole.collectAsState()
    if (role != UserRole.WALI_SANTRI) return

    val linkedIds = vm.linkedSantriIdsForCurrent()
    val children = remember(santriList, linkedIds) {
        santriList.filter { it.id in linkedIds }
    }
    if (children.isEmpty()) return

    val selectedId by vm.selectedChildId.collectAsState()
    val effectiveSelectedId = when {
        selectedId != null && children.any { it.id == selectedId } -> selectedId
        allowAllOption && selectedId == null -> null
        else -> children.first().id
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("wali_child_switcher_bar")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FamilyRestroom,
                    contentDescription = null,
                    tint = Emerald700,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (children.size > 1) "Anak Aktif (${children.size} santri terpisah)" else "Data Santri Aktif",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (allowAllOption && children.size > 1) {
                    FilterChip(
                        selected = effectiveSelectedId == null,
                        onClick = { vm.selectActiveChild(null) },
                        label = { Text("Semua (${children.size})") },
                        leadingIcon = if (effectiveSelectedId == null) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("child_chip_all")
                    )
                }
                children.forEach { child ->
                    val isSelected = effectiveSelectedId == child.id
                    val shortName = child.namaLengkap.split(" ").take(2).joinToString(" ")
                    FilterChip(
                        selected = isSelected,
                        onClick = { vm.selectActiveChild(child.id) },
                        label = { Text("$shortName • ${child.kelas}") },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else {
                            { Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("child_chip_${child.nis}")
                    )
                }
            }
        }
    }
}

/**
 * Reusable compact dual-affiliation selector for Wali Santri who are also Alumni and/or Jama'ah.
 * Strictly data-only: app role and features remain locked to WALI_SANTRI.
 */
@Composable
fun WaliDualAffiliationFormSection(
    isAlsoAlumni: Boolean,
    onAlsoAlumniChange: (Boolean) -> Unit,
    alumniTahunLulus: String,
    onAlumniTahunLulusChange: (String) -> Unit,
    alumniAngkatan: String,
    onAlumniAngkatanChange: (String) -> Unit,
    alumniKota: String,
    onAlumniKotaChange: (String) -> Unit,
    isAlsoJamaah: Boolean,
    onAlsoJamaahChange: (Boolean) -> Unit,
    jamaahMajelis: String,
    onJamaahMajelisChange: (String) -> Unit,
    jamaahTahunBergabung: String,
    onJamaahTahunBergabungChange: (String) -> Unit,
    jamaahKota: String,
    onJamaahKotaChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Outlined.Groups,
                    contentDescription = null,
                    tint = Emerald800,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    "Status Keterhubungan Tambahan (Pendataan Saja)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Emerald900
                )
            }
            Text(
                "Jika Anda juga Alumni atau Jama'ah, centang di bawah agar tercatat di direktori & laporan. Hak akses dan menu aplikasi Anda tetap sebagai Wali Santri.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Alumni Checkbox + compact form
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Checkbox(
                    checked = isAlsoAlumni,
                    onCheckedChange = onAlsoAlumniChange,
                    modifier = Modifier.testTag("dual_also_alumni_cb")
                )
                Text(
                    "Saya juga Alumni Pesantren",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            AnimatedVisibility(visible = isAlsoAlumni) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = alumniTahunLulus,
                            onValueChange = { onAlumniTahunLulusChange(it.filter(Char::isDigit).take(4)) },
                            label = { Text("Tahun Lulus") },
                            placeholder = { Text("2018") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("dual_alumni_year_input")
                        )
                        OutlinedTextField(
                            value = alumniAngkatan,
                            onValueChange = onAlumniAngkatanChange,
                            label = { Text("Angkatan") },
                            placeholder = { Text("Angkatan 2018") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f).testTag("dual_alumni_angkatan_input")
                        )
                    }
                    OutlinedTextField(
                        value = alumniKota,
                        onValueChange = onAlumniKotaChange,
                        label = { Text("Kota Domisili Alumni") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dual_alumni_kota_input")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Jama'ah Checkbox + compact form
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Checkbox(
                    checked = isAlsoJamaah,
                    onCheckedChange = onAlsoJamaahChange,
                    modifier = Modifier.testTag("dual_also_jamaah_cb")
                )
                Text(
                    "Saya juga Jama'ah Majelis",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            AnimatedVisibility(visible = isAlsoJamaah) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jamaahMajelis,
                        onValueChange = onJamaahMajelisChange,
                        label = { Text("Kelompok Majelis") },
                        placeholder = { Text("Majelis Ta'lim Ahad Pagi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dual_jamaah_majelis_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = jamaahTahunBergabung,
                            onValueChange = { onJamaahTahunBergabungChange(it.filter(Char::isDigit).take(4)) },
                            label = { Text("Tahun Gabung") },
                            placeholder = { Text("2022") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("dual_jamaah_year_input")
                        )
                        OutlinedTextField(
                            value = jamaahKota,
                            onValueChange = onJamaahKotaChange,
                            label = { Text("Kota Domisili") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f).testTag("dual_jamaah_kota_input")
                        )
                    }
                }
            }
        }
    }
}
