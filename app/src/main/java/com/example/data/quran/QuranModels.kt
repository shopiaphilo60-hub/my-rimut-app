package com.example.data.quran

data class QuranQari(
    val id: String,
    val name: String
) {
    companion object {
        val all: List<QuranQari> = listOf(
            QuranQari("05", "Misyari Rasyid Al-Afasy"),
            QuranQari("03", "Abdurrahman As-Sudais"),
            QuranQari("01", "Abdullah Al-Juhany"),
            QuranQari("02", "Abdul Muhsin Al-Qasim"),
            QuranQari("04", "Ibrahim Al-Dossari"),
            QuranQari("06", "Yasser Al-Dosari")
        )

        fun byId(id: String): QuranQari = all.firstOrNull { it.id == id } ?: all.first()
    }
}

data class QuranSurahSummary(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap(),
    val isCachedOffline: Boolean = false
) {
    val startJuz: Int get() = QuranJuzHelper.startJuzOfSurah(nomor)
}

data class QuranAyat(
    val nomorAyat: Int,
    val teksArab: String,
    val teksLatin: String,
    val teksIndonesia: String,
    val audio: Map<String, String> = emptyMap()
)

data class QuranSurahDetail(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap(),
    val ayat: List<QuranAyat> = emptyList(),
    val isFromOfflineCache: Boolean = false
)

data class QuranLastRead(
    val surahNomor: Int = 1,
    val surahNamaLatin: String = "Al-Fatihah",
    val ayatNomor: Int = 1
)

data class QuranBookmark(
    val surahNomor: Int,
    val surahNamaLatin: String,
    val ayatNomor: Int
) {
    val key: String get() = "$surahNomor:$ayatNomor"
}

/**
 * Standard Mushaf Madinah/Kemenag RI starting surah number for each Juz (1..30).
 */
object QuranJuzHelper {
    private val juzStartSurah: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 2, 3 to 2, 4 to 3, 5 to 4, 6 to 4, 7 to 5, 8 to 6, 9 to 7, 10 to 8,
        11 to 9, 12 to 11, 13 to 12, 14 to 15, 15 to 17, 16 to 18, 17 to 21, 18 to 23, 19 to 25, 20 to 27,
        21 to 29, 22 to 33, 23 to 36, 24 to 39, 25 to 41, 26 to 46, 27 to 51, 28 to 58, 29 to 67, 30 to 78
    )

    // Inclusive surah range belonging primarily to a Juz for easy browsing.
    private val juzSurahRange: Map<Int, IntRange> = mapOf(
        1 to 1..2, 2 to 2..2, 3 to 2..3, 4 to 3..4, 5 to 4..4, 6 to 4..5, 7 to 5..6, 8 to 6..7, 9 to 7..8, 10 to 8..9,
        11 to 9..11, 12 to 11..12, 13 to 12..14, 14 to 15..16, 15 to 17..18, 16 to 18..20, 17 to 21..22, 18 to 23..25,
        19 to 25..27, 20 to 27..29, 21 to 29..33, 22 to 33..36, 23 to 36..39, 24 to 39..41, 25 to 41..45, 26 to 46..51,
        27 to 51..57, 28 to 58..66, 29 to 67..77, 30 to 78..114
    )

    fun startJuzOfSurah(surahNomor: Int): Int {
        for ((juz, range) in juzSurahRange) {
            if (surahNomor in range) return juz
        }
        return juzStartSurah.lastOrNull { it.second <= surahNomor }?.first ?: 1
    }

    fun surahRangeForJuz(juz: Int): IntRange = juzSurahRange[juz] ?: (1..114)
}
