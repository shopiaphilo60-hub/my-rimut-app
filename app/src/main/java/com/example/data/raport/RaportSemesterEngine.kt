package com.example.data.raport

import com.example.bahtsul.data.BahtsulFanIlmu
import com.example.data.model.HafalanKitab
import com.example.data.model.Kitab
import com.example.data.model.PenilaianSantri
import com.example.data.model.Santri

data class FanIlmuGradeRow(
    val fanIlmu: String,
    val kitabNames: List<String>,
    val assessmentCount: Int,
    val averageScore: Int?, // null = Belum Dinilai (does not lower semester average)
    val predikat: String,
    val isStudied: Boolean
)

data class RaportSemesterSummary(
    val santri: Santri,
    val tahunAjaran: String,
    val semester: String, // "Ganjil" or "Genap"
    val fanRows: List<FanIlmuGradeRow>, // Always 12 rows in canonical pesantren order
    val assessedFanCount: Int,
    val totalAssessments: Int,
    val semesterAverage: Int?,
    val semesterPredikat: String,
    val avgAdab: Int?,
    val avgIbadah: Int?,
    val avgAkademik: Int?,
    val avgHafalan: Int?,
    val avgKebersihan: Int?,
    val hafalanSummary: List<HafalanKitab>,
    val latestCatatan: String,
    val latestTindakLanjut: String
)

/**
 * Pure aggregation engine turning existing [PenilaianSantri] records into a full
 * per-semester pesantren report card across the 12 core fan ilmu.
 * Fully backward-compatible with legacy records lacking explicit fanIlmu/semester/tahunAjaran.
 */
object RaportSemesterEngine {

    val canonical12Fan: List<String> = BahtsulFanIlmu.twelveFan

    fun predikatFor(score: Int): String = when {
        score >= 90 -> "Mumtaz"
        score >= 80 -> "Jayyid Jiddan"
        score >= 70 -> "Jayyid"
        score >= 60 -> "Maqbul"
        else -> "Perlu Bimbingan"
    }

    /** Derives "Ganjil" (Jul–Dec) or "Genap" (Jan–Jun) from explicit value, periode, or ISO date. */
    fun resolveSemester(p: PenilaianSantri): String {
        val explicit = p.semester.trim()
        if (explicit.equals("Ganjil", true)) return "Ganjil"
        if (explicit.equals("Genap", true)) return "Genap"

        val per = p.periode.lowercase()
        if (per.contains("ganjil") || per.contains("sem 1") || per.contains("semester 1")) return "Ganjil"
        if (per.contains("genap") || per.contains("sem 2") || per.contains("semester 2")) return "Genap"

        val month = extractMonth(p.tanggal) ?: monthFromPeriode(per) ?: 7
        return if (month in 7..12) "Ganjil" else "Genap"
    }

    /** Derives academic year like "2026/2027" (Jul–Dec starts year, Jan–Jun ends previous year). */
    fun resolveTahunAjaran(p: PenilaianSantri): String {
        val explicit = p.tahunAjaran.trim()
        if (Regex("^\\d{4}/\\d{4}$").matches(explicit)) return explicit

        val year = extractYear(p.tanggal) ?: extractYear(p.periode) ?: 2026
        val sem = resolveSemester(p)
        return if (sem == "Ganjil") "$year/${year + 1}" else "${year - 1}/$year"
    }

    fun availableTahunAjaran(evaluations: List<PenilaianSantri>, fallbackCurrent: String = "2026/2027"): List<String> {
        val set = evaluations.map { resolveTahunAjaran(it) }.toMutableSet()
        set.add(fallbackCurrent)
        return set.sortedDescending()
    }

    /**
     * Resolves a [PenilaianSantri] record into one of the 12 canonical fan ilmu.
     * Priority: explicit [PenilaianSantri.fanIlmu] -> matched [Kitab.bidang] -> keyword heuristic on [kitabDikaji].
     */
    fun resolveFanIlmu(p: PenilaianSantri, kitabCatalog: List<Kitab>): String {
        val explicit = p.fanIlmu.trim()
        if (explicit.isNotBlank()) {
            canonical12Fan.firstOrNull { BahtsulFanIlmu.matchesFan(explicit, it) }?.let { return it }
        }

        val kitabName = p.kitabDikaji.trim().ifBlank { p.kitabDihafal.trim() }
        if (kitabName.isNotBlank()) {
            val matchedKitab = kitabCatalog.firstOrNull {
                it.namaKitab.equals(kitabName, true) ||
                    kitabName.contains(it.namaKitab, true) ||
                    it.namaKitab.contains(kitabName, true)
            }
            if (matchedKitab != null && matchedKitab.bidang.isNotBlank()) {
                canonical12Fan.firstOrNull { BahtsulFanIlmu.matchesFan(matchedKitab.bidang, it) }?.let { return it }
            }
            detectFanByKeyword(kitabName)?.let { return it }
        }

        if (p.kelompokKajian.isNotBlank()) {
            detectFanByKeyword(p.kelompokKajian)?.let { return it }
        }

        return "Fiqh" // Safe default for core pesantren curriculum when no hint exists
    }

    fun detectFanByKeyword(raw: String): String? {
        val s = raw.lowercase()
        return when {
            s.contains("ushul fiq") || s.contains("waraqat") || s.contains("jam'ul jawami") || s.contains("lubbul ushul") -> "Ushul Fiqh"
            s.contains("qawaid") || s.contains("asybah") || s.contains("faraid") || s.contains("idhar") || s.contains("kawakib") -> "Qawaid Fiqhiyyah"
            s.contains("tafsir") || s.contains("jalalain") || s.contains("ibnu katsir") || s.contains("ulumul qur") || s.contains("itqan") || s.contains("qur'an") || s.contains("quran") -> "Tafsir & Ulumul Qur'an"
            s.contains("hadis") || s.contains("hadits") || s.contains("riyadhus") || s.contains("bulughul") || s.contains("bukhari") || s.contains("arbain") || s.contains("baiquni") || s.contains("musthalah") -> "Hadis & Ulumul Hadis"
            s.contains("tauhid") || s.contains("aqidah") || s.contains("akidah") || s.contains("aqidatul") || s.contains("tijan") || s.contains("kifayatul") || s.contains("jauhar") -> "Akidah / Tauhid"
            s.contains("tasawuf") || s.contains("akhlak") || s.contains("adab") || s.contains("ta'lim") || s.contains("bidayatul") || s.contains("ihya") || s.contains("hikam") || s.contains("washaya") || s.contains("akhlaq") -> "Tasawuf & Akhlak"
            s.contains("sharaf") || s.contains("shorof") || s.contains("amtsilah") || s.contains("kailani") || s.contains("maqsud") || s.contains("tashrif") -> "Sharaf"
            s.contains("balagh") || s.contains("jauharul maknun") || s.contains("uqudul juman") -> "Balaghah"
            s.contains("mantiq") || s.contains("sullam") || s.contains("isaghuji") -> "Mantiq"
            s.contains("tarikh") || s.contains("siroh") || s.contains("sirah") || s.contains("nurul yaqin") || s.contains("khulashah") -> "Tarikh / Siroh"
            s.contains("nahwu") || s.contains("jurumiy") || s.contains("ajurrum") || s.contains("alfiyah") || s.contains("imrithi") || s.contains("mutammimah") || s.contains("ibnu aqil") -> "Nahwu"
            s.contains("fiq") || s.contains("fathul") || s.contains("safinat") || s.contains("safinah") || s.contains("sulam") || s.contains("kifayatul akhyar") || s.contains("bajuri") || s.contains("minhaj") || s.contains("muhadzdzab") -> "Fiqh"
            else -> null
        }
    }

    fun buildReport(
        santri: Santri,
        tahunAjaran: String,
        semester: String,
        allEvaluations: List<PenilaianSantri>,
        allHafalan: List<HafalanKitab>,
        kitabCatalog: List<Kitab>
    ): RaportSemesterSummary {
        val matchingEvals = allEvaluations.filter { p ->
            p.santriId == santri.id &&
                resolveTahunAjaran(p) == tahunAjaran &&
                resolveSemester(p) == semester
        }

        val evalsByFan = matchingEvals.groupBy { resolveFanIlmu(it, kitabCatalog) }
        val activeCatalogFans = kitabCatalog.mapNotNull { k ->
            canonical12Fan.firstOrNull { BahtsulFanIlmu.matchesFan(k.bidang, it) }
        }.toSet()

        val rows = canonical12Fan.map { fan ->
            val list = evalsByFan[fan].orEmpty()
            val kitabs = list.map { it.kitabDikaji.trim() }.filter { it.isNotBlank() }.distinct()
            val avg = if (list.isEmpty()) null else list.map { it.rataRata }.average().toInt()
            FanIlmuGradeRow(
                fanIlmu = fan,
                kitabNames = kitabs,
                assessmentCount = list.size,
                averageScore = avg,
                predikat = if (avg != null) predikatFor(avg) else "Belum Dinilai",
                isStudied = list.isNotEmpty() || fan in activeCatalogFans
            )
        }

        val assessedScores = rows.mapNotNull { it.averageScore }
        val semAvg = if (assessedScores.isEmpty()) null else assessedScores.average().toInt()

        val matchingHafalan = allHafalan.filter { h ->
            if (h.santriId != santri.id) return@filter false
            val m = extractMonth(h.tanggalSetoran)
            val y = extractYear(h.tanggalSetoran)
            if (m == null || y == null) true
            else {
                val hSem = if (m in 7..12) "Ganjil" else "Genap"
                val hTa = if (hSem == "Ganjil") "$y/${y + 1}" else "${y - 1}/$y"
                hSem == semester && hTa == tahunAjaran
            }
        }

        val sortedByDateDesc = matchingEvals.sortedByDescending { it.tanggal }
        return RaportSemesterSummary(
            santri = santri,
            tahunAjaran = tahunAjaran,
            semester = semester,
            fanRows = rows,
            assessedFanCount = assessedScores.size,
            totalAssessments = matchingEvals.size,
            semesterAverage = semAvg,
            semesterPredikat = if (semAvg != null) predikatFor(semAvg) else "Belum Dinilai",
            avgAdab = matchingEvals.takeIf { it.isNotEmpty() }?.map { it.nilaiAdab }?.average()?.toInt(),
            avgIbadah = matchingEvals.takeIf { it.isNotEmpty() }?.map { it.nilaiIbadah }?.average()?.toInt(),
            avgAkademik = matchingEvals.takeIf { it.isNotEmpty() }?.map { it.nilaiAkademik }?.average()?.toInt(),
            avgHafalan = matchingEvals.takeIf { it.isNotEmpty() }?.map { it.nilaiHafalan }?.average()?.toInt(),
            avgKebersihan = matchingEvals.takeIf { it.isNotEmpty() }?.map { it.nilaiKebersihan }?.average()?.toInt(),
            hafalanSummary = matchingHafalan,
            latestCatatan = sortedByDateDesc.firstOrNull { it.catatanUstaz.isNotBlank() }?.catatanUstaz.orEmpty(),
            latestTindakLanjut = sortedByDateDesc.firstOrNull { it.tindakLanjut.isNotBlank() }?.tindakLanjut.orEmpty()
        )
    }

    fun formatShareText(summary: RaportSemesterSummary, onlyStudied: Boolean): String = buildString {
        appendLine("*RAPORT SEMESTER SANTRI — MY RIMUT*")
        appendLine("Pondok Pesantren Riyadlul Muttaqien")
        appendLine("Tahun Ajaran: ${summary.tahunAjaran} • Semester ${summary.semester}")
        appendLine()
        appendLine("Nama Santri : ${summary.santri.namaLengkap}")
        appendLine("NIS / Kelas : ${summary.santri.nis} / ${summary.santri.kelas}")
        appendLine("Halaqoh     : ${summary.santri.kelompokKajian}")
        appendLine()
        appendLine("*Rekap Nilai Fan Ilmu:*")
        val displayRows = if (onlyStudied) summary.fanRows.filter { it.assessmentCount > 0 } else summary.fanRows
        if (displayRows.isEmpty()) {
            appendLine("- Belum ada penilaian pada semester ini.")
        } else {
            displayRows.forEachIndexed { idx, row ->
                val kitabSuffix = if (row.kitabNames.isNotEmpty()) " (${row.kitabNames.joinToString(", ")})" else ""
                val scoreText = row.averageScore?.let { "$it — ${row.predikat}" } ?: "Belum Dinilai"
                appendLine("${idx + 1}. ${row.fanIlmu}$kitabSuffix: $scoreText")
            }
        }
        appendLine()
        appendLine("Rata-Rata Semester: ${summary.semesterAverage?.toString() ?: "-"} (${summary.semesterPredikat})")
        if (summary.avgAdab != null) {
            appendLine("5 Aspek: Adab ${summary.avgAdab} | Ibadah ${summary.avgIbadah} | Keilmuan ${summary.avgAkademik} | Hafalan ${summary.avgHafalan} | Kebersihan ${summary.avgKebersihan}")
        }
        if (summary.hafalanSummary.isNotEmpty()) {
            appendLine()
            appendLine("*Setoran Hafalan Kitab (${summary.hafalanSummary.size}):*")
            summary.hafalanSummary.take(6).forEach { h ->
                appendLine("• ${h.kitabNama} (${h.babBagian}): ${h.status}, nilai ${h.nilai}")
            }
        }
        if (summary.latestCatatan.isNotBlank()) {
            appendLine()
            appendLine("Catatan Ustaz: ${summary.latestCatatan}")
        }
        if (summary.latestTindakLanjut.isNotBlank()) {
            appendLine("Tindak Lanjut: ${summary.latestTindakLanjut}")
        }
    }

    private fun extractYear(s: String): Int? =
        Regex("(20\\d{2})").find(s)?.groupValues?.get(1)?.toIntOrNull()

    private fun extractMonth(iso: String): Int? =
        Regex("^\\d{4}-(\\d{2})-\\d{2}").find(iso.trim())?.groupValues?.get(1)?.toIntOrNull()

    private fun monthFromPeriode(lower: String): Int? = when {
        lower.contains("jan") -> 1
        lower.contains("feb") -> 2
        lower.contains("mar") -> 3
        lower.contains("apr") -> 4
        lower.contains("mei") || lower.contains("may") -> 5
        lower.contains("jun") -> 6
        lower.contains("jul") -> 7
        lower.contains("agu") || lower.contains("aug") -> 8
        lower.contains("sep") -> 9
        lower.contains("okt") || lower.contains("oct") -> 10
        lower.contains("nov") -> 11
        lower.contains("des") || lower.contains("dec") -> 12
        else -> null
    }
}
