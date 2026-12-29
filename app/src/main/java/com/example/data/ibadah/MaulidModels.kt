package com.example.data.ibadah

enum class MaulidBookCategory(val label: String) {
    MAULID("Kitab Maulid"),
    QASIDAH("Qasidah & Sholawat")
}

enum class MaulidContentSource(val label: String) {
    OFFLINE_BUNDLED("Tersedia Offline"),
    ONLINE_CACHED("NU Online (Cache Offline)"),
    ONLINE_LIVE("NU Online")
}

data class MaulidChapter(
    val id: String,
    val numberLabel: String,
    val title: String,
    val subtitle: String = "",
    val arabic: String,
    val latin: String = "",
    val translation: String = "",
    val isQiyam: Boolean = false,
    val chorusArabic: String = "",
    val chorusLatin: String = ""
)

data class MaulidBook(
    val id: String,
    val title: String,
    val author: String,
    val category: MaulidBookCategory,
    val description: String,
    val nuOnlineSlug: String? = null, // slug in afaf-tech/sholawat-json under /sholawat/{slug}/nu_online/
    val expectedFaslCount: Int = 0
)

data class LoadedMaulidBook(
    val book: MaulidBook,
    val chapters: List<MaulidChapter>,
    val source: MaulidContentSource,
    val isCachedOffline: Boolean,
    val note: String? = null
)
