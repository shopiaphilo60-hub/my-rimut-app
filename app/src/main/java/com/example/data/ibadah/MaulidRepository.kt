package com.example.data.ibadah

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Mengambil teks Maulid & Qosidah berbasis rujukan NU Online dari mirror JSON terbuka
 * `afaf-tech/sholawat-json` (CDN jsDelivr), menyimpannya sebagai cache permanen di
 * `filesDir/maulid_cache/`, dan selalu memiliki cadangan offline bawaan dari [MaulidOfflineData].
 */
class MaulidRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.filesDir, "maulid_cache").apply { mkdirs() }
    private val prefs = appContext.getSharedPreferences("maulid_qosidah_prefs", Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun getCatalog(): List<MaulidBook> = MaulidOfflineData.catalog

    fun isBookCached(bookId: String): Boolean {
        val f = cacheFile(bookId)
        return f.exists() && f.length() > 16L
    }

    fun getBookmark(bookId: String): String? = prefs.getString("bookmark_$bookId", null)

    fun setBookmark(bookId: String, chapterId: String?) {
        prefs.edit().apply {
            if (chapterId.isNullOrBlank()) remove("bookmark_$bookId")
            else putString("bookmark_$bookId", chapterId)
        }.apply()
    }

    suspend fun loadBook(book: MaulidBook, forceRefreshOnline: Boolean = false): LoadedMaulidBook =
        withContext(Dispatchers.IO) {
            val cachedFile = cacheFile(book.id)

            // 1. Return valid cache if not force-refreshing
            if (!forceRefreshOnline && cachedFile.exists() && cachedFile.length() > 16L) {
                val parsed = runCatching { parseCachedChapters(cachedFile.readText(), book.id) }.getOrNull()
                if (!parsed.isNullOrEmpty()) {
                    return@withContext LoadedMaulidBook(
                        book = book,
                        chapters = parsed,
                        source = MaulidContentSource.ONLINE_CACHED,
                        isCachedOffline = true
                    )
                }
            }

            // 2. Try fetching from sholawat-json NU Online mirror when slug exists
            val slug = book.nuOnlineSlug
            if (!slug.isNullOrBlank() && forceRefreshOnline) {
                val fetched = runCatching { fetchFromNuOnlineMirror(book, slug) }.getOrNull()
                if (!fetched.isNullOrEmpty()) {
                    runCatching { saveCachedChapters(cachedFile, fetched) }
                    return@withContext LoadedMaulidBook(
                        book = book,
                        chapters = fetched,
                        source = MaulidContentSource.ONLINE_LIVE,
                        isCachedOffline = true,
                        note = "Berhasil memperbarui ${fetched.size} fasal dari sumber online (NU Online JSON) dan disimpan offline."
                    )
                }
            }

            // 3. Always succeed with rich bundled offline fallback
            val offline = MaulidOfflineData.offlineChapters(book.id)
            LoadedMaulidBook(
                book = book,
                chapters = offline,
                source = MaulidContentSource.OFFLINE_BUNDLED,
                isCachedOffline = isBookCached(book.id),
                note = if (forceRefreshOnline) {
                    if (slug.isNullOrBlank()) "Kitab ini menggunakan teks offline bawaan aplikasi."
                    else "Gagal terhubung ke server online. Menampilkan teks cadangan offline."
                } else null
            )
        }

    private fun fetchFromNuOnlineMirror(book: MaulidBook, slug: String): List<MaulidChapter> {
        val chapters = mutableListOf<MaulidChapter>()
        val maxFasl = book.expectedFaslCount.coerceIn(1, 30)
        for (idx in 1..maxFasl) {
            val url = "$CDN_BASE/sholawat/$slug/nu_online/fasl/$idx.json"
            val req = Request.Builder().url(url).get().build()
            val body = runCatching {
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) null else resp.body?.string()
                }
            }.getOrNull() ?: continue

            val chapter = parseFaslJson(book.id, idx, body)
            if (chapter != null && chapter.arabic.isNotBlank()) {
                chapters.add(chapter)
            }
        }
        return chapters
    }

    private fun parseFaslJson(bookId: String, faslNumber: Int, rawJson: String): MaulidChapter? {
        val trimmed = rawJson.trim()
        val obj = when {
            trimmed.startsWith("{") -> JSONObject(trimmed)
            trimmed.startsWith("[") -> {
                val arr = JSONArray(trimmed)
                return parseVersesArray(bookId, faslNumber, "Fasal $faslNumber", arr)
            }
            else -> return null
        }

        val title = obj.optString("title")
            .ifBlank { obj.optString("name") }
            .ifBlank { "Fasal $faslNumber" }

        val versesArr = obj.optJSONArray("verses")
            ?: obj.optJSONArray("data")
            ?: obj.optJSONArray("bait")
            ?: obj.optJSONArray("lines")

        if (versesArr != null && versesArr.length() > 0) {
            return parseVersesArray(bookId, faslNumber, title, versesArr)
        }

        val arab = obj.optString("arab").ifBlank { obj.optString("arabic") }.ifBlank { obj.optString("text_arab") }
        val latin = obj.optString("latin").ifBlank { obj.optString("transliteration") }
        val indo = obj.optString("id").ifBlank { obj.optString("translation") }.ifBlank { obj.optString("terjemahan") }
        if (arab.isBlank()) return null

        val isQiyam = title.contains("qiyam", ignoreCase = true) || arab.contains("يَا نَبِيْ سَلَامٌ")
        return MaulidChapter(
            id = "${bookId}_online_$faslNumber",
            numberLabel = if (isQiyam) "Mahallul Qiyam" else "Fasal $faslNumber",
            title = title,
            subtitle = "Sumber: NU Online (sholawat-json)",
            arabic = arab,
            latin = latin,
            translation = indo,
            isQiyam = isQiyam
        )
    }

    private fun parseVersesArray(bookId: String, faslNumber: Int, title: String, arr: JSONArray): MaulidChapter? {
        val arabLines = mutableListOf<String>()
        val latinLines = mutableListOf<String>()
        val indoLines = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val a = item.optString("arab").ifBlank { item.optString("arabic") }.ifBlank { item.optString("teksArab") }.ifBlank { item.optString("text") }
            val l = item.optString("latin").ifBlank { item.optString("transliteration") }.ifBlank { item.optString("teksLatin") }
            val t = item.optString("translation").ifBlank { item.optString("terjemahan") }.ifBlank { item.optString("id") }.ifBlank { item.optString("teksIndonesia") }
            if (a.isNotBlank()) arabLines.add(a)
            if (l.isNotBlank()) latinLines.add(l)
            if (t.isNotBlank()) indoLines.add(t)
        }
        if (arabLines.isEmpty()) return null
        val isQiyam = title.contains("qiyam", ignoreCase = true) || arabLines.first().contains("يَا نَبِي")
        return MaulidChapter(
            id = "${bookId}_online_$faslNumber",
            numberLabel = if (isQiyam) "Mahallul Qiyam" else "Fasal $faslNumber",
            title = title,
            subtitle = "Sumber: NU Online (sholawat-json)",
            arabic = arabLines.joinToString("\n"),
            latin = latinLines.joinToString("\n"),
            translation = indoLines.joinToString("\n"),
            isQiyam = isQiyam
        )
    }

    private fun saveCachedChapters(file: File, chapters: List<MaulidChapter>) {
        val arr = JSONArray()
        chapters.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("numberLabel", c.numberLabel)
                    put("title", c.title)
                    put("subtitle", c.subtitle)
                    put("arabic", c.arabic)
                    put("latin", c.latin)
                    put("translation", c.translation)
                    put("isQiyam", c.isQiyam)
                    put("chorusArabic", c.chorusArabic)
                    put("chorusLatin", c.chorusLatin)
                }
            )
        }
        file.writeText(arr.toString())
    }

    private fun parseCachedChapters(raw: String, bookId: String): List<MaulidChapter> {
        val arr = JSONArray(raw)
        val out = ArrayList<MaulidChapter>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val arab = o.optString("arabic")
            if (arab.isBlank()) continue
            out.add(
                MaulidChapter(
                    id = o.optString("id", "${bookId}_c_$i"),
                    numberLabel = o.optString("numberLabel", "Fasal ${i + 1}"),
                    title = o.optString("title", "Fasal ${i + 1}"),
                    subtitle = o.optString("subtitle", ""),
                    arabic = arab,
                    latin = o.optString("latin", ""),
                    translation = o.optString("translation", ""),
                    isQiyam = o.optBoolean("isQiyam", false),
                    chorusArabic = o.optString("chorusArabic", ""),
                    chorusLatin = o.optString("chorusLatin", "")
                )
            )
        }
        return out
    }

    private fun cacheFile(bookId: String): File = File(cacheDir, "$bookId.json")

    companion object {
        const val CDN_BASE = "https://cdn.jsdelivr.net/npm/sholawat-json@latest"
    }
}
