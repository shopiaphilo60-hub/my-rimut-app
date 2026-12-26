package com.example.receiver

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.PersonalPrayerSettings
import com.example.util.AdzanToneOptions
import com.example.util.Formatters
import com.example.util.PrayerTimeCalculator
import java.util.Calendar
import java.util.TimeZone

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Sholat"
        val city = intent.getStringExtra(EXTRA_CITY) ?: "Lokasi Anda"
        val soundMode = AdzanToneOptions.normalize(
            intent.getStringExtra(EXTRA_SOUND_MODE) ?: AdzanToneOptions.ADZAN_MAKKAH
        )
        val customAdzanUri = intent.getStringExtra(EXTRA_CUSTOM_ADZAN_URI).orEmpty()
        val isPreReminder = intent.getBooleanExtra(EXTRA_PRE_REMINDER, false)
        val reminderMins = intent.getIntExtra(EXTRA_REMINDER_MINUTES, 10)
        val reqCode = intent.getIntExtra(EXTRA_REQ_CODE, -1)
        val triggerMillis = intent.getLongExtra(EXTRA_TRIGGER_MILLIS, 0L)

        ensureChannel(context)
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            prayerName.hashCode() + if (isPreReminder) 17 else 0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (isPreReminder) {
            // 10-minute pre-adzan reminder: vibration-only notification (no adzan sound)
            val preNotif = NotificationCompat.Builder(context, CHANNEL_PRE_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("$reminderMins menit menuju waktu $prayerName")
                .setContentText("Bersiap untuk sholat • Wilayah $city")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVibrate(longArrayOf(0L, 350L, 200L, 350L))
                .setSound(null)
                .setAutoCancel(true)
                .setContentIntent(contentPi)
                .build()
            nm.notify((prayerName + "_pre").hashCode(), preNotif)
        } else {
            when (soundMode) {
                AdzanToneOptions.SENYAP -> {
                    val silentNotif = NotificationCompat.Builder(context, CHANNEL_PRE_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("Waktunya Sholat $prayerName")
                        .setContentText("Mode senyap (getar) • Wilayah $city")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setVibrate(longArrayOf(0L, 400L, 200L, 400L))
                        .setSound(null)
                        .setAutoCancel(true)
                        .setContentIntent(contentPi)
                        .build()
                    nm.notify(prayerName.hashCode(), silentNotif)
                }
                AdzanToneOptions.PENGINGAT_SINGKAT -> {
                    val shortTone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val shortNotif = NotificationCompat.Builder(context, CHANNEL_EXACT_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("Waktunya Sholat $prayerName")
                        .setContentText("Jadwal wilayah $city • MY RIMUT Riyadlul Muttaqien")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setSound(shortTone)
                        .setAutoCancel(true)
                        .setContentIntent(contentPi)
                        .build()
                    nm.notify(prayerName.hashCode(), shortNotif)
                }
                else -> {
                    // Exact prayer time: play full bundled/selected adzan via Foreground Service
                    AdzanPlaybackService.startAdzan(
                        context = context,
                        prayerName = prayerName,
                        city = city,
                        soundMode = soundMode,
                        customUri = customAdzanUri
                    )
                }
            }
        }

        // Chain next day alarm so reminders keep firing reliably
        if (reqCode >= 0 && triggerMillis > 0L) {
            val nextDayMillis = triggerMillis + 24L * 60L * 60L * 1000L
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            scheduleRaw(
                context = context,
                alarmManager = am,
                reqCode = reqCode,
                triggerAtMillis = nextDayMillis,
                prayerName = prayerName,
                city = city,
                soundMode = soundMode,
                customAdzanUri = customAdzanUri,
                isPre = isPreReminder,
                reminderMins = reminderMins
            )
        }
    }

    companion object {
        const val CHANNEL_ID = "my_rimut_adzan_channel"
        const val CHANNEL_PRE_ID = "my_rimut_adzan_pre_channel"
        const val CHANNEL_EXACT_ID = "my_rimut_adzan_exact_channel"
        const val EXTRA_PRAYER_NAME = "prayer_name"
        const val EXTRA_CITY = "city"
        const val EXTRA_SOUND_MODE = "sound_mode"
        const val EXTRA_CUSTOM_ADZAN_URI = "custom_adzan_uri"
        const val EXTRA_PRE_REMINDER = "pre_reminder"
        const val EXTRA_REMINDER_MINUTES = "reminder_minutes"
        const val EXTRA_REQ_CODE = "req_code"
        const val EXTRA_TRIGGER_MILLIS = "trigger_millis"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_PRE_ID) == null) {
                    val preCh = NotificationChannel(
                        CHANNEL_PRE_ID,
                        "Pengingat Sebelum Adzan (Getar)",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi getar 10 menit sebelum masuk waktu sholat"
                        setSound(null, null)
                        enableVibration(true)
                        vibrationPattern = longArrayOf(0L, 350L, 200L, 350L)
                    }
                    nm.createNotificationChannel(preCh)
                }
                if (nm.getNotificationChannel(CHANNEL_EXACT_ID) == null) {
                    val exactCh = NotificationChannel(
                        CHANNEL_EXACT_ID,
                        "Notifikasi Waktu Adzan",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi tepat waktu adzan (suara adzan diputar penuh oleh layanan adzan)"
                        setSound(null, null)
                        enableVibration(true)
                    }
                    nm.createNotificationChannel(exactCh)
                }
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_ID,
                        "Pengingat Adzan & Sholat MY RIMUT",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi personal waktu sholat berdasarkan lokasi masing-masing pengguna"
                        enableVibration(true)
                    }
                    nm.createNotificationChannel(ch)
                }
            }
            AdzanPlaybackService.ensureChannel(context)
        }

        fun scheduleForUser(context: Context, settings: PersonalPrayerSettings) {
            ensureChannel(context)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val tz = TimeZone.getTimeZone(settings.timezoneId)
            val now = Formatters.nowCalendar(tz)
            val todaySchedule = PrayerTimeCalculator.calculate(settings, now)

            val enabledMap = mapOf(
                "Subuh" to settings.alarmSubuh,
                "Dzuhur" to settings.alarmDzuhur,
                "Ashar" to settings.alarmAshar,
                "Maghrib" to settings.alarmMaghrib,
                "Isya" to settings.alarmIsya
            )

            todaySchedule.timesMinutes.forEachIndexed { idx, (name, totalMins) ->
                val isEnabled = enabledMap[name] == true
                val exactReq = 2000 + idx
                val preReq = 2100 + idx

                if (!isEnabled) {
                    cancelAlarm(context, alarmManager, exactReq)
                    cancelAlarm(context, alarmManager, preReq)
                    return@forEachIndexed
                }

                val target = Calendar.getInstance(tz).apply {
                    set(Calendar.HOUR_OF_DAY, totalMins / 60)
                    set(Calendar.MINUTE, totalMins % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_MONTH, 1)
                }
                scheduleSingle(context, alarmManager, exactReq, target.timeInMillis, name, settings, false)

                if (settings.reminderMinutes > 0) {
                    var preTime = target.timeInMillis - settings.reminderMinutes * 60_000L
                    if (preTime <= now.timeInMillis) {
                        preTime += 24L * 60L * 60L * 1000L
                    }
                    scheduleSingle(context, alarmManager, preReq, preTime, name, settings, true)
                } else {
                    cancelAlarm(context, alarmManager, preReq)
                }
            }
        }

        private fun scheduleSingle(
            context: Context,
            alarmManager: AlarmManager,
            reqCode: Int,
            triggerAtMillis: Long,
            prayerName: String,
            settings: PersonalPrayerSettings,
            isPre: Boolean
        ) {
            scheduleRaw(
                context = context,
                alarmManager = alarmManager,
                reqCode = reqCode,
                triggerAtMillis = triggerAtMillis,
                prayerName = prayerName,
                city = settings.city,
                soundMode = settings.soundMode,
                customAdzanUri = settings.customAdzanUri,
                isPre = isPre,
                reminderMins = settings.reminderMinutes
            )
        }

        private fun scheduleRaw(
            context: Context,
            alarmManager: AlarmManager,
            reqCode: Int,
            triggerAtMillis: Long,
            prayerName: String,
            city: String,
            soundMode: String,
            customAdzanUri: String,
            isPre: Boolean,
            reminderMins: Int
        ) {
            val intent = Intent(context, AdzanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_CITY, city)
                putExtra(EXTRA_SOUND_MODE, soundMode)
                putExtra(EXTRA_CUSTOM_ADZAN_URI, customAdzanUri)
                putExtra(EXTRA_PRE_REMINDER, isPre)
                putExtra(EXTRA_REMINDER_MINUTES, reminderMins)
                putExtra(EXTRA_REQ_CODE, reqCode)
                putExtra(EXTRA_TRIGGER_MILLIS, triggerAtMillis)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }

        private fun cancelAlarm(context: Context, alarmManager: AlarmManager, reqCode: Int) {
            val intent = Intent(context, AdzanAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) alarmManager.cancel(pi)
        }
    }
}
