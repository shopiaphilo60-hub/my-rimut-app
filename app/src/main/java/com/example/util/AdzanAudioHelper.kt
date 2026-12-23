package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

object AdzanToneOptions {
    const val ADZAN_DEFAULT = "ADZAN_DEFAULT"
    const val ADZAN_SUBUH = "ADZAN_SUBUH"
    const val PENGINGAT_SINGKAT = "PENGINGAT_SINGKAT"
    const val SENYAP = "SENYAP"
    const val CUSTOM_AUDIO = "CUSTOM_AUDIO"

    data class Option(val id: String, val label: String, val subtitle: String)

    val builtInOptions: List<Option> = listOf(
        Option(ADZAN_DEFAULT, "Adzan Standar", "Nada alarm utama perangkat"),
        Option(ADZAN_SUBUH, "Adzan Subuh / Lembut", "Nada dering lembut untuk Subuh"),
        Option(PENGINGAT_SINGKAT, "Pengingat Singkat", "Notifikasi pendek tanpa loop panjang"),
        Option(SENYAP, "Senyap", "Notifikasi visual & getar saja")
    )

    fun normalize(raw: String): String = when (raw) {
        "ADZAN", ADZAN_DEFAULT -> ADZAN_DEFAULT
        ADZAN_SUBUH -> ADZAN_SUBUH
        "PENGINGAT", PENGINGAT_SINGKAT -> PENGINGAT_SINGKAT
        SENYAP -> SENYAP
        CUSTOM_AUDIO -> CUSTOM_AUDIO
        else -> ADZAN_DEFAULT
    }

    fun labelFor(raw: String, customName: String = ""): String = when (normalize(raw)) {
        ADZAN_DEFAULT -> "Adzan Standar"
        ADZAN_SUBUH -> "Adzan Subuh / Lembut"
        PENGINGAT_SINGKAT -> "Pengingat Singkat"
        SENYAP -> "Senyap"
        CUSTOM_AUDIO -> customName.ifBlank { "Audio Adzan Kustom" }
        else -> "Adzan Standar"
    }
}

object AdzanAudioHelper {
    private const val DIR_NAME = "adzan_audio"
    private const val MAX_BYTES = 25L * 1024L * 1024L // 25 MB safety guard

    private var previewPlayer: MediaPlayer? = null

    fun copyAudioToInternal(context: Context, sourceUri: Uri): Result<Pair<String, String>> {
        return runCatching {
            val cr = context.contentResolver
            var displayName = "adzan_kustom.mp3"
            var fileSize = -1L
            cr.query(sourceUri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) c.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) fileSize = c.getLong(sizeIdx)
                }
            }
            if (fileSize > MAX_BYTES) {
                throw IllegalArgumentException("Ukuran audio maksimal 25 MB agar alarm tetap stabil.")
            }

            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val ext = displayName.substringAfterLast('.', "mp3")
                .lowercase()
                .filter { it.isLetterOrDigit() }
                .take(8)
                .ifBlank { "mp3" }
            val dest = File(dir, "custom_adzan_${System.currentTimeMillis()}.$ext")

            var totalCopied = 0L
            val input = cr.openInputStream(sourceUri)
                ?: throw IllegalStateException("Tidak dapat membaca file audio yang dipilih.")
            input.use { inStream ->
                FileOutputStream(dest).use { outStream ->
                    val buf = ByteArray(8192)
                    while (true) {
                        val read = inStream.read(buf)
                        if (read <= 0) break
                        totalCopied += read
                        if (totalCopied > MAX_BYTES) {
                            dest.delete()
                            throw IllegalArgumentException("Ukuran audio maksimal 25 MB.")
                        }
                        outStream.write(buf, 0, read)
                    }
                }
            }
            if (totalCopied == 0L) {
                dest.delete()
                throw IllegalArgumentException("Berkas audio kosong atau tidak didukung.")
            }

            // Clean up older custom adzan files
            dir.listFiles()?.forEach { f ->
                if (f.absolutePath != dest.absolutePath) f.delete()
            }

            Uri.fromFile(dest).toString() to displayName.take(100)
        }
    }

    fun deleteCustomAudio(context: Context, localUriString: String) {
        stopPreview()
        runCatching {
            if (localUriString.isNotBlank()) {
                val path = Uri.parse(localUriString).path
                if (!path.isNullOrBlank()) {
                    val f = File(path)
                    if (f.exists() && f.canonicalPath.startsWith(context.filesDir.canonicalPath)) {
                        f.delete()
                    }
                }
            }
            val dir = File(context.filesDir, DIR_NAME)
            dir.listFiles()?.forEach { it.delete() }
        }
    }

    fun resolvePlaybackUri(soundMode: String, customUri: String): Uri? {
        return when (AdzanToneOptions.normalize(soundMode)) {
            AdzanToneOptions.SENYAP -> null
            AdzanToneOptions.CUSTOM_AUDIO -> {
                val parsed = customUri.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
                val path = parsed?.path
                if (parsed != null && !path.isNullOrBlank() && File(path).exists()) {
                    parsed
                } else {
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                }
            }
            AdzanToneOptions.ADZAN_SUBUH ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            AdzanToneOptions.PENGINGAT_SINGKAT ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            else ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
    }

    fun playPreview(
        context: Context,
        soundMode: String,
        customUri: String,
        onComplete: () -> Unit = {}
    ): Result<Unit> {
        stopPreview()
        val uri = resolvePlaybackUri(soundMode, customUri)
            ?: return Result.failure(IllegalStateException("Mode Senyap tidak memutar suara."))
        return runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context.applicationContext, uri)
                isLooping = false
                setOnCompletionListener {
                    stopPreview()
                    onComplete()
                }
                setOnErrorListener { _, _, _ ->
                    stopPreview()
                    onComplete()
                    true
                }
                prepare()
                start()
            }
            previewPlayer = mp
        }.onFailure {
            stopPreview()
        }
    }

    fun stopPreview() {
        runCatching {
            previewPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        previewPlayer = null
    }
}
