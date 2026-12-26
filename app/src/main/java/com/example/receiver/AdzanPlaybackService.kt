package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.util.AdzanAudioHelper
import com.example.util.AdzanToneOptions

class AdzanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAdzanPlayback()
            stopSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME).orEmpty().ifBlank { "Sholat" }
        val city = intent?.getStringExtra(EXTRA_CITY).orEmpty().ifBlank { "Lokasi Anda" }
        val soundMode = intent?.getStringExtra(EXTRA_SOUND_MODE).orEmpty().ifBlank { AdzanToneOptions.ADZAN_MAKKAH }
        val customUri = intent?.getStringExtra(EXTRA_CUSTOM_URI).orEmpty()

        ensureChannel(this)
        val notification = buildNotification(prayerName, city, soundMode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIF_ID, notification)
        }

        startMediaPlayback(soundMode, customUri)
        return START_NOT_STICKY
    }

    private fun startMediaPlayback(soundMode: String, customUri: String) {
        stopAdzanPlayback()
        val resolved = AdzanAudioHelper.resolvePlaybackUri(
            context = this,
            soundMode = soundMode,
            customUri = customUri,
            allowStream = false
        ) ?: Uri.parse("android.resource://$packageName/${R.raw.adzan_makkah}")

        val fallback = Uri.parse("android.resource://$packageName/${R.raw.adzan_makkah}")
        val ok = tryPlayUri(resolved) || (resolved != fallback && tryPlayUri(fallback))
        if (!ok) {
            stopSelf()
        }
    }

    private fun tryPlayUri(uri: Uri): Boolean {
        return try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = false
                setOnPreparedListener { it.start() }
                setOnCompletionListener {
                    stopAdzanPlayback()
                    stopSelf()
                }
                setOnErrorListener { _, _, _ ->
                    stopAdzanPlayback()
                    stopSelf()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun stopAdzanPlayback() {
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    private fun buildNotification(prayerName: String, city: String, soundMode: String) =
        NotificationCompat.Builder(this, CHANNEL_FG_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Adzan $prayerName")
            .setContentText("Memutar ${AdzanToneOptions.labelFor(soundMode)} • $city")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    NOTIF_ID,
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                android.R.drawable.ic_media_pause,
                "Hentikan Adzan",
                PendingIntent.getService(
                    this,
                    NOTIF_ID + 1,
                    Intent(this, AdzanPlaybackService::class.java).apply { action = ACTION_STOP },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()

    override fun onDestroy() {
        stopAdzanPlayback()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_FG_ID = "my_rimut_adzan_fg_channel"
        const val NOTIF_ID = 9401
        const val ACTION_PLAY = "id.riyadlulmuttaqien.myrimut.action.PLAY_ADZAN"
        const val ACTION_STOP = "id.riyadlulmuttaqien.myrimut.action.STOP_ADZAN"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_SOUND_MODE = "extra_sound_mode"
        const val EXTRA_CUSTOM_URI = "extra_custom_uri"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_FG_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_FG_ID,
                        "Pemutaran Adzan MY RIMUT",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi kontrol pemutaran suara adzan penuh saat waktu sholat tiba"
                        setSound(null, null)
                        enableVibration(false)
                    }
                    nm.createNotificationChannel(ch)
                }
            }
        }

        fun startAdzan(
            context: Context,
            prayerName: String,
            city: String,
            soundMode: String,
            customUri: String
        ) {
            ensureChannel(context)
            val intent = Intent(context, AdzanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_CITY, city)
                putExtra(EXTRA_SOUND_MODE, soundMode)
                putExtra(EXTRA_CUSTOM_URI, customUri)
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Exception) {
                // Ignore if OS restricts foreground start from background on edge devices
            }
        }

        fun stopAdzan(context: Context) {
            runCatching {
                context.stopService(Intent(context, AdzanPlaybackService::class.java))
            }
        }
    }
}
