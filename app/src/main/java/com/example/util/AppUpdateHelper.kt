package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.cloud.AppReleaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object AppUpdateHelper {
    const val UPDATE_FILE_NAME = "MY-RIMUT-update.apk"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun isSafeHttpsUrl(raw: String): Boolean {
        val clean = raw.trim()
        return clean.startsWith("https://", ignoreCase = true) && clean.length > 10
    }

    /**
     * Fetches version.json hosted on GitHub Pages (or any HTTPS static host).
     */
    suspend fun fetchRemoteVersionJson(url: String): Result<AppReleaseConfig> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = url.trim()
            if (!isSafeHttpsUrl(cleanUrl)) {
                throw IllegalArgumentException("URL version.json harus diawali https://")
            }
            val request = Request.Builder()
                .url(cleanUrl)
                .header("Cache-Control", "no-cache")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Gagal memeriksa versi web (HTTP ${resp.code}).")
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) throw IllegalStateException("File version.json kosong.")
                val json = JSONObject(body)
                val code = json.optInt("versionCode", json.optInt("latestVersionCode", 1))
                val name = json.optString("versionName", json.optString("latestVersionName", "1.0"))
                AppReleaseConfig(
                    latestVersionName = name,
                    latestVersionCode = code.coerceAtLeast(1),
                    apkDownloadUrl = json.optString("apkDownloadUrl", json.optString("downloadUrl", "")),
                    webPageUrl = json.optString("webPageUrl", ""),
                    versionJsonUrl = cleanUrl,
                    releaseNotes = json.optString("releaseNotes", json.optString("changelog", "")),
                    publishedDate = json.optString("publishedDate", ""),
                    isForceUpdate = json.optBoolean("isForceUpdate", false),
                    updatedBy = "GitHub Pages"
                )
            }
        }
    }

    /**
     * Picks the newer release between Firestore cloud config and GitHub Pages version.json.
     */
    fun mergeLatestRelease(cloud: AppReleaseConfig?, remote: AppReleaseConfig?): AppReleaseConfig? {
        if (cloud == null) return remote
        if (remote == null) return cloud
        return when {
            remote.latestVersionCode > cloud.latestVersionCode -> remote.copy(
                webPageUrl = remote.webPageUrl.ifBlank { cloud.webPageUrl },
                versionJsonUrl = remote.versionJsonUrl.ifBlank { cloud.versionJsonUrl },
                apkDownloadUrl = remote.apkDownloadUrl.ifBlank { cloud.apkDownloadUrl },
                isSharedToUsers = cloud.isSharedToUsers,
                sharedAtLabel = cloud.sharedAtLabel
            )
            cloud.latestVersionCode > remote.latestVersionCode -> cloud.copy(
                webPageUrl = cloud.webPageUrl.ifBlank { remote.webPageUrl },
                versionJsonUrl = cloud.versionJsonUrl.ifBlank { remote.versionJsonUrl },
                apkDownloadUrl = cloud.apkDownloadUrl.ifBlank { remote.apkDownloadUrl }
            )
            else -> cloud.copy(
                apkDownloadUrl = cloud.apkDownloadUrl.ifBlank { remote.apkDownloadUrl },
                webPageUrl = cloud.webPageUrl.ifBlank { remote.webPageUrl },
                versionJsonUrl = cloud.versionJsonUrl.ifBlank { remote.versionJsonUrl },
                releaseNotes = cloud.releaseNotes.ifBlank { remote.releaseNotes },
                publishedDate = cloud.publishedDate.ifBlank { remote.publishedDate }
            )
        }
    }

    fun isUpdateAvailable(release: AppReleaseConfig?): Boolean {
        if (release == null) return false
        val hasValidTarget = isSafeHttpsUrl(release.apkDownloadUrl) || isSafeHttpsUrl(release.webPageUrl)
        return release.latestVersionCode > BuildConfig.VERSION_CODE && hasValidTarget
    }

    fun localUpdateApkFile(context: Context): File? {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: return null
        return File(dir, UPDATE_FILE_NAME)
    }

    /**
     * Enqueues APK download via Android DownloadManager into app-specific Downloads folder
     * (zero broad storage permissions required).
     */
    fun enqueueApkDownload(context: Context, release: AppReleaseConfig): Result<Long> {
        return runCatching {
            val url = release.apkDownloadUrl.trim()
            if (!isSafeHttpsUrl(url)) {
                throw IllegalArgumentException("Tautan APK langsung belum tersedia atau bukan HTTPS.")
            }
            val destFile = localUpdateApkFile(context)
                ?: throw IllegalStateException("Penyimpanan unduhan perangkat tidak tersedia.")
            if (destFile.exists()) destFile.delete()

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle("MY RIMUT v${release.latestVersionName}")
                .setDescription("Mengunduh pembaruan aplikasi...")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationUri(Uri.fromFile(destFile))
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            dm.enqueue(req)
        }
    }

    /**
     * Opens official Android installer confirmation dialog for the downloaded APK.
     * On Android 8+, checks canRequestPackageInstalls() first and guides user cleanly.
     */
    fun launchApkInstaller(context: Context): Result<Boolean> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(permIntent)
                return@runCatching false
            }
            val apkFile = localUpdateApkFile(context)
                ?: throw IllegalStateException("File APK pembaruan tidak ditemukan.")
            if (!apkFile.exists() || apkFile.length() < 50_000L) {
                throw IllegalStateException("File APK belum selesai diunduh atau rusak.")
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }
    }

    fun openUrlInBrowser(context: Context, url: String): Result<Unit> {
        return runCatching {
            val clean = url.trim()
            if (!isSafeHttpsUrl(clean)) {
                throw IllegalArgumentException("Tautan tidak valid. Pastikan diawali https://")
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun shareDownloadLink(context: Context, release: AppReleaseConfig?) {
        val link = release?.webPageUrl?.takeIf { isSafeHttpsUrl(it) }
            ?: release?.apkDownloadUrl?.takeIf { isSafeHttpsUrl(it) }
            ?: return
        val versionLabel = release?.latestVersionName?.ifBlank { BuildConfig.VERSION_NAME } ?: BuildConfig.VERSION_NAME
        val text = "Unduh & instal aplikasi MY RIMUT (Pondok Pesantren Riyadlul Muttaqien) v$versionLabel gratis di sini:\n$link"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Download Aplikasi MY RIMUT")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Bagikan Link Download MY RIMUT")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
