package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.Perizinan
import com.example.util.NotificationHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Local BroadcastReceiver for automatic return-deadline notifications on approved santri permits.
 * Schedules two reminders per approved permit:
 *  - 1 hour before expected return time (reqCode = id * 10 + 1)
 *  - At the exact expected return deadline (reqCode = id * 10 + 2)
 */
class PerizinanReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Pengingat Batas Kembali Santri"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Mohon periksa status kepulangan santri di MY RIMUT."
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 41000)
        NotificationHelper.postNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_PERIZINAN,
            notificationId = notifId,
            title = title,
            body = body
        )
    }

    companion object {
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_BODY = "extra_body"
        private const val EXTRA_NOTIF_ID = "extra_notif_id"
        private const val BASE_REQ_OFFSET = 40000
        private const val ONE_HOUR_MS = 60L * 60L * 1000L

        fun scheduleForPerizinan(context: Context, item: Perizinan) {
            if (item.id <= 0) return
            NotificationHelper.ensureChannels(context)
            val deadlineMillis = parseDateTimeMillis(item.tanggalKembali, item.jamKembali) ?: return
            val now = System.currentTimeMillis()
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

            // Cancel previous reminders for this permit before re-scheduling
            cancelForPerizinan(context, item.id)

            val oneHourBefore = deadlineMillis - ONE_HOUR_MS
            if (oneHourBefore > now + 5_000L) {
                scheduleSingle(
                    context = context,
                    am = am,
                    reqCode = reqCodeBefore(item.id),
                    triggerAtMillis = oneHourBefore,
                    title = "1 Jam Menuju Batas Kembali — ${item.santriNama}",
                    body = "Santri ${item.santriNama} dijadwalkan kembali pukul ${item.jamKembali} (${item.tanggalKembali}). PJ: ${item.penanggungJawab}."
                )
            }
            if (deadlineMillis > now + 5_000L) {
                scheduleSingle(
                    context = context,
                    am = am,
                    reqCode = reqCodeExact(item.id),
                    triggerAtMillis = deadlineMillis,
                    title = "Batas Kembali Santri — ${item.santriNama}",
                    body = "Waktu izin ${item.santriNama} berakhir (${item.tanggalKembali} ${item.jamKembali}). Mohon konfirmasi kepulangan."
                )
            }
        }

        fun cancelForPerizinan(context: Context, perizinanId: Int) {
            if (perizinanId <= 0) return
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            cancelSingle(context, am, reqCodeBefore(perizinanId))
            cancelSingle(context, am, reqCodeExact(perizinanId))
        }

        private fun reqCodeBefore(id: Int): Int = BASE_REQ_OFFSET + id * 10 + 1
        private fun reqCodeExact(id: Int): Int = BASE_REQ_OFFSET + id * 10 + 2

        private fun scheduleSingle(
            context: Context,
            am: AlarmManager,
            reqCode: Int,
            triggerAtMillis: Long,
            title: String,
            body: String
        ) {
            val intent = Intent(context, PerizinanReminderReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_NOTIF_ID, reqCode)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }

        private fun cancelSingle(context: Context, am: AlarmManager, reqCode: Int) {
            val intent = Intent(context, PerizinanReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        }

        /** Parses ISO date (yyyy-MM-dd) and time (HH:mm) into local epoch millis; null if malformed. */
        fun parseDateTimeMillis(dateIso: String, timeHm: String): Long? {
            val dateParts = dateIso.trim().split("-")
            if (dateParts.size != 3) return null
            val year = dateParts[0].toIntOrNull() ?: return null
            val month = dateParts[1].toIntOrNull() ?: return null
            val day = dateParts[2].toIntOrNull() ?: return null
            if (month !in 1..12 || day !in 1..31) return null

            val cleanTime = timeHm.trim().replace(".", ":")
            val timeParts = cleanTime.split(":")
            val hour = timeParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 16
            val minute = timeParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

            val cal = Calendar.getInstance().apply {
                isLenient = false
                clear()
                set(year, month - 1, day, hour, minute, 0)
            }
            return runCatching { cal.timeInMillis }.getOrNull()
        }

        /**
         * Returns inclusive day count for a permit span (e.g., 2026-12-28 to 2026-12-28 = 1 hari,
         * 2026-12-28 to 2026-12-30 = 3 hari). Safe on malformed or reversed dates (returns >= 1).
         */
        fun durationDaysInclusive(startIso: String, endIso: String): Int {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            return try {
                val start = sdf.parse(startIso.trim()) ?: return 1
                val end = sdf.parse(endIso.trim()) ?: return 1
                val diffMs = end.time - start.time
                if (diffMs < 0L) 1 else TimeUnit.MILLISECONDS.toDays(diffMs).toInt() + 1
            } catch (_: Exception) {
                1
            }
        }

        /**
         * True when [dayIso] falls within [startIso]..[endIso] inclusive (handles swapped/single-day safely).
         */
        fun isDateWithinRange(dayIso: String, startIso: String, endIso: String): Boolean {
            val d = dayIso.trim()
            val s = startIso.trim()
            val e = endIso.trim().ifBlank { s }
            if (d.length < 10 || s.length < 10) return false
            val lo = if (s <= e) s else e
            val hi = if (s <= e) e else s
            return d in lo..hi
        }
    }
}
