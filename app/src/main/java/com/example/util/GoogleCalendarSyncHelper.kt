package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import com.example.data.local.PersonalPrayerSettings
import java.util.Calendar
import java.util.TimeZone

object GoogleCalendarSyncHelper {

    fun openPrayerReminderInCalendar(
        context: Context,
        prayerName: String,
        timeMinutesOfDay: Int,
        settings: PersonalPrayerSettings
    ): Result<Unit> {
        return runCatching {
            val tz = TimeZone.getTimeZone(settings.timezoneId)
            val startCal = Calendar.getInstance(tz).apply {
                set(Calendar.HOUR_OF_DAY, timeMinutesOfDay / 60)
                set(Calendar.MINUTE, timeMinutesOfDay % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            val endMillis = startCal.timeInMillis + 15L * 60_000L
            val adzanLabel = AdzanToneOptions.labelFor(settings.soundMode, settings.customAdzanName)
            val desc = buildString {
                append("Pengingat harian waktu sholat $prayerName wilayah ${settings.city}.")
                append("\nSuara Adzan: $adzanLabel")
                append("\nMetode Hisab: ${settings.calculationMethod} • Ashar: ${settings.asrMethod}")
                append("\nDisinkronkan dari aplikasi MY RIMUT • Ponpes Riyadlul Muttaqien")
            }

            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, "Sholat $prayerName (${settings.city})")
                putExtra(CalendarContract.Events.EVENT_LOCATION, "${settings.district}, ${settings.city}, ${settings.province}")
                putExtra(CalendarContract.Events.DESCRIPTION, desc)
                putExtra(CalendarContract.Events.RRULE, "FREQ=DAILY")
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.timeInMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openPesantrenInGoogleMaps(context: Context): Result<Unit> {
        return runCatching {
            val query = Uri.encode("Pondok Pesantren Riyadlul Muttaqien Sumedang Jawa Barat")
            val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:-6.8586,107.9207?q=$query")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (geoIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(geoIntent)
            } else {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(webIntent)
            }
        }
    }

    fun openLocationInGoogleMaps(context: Context, lat: Double, lng: Double, label: String): Result<Unit> {
        return runCatching {
            val encoded = Uri.encode(label)
            val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng($encoded)")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (geoIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(geoIntent)
            } else {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(webIntent)
            }
        }
    }
}
