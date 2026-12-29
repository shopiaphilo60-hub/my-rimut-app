package com.example.data.quran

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
 * Fetches official Indonesian Al-Qur'an text (Kemenag RI) & qari streaming URLs
 * from https://equran.id/api/v2, caches JSON text offline inside filesDir/quran_cache/,
 * and keeps murottal MP3 strictly online streaming (no local audio downloads).
 */
class QuranRepository(context: Context) {
    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.filesDir, "quran_cache").apply { mkdirs() }
    private val prefs = appContext.getSharedPreferences("my_rimut_quran_prefs", Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private fun surahListFile() = File(cacheDir, "surah_list.json")
    private fun surahDetailFile(nomor: Int) = File(cacheDir, "surah_${nomor.toString().padStart(3, '0')}.json")

    fun getCachedSurahNumbers(): Set<Int> {
        val fromDisk = (1..114).filter { surahDetailFile(it).exists() && surahDetailFile(it).length() > 20L }.toSet()
        return fromDisk + QuranPopularFallbackData.offlineBundledDetails.keys
    }

    suspend fun loadSurahList(forceRefresh: Boolean = false): List<QuranSurahSummary> = withContext(Dispatchers.IO) {
        val cachedIds = getCachedSurahNumbers()
        if (!forceRefresh && surahListFile().exists()) {
            parseSurahList(surahListFile().readText(), cachedIds)?.let { return@withContext it }
        }
        val fetched = runCatching {
            val req = Request.Builder().url("$BASE_URL/surat").build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("HTTP ${res.code}")
                val body = res.body?.string().orEmpty()
                val parsed = parseSurahList(body, cachedIds) ?: error("Format JSON tidak valid")
                surahListFile().writeText(body)
                parsed
            }
        }.getOrNull()

        if (fetched != null) return@withContext fetched
        if (surahListFile().exists()) {
            parseSurahList(surahListFile().readText(), cachedIds)?.let { return@withContext it }
        }
        QuranPopularFallbackData.allSurahMetadata.map { it.copy(isCachedOffline = it.nomor in cachedIds) }
    }

    suspend fun loadSurahDetail(nomor: Int, forceRefresh: Boolean = false): Result<QuranSurahDetail> = withContext(Dispatchers.IO) {
        val file = surahDetailFile(nomor)
        if (!forceRefresh && file.exists() && file.length() > 20L) {
            parseSurahDetail(file.readText(), isFromCache = true)?.let { return@withContext Result.success(it) }
        }

        val networkRes = runCatching {
            val req = Request.Builder().url("$BASE_URL/surat/$nomor").build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("Gagal memuat surah (HTTP ${res.code})")
                val body = res.body?.string().orEmpty()
                val detail = parseSurahDetail(body, isFromCache = false)
                    ?: error("Data ayat tidak lengkap dari equran.id")
                file.writeText(body)
                detail
            }
        }
        if (networkRes.isSuccess) return@withContext networkRes

        // Fallback to local cache or bundled daily surahs when offline
        if (file.exists() && file.length() > 20L) {
            parseSurahDetail(file.readText(), isFromCache = true)?.let { return@withContext Result.success(it) }
        }
        QuranPopularFallbackData.offlineBundledDetails[nomor]?.let {
            return@withContext Result.success(it)
        }
        Result.failure(networkRes.exceptionOrNull() ?: IllegalStateException("Tidak ada koneksi internet dan teks surah belum tersimpan offline."))
    }

    /**
     * Downloads and caches all 114 surah texts locally (JSON only, a few MB total — no MP3s).
     */
    suspend fun downloadAllSurahTextsOffline(
        onProgress: (done: Int, total: Int) -> Unit
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var success = 0
        var failed = 0
        for (nomor in 1..114) {
            val file = surahDetailFile(nomor)
            if (file.exists() && file.length() > 20L) {
                success++
                onProgress(nomor, 114)
                continue
            }
            val ok = runCatching {
                val req = Request.Builder().url("$BASE_URL/surat/$nomor").build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@runCatching false
                    val body = res.body?.string().orEmpty()
                    if (parseSurahDetail(body, isFromCache = false) != null) {
                        file.writeText(body)
                        true
                    } else false
                }
            }.getOrDefault(false)
            if (ok) success++ else failed++
            onProgress(nomor, 114)
        }
        success to failed
    }

    fun getLastRead(): QuranLastRead = QuranLastRead(
        surahNomor = prefs.getInt(KEY_LAST_SURAH, 1),
        surahNamaLatin = prefs.getString(KEY_LAST_SURAH_NAME, "Al-Fatihah") ?: "Al-Fatihah",
        ayatNomor = prefs.getInt(KEY_LAST_AYAT, 1)
    )

    fun saveLastRead(surahNomor: Int, surahNamaLatin: String, ayatNomor: Int) {
        prefs.edit()
            .putInt(KEY_LAST_SURAH, surahNomor)
            .putString(KEY_LAST_SURAH_NAME, surahNamaLatin)
            .putInt(KEY_LAST_AYAT, ayatNomor)
            .apply()
    }

    fun getSelectedQariId(): String = prefs.getString(KEY_QARI_ID, "05") ?: "05"

    fun saveSelectedQariId(qariId: String) {
        prefs.edit().putString(KEY_QARI_ID, qariId).apply()
    }

    fun getBookmarks(): List<QuranBookmark> {
        val raw = prefs.getString(KEY_BOOKMARKS, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        QuranBookmark(
                            surahNomor = o.optInt("s"),
                            surahNamaLatin = o.optString("n"),
                            ayatNomor = o.optInt("a")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun toggleBookmark(bookmark: QuranBookmark): List<QuranBookmark> {
        val current = getBookmarks().toMutableList()
        val idx = current.indexOfFirst { it.key == bookmark.key }
        if (idx >= 0) current.removeAt(idx) else current.add(0, bookmark)
        val arr = JSONArray()
        current.forEach { b ->
            arr.put(JSONObject().apply {
                put("s", b.surahNomor)
                put("n", b.surahNamaLatin)
                put("a", b.ayatNomor)
            })
        }
        prefs.edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
        return current
    }

    private fun parseSurahList(json: String, cachedIds: Set<Int>): List<QuranSurahSummary>? = runCatching {
        val root = JSONObject(json)
        val data = root.getJSONArray("data")
        buildList(data.length()) {
            for (i in 0 until data.length()) {
                val o = data.getJSONObject(i)
                val nomor = o.getInt("nomor")
                add(
                    QuranSurahSummary(
                        nomor = nomor,
                        nama = o.optString("nama"),
                        namaLatin = o.optString("namaLatin"),
                        jumlahAyat = o.optInt("jumlahAyat"),
                        tempatTurun = o.optString("tempatTurun"),
                        arti = o.optString("arti"),
                        deskripsi = o.optString("deskripsi"),
                        audioFull = parseAudioMap(o.optJSONObject("audioFull")),
                        isCachedOffline = nomor in cachedIds
                    )
                )
            }
        }
    }.getOrNull()

    private fun parseSurahDetail(json: String, isFromCache: Boolean): QuranSurahDetail? = runCatching {
        val root = JSONObject(json)
        val o = root.getJSONObject("data")
        val ayatArr = o.getJSONArray("ayat")
        val ayatList = buildList(ayatArr.length()) {
            for (i in 0 until ayatArr.length()) {
                val a = ayatArr.getJSONObject(i)
                add(
                    QuranAyat(
                        nomorAyat = a.getInt("nomorAyat"),
                        teksArab = a.optString("teksArab"),
                        teksLatin = a.optString("teksLatin"),
                        teksIndonesia = a.optString("teksIndonesia"),
                        audio = parseAudioMap(a.optJSONObject("audio"))
                    )
                )
            }
        }
        QuranSurahDetail(
            nomor = o.getInt("nomor"),
            nama = o.optString("nama"),
            namaLatin = o.optString("namaLatin"),
            jumlahAyat = o.optInt("jumlahAyat"),
            tempatTurun = o.optString("tempatTurun"),
            arti = o.optString("arti"),
            deskripsi = o.optString("deskripsi"),
            audioFull = parseAudioMap(o.optJSONObject("audioFull")),
            ayat = ayatList,
            isFromOfflineCache = isFromCache
        )
    }.getOrNull()

    private fun parseAudioMap(obj: JSONObject?): Map<String, String> {
        if (obj == null) return emptyMap()
        val map = LinkedHashMap<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k)
            if (v.startsWith("https://")) map[k] = v
        }
        return map
    }

    companion object {
        private const val BASE_URL = "https://equran.id/api/v2"
        private const val KEY_LAST_SURAH = "last_surah"
        private const val KEY_LAST_SURAH_NAME = "last_surah_name"
        private const val KEY_LAST_AYAT = "last_ayat"
        private const val KEY_QARI_ID = "selected_qari_id"
        private const val KEY_BOOKMARKS = "bookmarks_json"
    }
}
