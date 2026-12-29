package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_FINANCE = "myrimut_finance"
    const val CHANNEL_ANNOUNCEMENT = "myrimut_announcements"
    const val CHANNEL_PERIZINAN = "myrimut_perizinan"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_FINANCE,
                    "Tagihan & Kiriman Uang",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Pengingat tagihan bulanan santri dan pembaruan status kiriman uang/Zakat/Shodaqoh"
                }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ANNOUNCEMENT,
                    "Pengumuman & Agenda Pondok",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Pemberitahuan otomatis pengumuman resmi dan agenda kegiatan pesantren"
                }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_PERIZINAN,
                    "Pengingat Batas Kembali Santri",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi otomatis 1 jam sebelum dan tepat saat batas waktu kembali izin santri"
                }
            )
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_myrimut_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
