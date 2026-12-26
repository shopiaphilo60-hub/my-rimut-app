package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object AdzanToneOptions {
    const val ADZAN_MAKKAH = "ADZAN_MAKKAH"
    const val ADZAN_MADINAH = "ADZAN_MADINAH"
    const val ADZAN_SUBUH = "ADZAN_SUBUH"
    const val ADZAN_MESIR = "ADZAN_MESIR"
    const val ADZAN_ABDUL_BASIT = "ADZAN_ABDUL_BASIT"
    const val ADZAN_MINSHAWI = "ADZAN_MINSHAWI"
    const val ADZAN_NAQSYABANDI = "ADZAN_NAQSYABANDI"
    const val ADZAN_DEFAULT = "ADZAN_DEFAULT"
    const val PENGINGAT_SINGKAT = "PENGINGAT_SINGKAT"
    const val SENYAP = "SENYAP"
    const val CUSTOM_AUDIO = "CUSTOM_AUDIO"

    data class Option(
        val id: String,
        val label: String,
        val subtitle: String,
        val streamUrl: String? = null,
        val rawResId: Int? = null
    )

    // Bundled offline MP3s inside APK + optional streaming/download options
    val builtInOptions: List<Option> = listOf(
        Option(
            id = ADZAN_MAKKAH,
            label = "Adzan Makkah",
            subtitle = "Masjidil Haram • Langsung tersedia offline",
            rawResId = R.raw.adzan_makkah
        ),
        Option(
            id = ADZAN_MADINAH,
            label = "Adzan Madinah",
            subtitle = "Masjid Nabawi • Langsung tersedia offline",
            rawResId = R.raw.adzan_madinah
        ),
        Option(
            id = ADZAN_SUBUH,
            label = "Adzan Subuh / Halab",
            subtitle = "Lembut & khusyuk • Langsung tersedia offline",
            rawResId = R.raw.adzan_subuh
        ),
        Option(
            id = ADZAN_MESIR,
            label = "Adzan Mesir",
            subtitle = "Gaya Kairo klasik • Streaming & offline",
            streamUrl = "https://praytimes.org/audio/sunni/Adhan-Egypt.mp3"
        ),
        Option(
            id = ADZAN_ABDUL_BASIT,
            label = "Syaikh Abdul Basit",
            subtitle = "Tilawah adzan legendaris Mesir",
            streamUrl = "https://praytimes.org/audio/sunni/Abdul-Basit.mp3"
        ),
        Option(
            id = ADZAN_MINSHAWI,
            label = "Syaikh Al-Minshawi",
            subtitle = "Nada merdu penuh penghayatan",
            streamUrl = "https://praytimes.org/audio/sunni/Minshawi.mp3"
        ),
        Option(
            id = ADZAN_NAQSYABANDI,
            label = "Syaikh Naqsyabandi",
            subtitle = "Maqam syahdu klasik",
            streamUrl = "https://praytimes.org/audio/sunni/Naghshbandi.mp3"
        ),
        Option(
            id = ADZAN_DEFAULT,
            label = "Adzan Standar Perangkat",
            subtitle = "Nada alarm bawaan HP (selalu offline)"
        ),
        Option(
            id = PENGINGAT_SINGKAT,
            label = "Pengingat Singkat",
            subtitle = "Notifikasi pendek tanpa loop panjang"
        ),
        Option(
            id = SENYAP,
            label = "Senyap",
            subtitle = "Notifikasi visual & getar saja"
        )
    )

    fun optionFor(raw: String): Option? {
        val norm = normalize(raw)
        return builtInOptions.firstOrNull { it.id == norm }
    }

    fun normalize(raw: String): String = when (raw) {
        ADZAN_MAKKAH -> ADZAN_MAKKAH
        ADZAN_MADINAH -> ADZAN_MADINAH
        ADZAN_SUBUH, "ADZAN_HALAB" -> ADZAN_SUBUH
        ADZAN_MESIR -> ADZAN_MESIR
        ADZAN_ABDUL_BASIT -> ADZAN_ABDUL_BASIT
        ADZAN_MINSHAWI -> ADZAN_MINSHAWI
        ADZAN_NAQSYABANDI -> ADZAN_NAQSYABANDI
        "ADZAN", ADZAN_DEFAULT -> ADZAN_DEFAULT
        "PENGINGAT", PENGINGAT_SINGKAT -> PENGINGAT_SINGKAT
        SENYAP -> SENYAP
        CUSTOM_AUDIO -> CUSTOM_AUDIO
        else -> ADZAN_MAKKAH
    }

    fun labelFor(raw: String, customName: String = ""): String = when (val norm = normalize(raw)) {
        CUSTOM_AUDIO -> customName.ifBlank { "Audio Adzan Kustom" }
        else -> builtInOptions.firstOrNull { it.id == norm }?.label ?: "Adzan Makkah"
    }

    fun isBundled(optionId: String): Boolean = optionFor(optionId)?.rawResId != null
}

object AdzanAudioHelper {
    private const val DIR_NAME = "adzan_audio"
    private const val CACHE_DIR_NAME = "adzan_cache"
    private const val MAX_BYTES = 25L * 1024L * 1024L // 25 MB safety guard

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private var previewPlayer: MediaPlayer? = null

    private fun cacheFileFor(context: Context, optionId: String): File {
        val safe = AdzanToneOptions.normalize(optionId).lowercase().filter { it.isLetterOrDigit() || it == '_' }
        val dir = File(context.filesDir, CACHE_DIR_NAME).apply { mkdirs() }
        return File(dir, "$safe.mp3")
    }

    fun isDownloaded(context: Context, optionId: String): Boolean {
        val f = cacheFileFor(context, optionId)
        return f.exists() && f.length() > 10_000L
    }

    fun cachedFileSizeKb(context: Context, optionId: String): Long {
        val f = cacheFileFor(context, optionId)
        return if (f.exists()) f.length() / 1024L else 0L
    }

    suspend fun downloadAdzanAudio(context: Context, option: AdzanToneOptions.Option): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = option.streamUrl
                    ?: throw IllegalArgumentException("Opsi ${option.label} tidak memiliki tautan unduhan.")
                val dest = cacheFileFor(context.applicationContext, option.id)
                val tmp = File(dest.parentFile, "${dest.name}.tmp")
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Gagal mengunduh (${resp.code}). Periksa koneksi internet.")
                    }
                    val body = resp.body ?: throw IllegalStateException("Respons audio kosong.")
                    var total = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(tmp).use { output ->
                            val buf = ByteArray(8192)
                            while (true) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                total += read
                                if (total > MAX_BYTES) {
                                    tmp.delete()
                                    throw IllegalStateException("Ukuran file melebihi batas 25 MB.")
                                }
                                output.write(buf, 0, read)
                            }
                        }
                    }
                    if (total < 10_000L) {
                        tmp.delete()
                        throw IllegalStateException("Berkas audio tidak lengkap.")
                    }
                }
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                dest
            }
        }

    fun deleteCachedAudio(context: Context, optionId: String) {
        stopPreview()
        runCatching {
            val f = cacheFileFor(context, optionId)
            if (f.exists() && f.canonicalPath.startsWith(context.filesDir.canonicalPath)) {
                f.delete()
            }
        }
    }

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

    fun resolvePlaybackUri(
        context: Context,
        soundMode: String,
        customUri: String,
        allowStream: Boolean = false
    ): Uri? {
        val norm = AdzanToneOptions.normalize(soundMode)
        return when (norm) {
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
            AdzanToneOptions.PENGINGAT_SINGKAT ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AdzanToneOptions.ADZAN_DEFAULT ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            else -> {
                val opt = AdzanToneOptions.optionFor(norm)
                val bundledRes = opt?.rawResId
                if (bundledRes != null) {
                    Uri.parse("android.resource://${context.packageName}/$bundledRes")
                } else {
                    val cached = cacheFileFor(context, norm)
                    if (cached.exists() && cached.length() > 10_000L) {
                        Uri.fromFile(cached)
                    } else if (allowStream) {
                        opt?.streamUrl?.let { Uri.parse(it) }
                            ?: Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_makkah}")
                    } else {
                        // Safe offline fallback to bundled Adzan Makkah inside APK
                        Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_makkah}")
                    }
                }
            }
        }
    }

    fun playPreview(
        context: Context,
        soundMode: String,
        customUri: String,
        onPrepared: () -> Unit = {},
        onComplete: () -> Unit = {},
        onError: (String) -> Unit = {}
    ): Result<Boolean> {
        stopPreview()
        val uri = resolvePlaybackUri(context, soundMode, customUri, allowStream = true)
            ?: return Result.failure(IllegalStateException("Mode Senyap tidak memutar suara."))
        val isStreaming = uri.scheme.equals("http", true) || uri.scheme.equals("https", true)
        return runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (isStreaming) {
                    setDataSource(uri.toString())
                } else {
                    setDataSource(context.applicationContext, uri)
                }
                isLooping = false
                setOnPreparedListener { player ->
                    player.start()
                    onPrepared()
                }
                setOnCompletionListener {
                    stopPreview()
                    onComplete()
                }
                setOnErrorListener { _, _, _ ->
                    stopPreview()
                    onError("Gagal memutar audio adzan. Periksa koneksi atau unduh offline terlebih dahulu.")
                    true
                }
                prepareAsync()
            }
            previewPlayer = mp
            isStreaming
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
