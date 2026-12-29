package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.Perizinan
import com.example.receiver.PerizinanReminderReceiver
import com.example.ui.theme.*
import com.example.util.Formatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val monthYearFormatterId: SimpleDateFormat
    get() = SimpleDateFormat("MMMM yyyy", Locale("in", "ID"))

private val isoDateFormatter: SimpleDateFormat
    get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

private val dayHeadersId = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

/**
 * Interactive monthly calendar displaying dots for santri permits spanning each day.
 * Built with java.util.Calendar to stay compatible with minSdk 24 without desugaring.
 */
@Composable
fun PerizinanMonthlyCalendarCard(
    permits: List<Perizinan>,
    selectedDateIso: String?,
    onSelectDate: (String?) -> Unit
) {
    val todayIso = remember { Formatters.todayIso() }
    var displayedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) } // 0-based

    val monthCal = remember(displayedYear, displayedMonth) {
        Calendar.getInstance().apply {
            clear()
            set(displayedYear, displayedMonth, 1)
        }
    }
    val monthTitle = remember(displayedYear, displayedMonth) {
        monthYearFormatterId.format(monthCal.time)
    }
    val firstDayOffset = remember(displayedYear, displayedMonth) {
        // Calendar.SUNDAY == 1 -> offset 0
        (monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    }
    val daysInMonth = remember(displayedYear, displayedMonth) {
        monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // Precompute status dot flags per day-of-month for the currently visible month
    val dotMap = remember(permits, displayedYear, displayedMonth) {
        val result = mutableMapOf<Int, MutableSet<String>>()
        val ymPrefix = String.format(Locale.US, "%04d-%02d", displayedYear, displayedMonth + 1)
        for (day in 1..daysInMonth) {
            val dayIso = "$ymPrefix-${String.format(Locale.US, "%02d", day)}"
            val matching = permits.filter { p ->
                PerizinanReminderReceiver.isDateWithinRange(dayIso, p.tanggalKeluar, p.tanggalKembali)
            }
            if (matching.isNotEmpty()) {
                val statuses = matching.map { it.status }.toMutableSet()
                result[day] = statuses
            }
        }
        result
    }

    ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (displayedMonth == 0) {
                            displayedMonth = 11
                            displayedYear -= 1
                        } else {
                            displayedMonth -= 1
                        }
                    },
                    modifier = Modifier.testTag("calendar_prev_month")
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Bulan sebelumnya")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ketuk tanggal untuk memfilter izin",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        if (displayedMonth == 11) {
                            displayedMonth = 0
                            displayedYear += 1
                        } else {
                            displayedMonth += 1
                        }
                    },
                    modifier = Modifier.testTag("calendar_next_month")
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Bulan berikutnya")
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeadersId.forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
            val weeks = totalCells / 7
            val ymPrefix = String.format(Locale.US, "%04d-%02d", displayedYear, displayedMonth + 1)

            for (week in 0 until weeks) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (dow in 0 until 7) {
                        val cellIndex = week * 7 + dow
                        val dayNum = cellIndex - firstDayOffset + 1
                        if (dayNum !in 1..daysInMonth) {
                            Spacer(modifier = Modifier.weight(1f).height(48.dp))
                        } else {
                            val dayIso = "$ymPrefix-${String.format(Locale.US, "%02d", dayNum)}"
                            val isSelected = selectedDateIso == dayIso
                            val isToday = todayIso == dayIso
                            val statuses = dotMap[dayNum].orEmpty()
                            val hasPending = "Menunggu" in statuses
                            val hasApproved = "Disetujui" in statuses || "Sudah Kembali" in statuses
                            val hasLate = "Terlambat Kembali" in statuses || "Ditolak" in statuses

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSelected -> Emerald700
                                            isToday -> Emerald50
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.dp, Emerald700, RoundedCornerShape(10.dp))
                                        } else Modifier
                                    )
                                    .clickable {
                                        onSelectDate(if (isSelected) null else dayIso)
                                    }
                                    .testTag("calendar_day_$dayIso"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> Color.White
                                            isToday -> Emerald900
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (statuses.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (hasPending) {
                                                Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) Gold200 else StatusWarning))
                                            }
                                            if (hasApproved) {
                                                Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) Color.White else StatusSuccess))
                                            }
                                            if (hasLate) {
                                                Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) Color(0xFFFFCDD2) else StatusDanger))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot("Menunggu", StatusWarning)
                    LegendDot("Disetujui", StatusSuccess)
                    LegendDot("Terlambat", StatusDanger)
                }
                if (selectedDateIso != null) {
                    TextButton(
                        onClick = { onSelectDate(null) },
                        modifier = Modifier.testTag("calendar_clear_filter")
                    ) {
                        Text("Tampilkan Semua")
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Clickable outlined button showing a formatted ISO date that launches Material 3 DatePickerDialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsoDatePickerField(
    label: String,
    dateIso: String,
    minDateIso: String? = null,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "date_picker_field"
) {
    var openPicker by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { openPicker = true },
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.heightIn(min = 48.dp).testTag(testTag),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.DateRange, contentDescription = label, modifier = Modifier.size(16.dp))
                Text(
                    text = Formatters.formatShortDateId(dateIso),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }

    if (openPicker) {
        val initialUtcMillis = remember(dateIso) { isoToUtcMidnightMillis(dateIso) }
        val minUtcMillis = remember(minDateIso) { minDateIso?.let { isoToUtcMidnightMillis(it) } }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return minUtcMillis == null || utcTimeMillis >= minUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { openPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val chosen = pickerState.selectedDateMillis
                    if (chosen != null) {
                        val utcIso = utcMillisToIso(chosen)
                        if (minDateIso != null && utcIso < minDateIso) {
                            onDateSelected(minDateIso)
                        } else {
                            onDateSelected(utcIso)
                        }
                    }
                    openPicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { openPicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun isoToUtcMidnightMillis(iso: String): Long {
    val parts = iso.trim().split("-")
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    if (parts.size == 3) {
        val y = parts[0].toIntOrNull() ?: 2026
        val m = (parts[1].toIntOrNull() ?: 1) - 1
        val d = parts[2].toIntOrNull() ?: 1
        cal.set(y, m, d, 0, 0, 0)
    } else {
        cal.timeInMillis = System.currentTimeMillis()
    }
    return cal.timeInMillis
}

private fun utcMillisToIso(utcMillis: Long): String {
    val fmt = isoDateFormatter.apply { timeZone = TimeZone.getTimeZone("UTC") }
    return fmt.format(Date(utcMillis))
}
