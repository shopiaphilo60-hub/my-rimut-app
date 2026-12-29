package com.example.data.raport

import com.example.data.model.HafalanKitab
import com.example.data.model.PenilaianSantri
import com.example.data.model.Santri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RaportSemesterEngineTest {

    private val sampleSantri = Santri(
        id = 1,
        nis = "RM-001",
        namaLengkap = "Ahmad Fauzi",
        jenisKelamin = "L",
        tempatLahir = "Garut",
        tanggalLahir = "2010-05-12",
        alamat = "Kp. Pesantren",
        noHp = "08123456780",
        namaAyah = "H. Abdullah",
        namaIbu = "Hj. Aminah",
        noHpWali = "08123456789",
        alamatWali = "Garut",
        kelas = "Ula A",
        kelompokKajian = "Halaqoh Fiqh",
        tanggalMasuk = "2026-07-10",
        status = "Aktif"
    )

    @Test
    fun buildReport_alwaysReturns12CanonicalFanRowsAndExcludesUnassessedFromAverage() {
        val evals = listOf(
            PenilaianSantri(
                id = 1,
                santriId = 1,
                santriNama = "Ahmad Fauzi",
                nis = "RM-001",
                kelas = "Ula A",
                kelompokKajian = "Halaqoh Fiqh",
                ustazId = 2,
                ustazNama = "Ust. Hasan",
                periode = "Oktober 2026",
                tanggal = "2026-10-15",
                kitabDikaji = "Fathul Qarib",
                fanIlmu = "",
                semester = "",
                tahunAjaran = "",
                nilaiAdab = 90,
                nilaiIbadah = 90,
                nilaiAkademik = 90,
                nilaiHafalan = 90,
                nilaiKebersihan = 90,
                rataRata = 90,
                predikat = "Mumtaz",
                catatanUstaz = "Sangat tekun"
            ),
            PenilaianSantri(
                id = 2,
                santriId = 1,
                santriNama = "Ahmad Fauzi",
                nis = "RM-001",
                kelas = "Ula A",
                kelompokKajian = "Halaqoh Nahwu",
                ustazId = 3,
                ustazNama = "Ust. Malik",
                periode = "Desember 2026",
                tanggal = "2026-12-05",
                kitabDikaji = "Al-Jurumiyyah",
                fanIlmu = "",
                semester = "Ganjil",
                tahunAjaran = "2026/2027",
                nilaiAdab = 80,
                nilaiIbadah = 80,
                nilaiAkademik = 80,
                nilaiHafalan = 80,
                nilaiKebersihan = 80,
                rataRata = 80,
                predikat = "Jayyid Jiddan"
            )
        )

        val hafalan = listOf(
            HafalanKitab(
                id = 10,
                santriId = 1,
                santriNama = "Ahmad Fauzi",
                nis = "RM-001",
                kitabId = 1,
                kitabNama = "Nadhom Imrithi",
                babBagian = "Bait 1-20",
                targetHafalan = "20 bait",
                hasilHafalan = "Lancar",
                tanggalSetoran = "2026-11-20",
                ustazPemeriksa = "Ust. Malik",
                nilai = 90,
                status = "Lancar"
            )
        )

        val report = RaportSemesterEngine.buildReport(
            santri = sampleSantri,
            tahunAjaran = "2026/2027",
            semester = "Ganjil",
            allEvaluations = evals,
            allHafalan = hafalan,
            kitabCatalog = emptyList()
        )

        assertEquals(12, report.fanRows.size)
        assertEquals(2, report.assessedFanCount)
        assertEquals(2, report.totalAssessments)
        // Average of 90 (Fiqh) and 80 (Nahwu) = 85; unassessed 10 fans must NOT pull it down
        assertEquals(85, report.semesterAverage)
        assertEquals("Jayyid Jiddan", report.semesterPredikat)

        val fiqh = report.fanRows.first { it.fanIlmu == "Fiqh" }
        assertEquals(90, fiqh.averageScore)

        val nahwu = report.fanRows.first { it.fanIlmu == "Nahwu" }
        assertEquals(80, nahwu.averageScore)

        val mantiq = report.fanRows.first { it.fanIlmu == "Mantiq" }
        assertNull(mantiq.averageScore)
        assertEquals("Belum Dinilai", mantiq.predikat)

        assertEquals(1, report.hafalanSummary.size)
        assertEquals(85, report.avgAdab)
        assertEquals("Sangat tekun", report.latestCatatan)
    }

    @Test
    fun detectFanByKeyword_mapsClassicKitabCorrectly() {
        assertEquals("Nahwu", RaportSemesterEngine.detectFanByKeyword("Alfiyah Ibnu Malik"))
        assertEquals("Sharaf", RaportSemesterEngine.detectFanByKeyword("Amtsilah Tashrifiyyah"))
        assertEquals("Tafsir & Ulumul Qur'an", RaportSemesterEngine.detectFanByKeyword("Tafsir Jalalain"))
        assertEquals("Hadis & Ulumul Hadis", RaportSemesterEngine.detectFanByKeyword("Bulughul Maram"))
        assertEquals("Tasawuf & Akhlak", RaportSemesterEngine.detectFanByKeyword("Bidayatul Hidayah"))
        assertEquals("Ushul Fiqh", RaportSemesterEngine.detectFanByKeyword("Al-Waraqat"))
        assertNotNull(RaportSemesterEngine.detectFanByKeyword("Safinatun Najah"))
    }

    @Test
    fun resolveSemesterAndTahunAjaran_handlesLegacyDates() {
        val ganjil = PenilaianSantri(
            santriId = 1, santriNama = "A", nis = "1", kelas = "X", kelompokKajian = "K",
            ustazId = 1, ustazNama = "U", periode = "September 2026", tanggal = "2026-09-12",
            nilaiAdab = 80, nilaiIbadah = 80, nilaiAkademik = 80, nilaiHafalan = 80, nilaiKebersihan = 80,
            rataRata = 80, predikat = "Jayyid Jiddan"
        )
        assertEquals("Ganjil", RaportSemesterEngine.resolveSemester(ganjil))
        assertEquals("2026/2027", RaportSemesterEngine.resolveTahunAjaran(ganjil))

        val genap = ganjil.copy(periode = "Maret 2027", tanggal = "2027-03-10")
        assertEquals("Genap", RaportSemesterEngine.resolveSemester(genap))
        assertEquals("2026/2027", RaportSemesterEngine.resolveTahunAjaran(genap))
    }

    @Test
    fun formatShareText_respectsOnlyStudiedFlag() {
        val eval = PenilaianSantri(
            santriId = 1, santriNama = "Ahmad Fauzi", nis = "RM-001", kelas = "Ula A", kelompokKajian = "Fiqh",
            ustazId = 1, ustazNama = "Ust. Hasan", periode = "Des 2026", tanggal = "2026-12-01",
            kitabDikaji = "Safinatun Najah", fanIlmu = "Fiqh", semester = "Ganjil", tahunAjaran = "2026/2027",
            nilaiAdab = 92, nilaiIbadah = 90, nilaiAkademik = 88, nilaiHafalan = 90, nilaiKebersihan = 90,
            rataRata = 90, predikat = "Mumtaz"
        )
        val report = RaportSemesterEngine.buildReport(sampleSantri, "2026/2027", "Ganjil", listOf(eval), emptyList(), emptyList())
        val studiedOnly = RaportSemesterEngine.formatShareText(report, onlyStudied = true)
        assertTrue(studiedOnly.contains("Fiqh"))
        assertTrue(!studiedOnly.contains("Belum Dinilai"))

        val all12 = RaportSemesterEngine.formatShareText(report, onlyStudied = false)
        assertTrue(all12.contains("Mantiq"))
        assertTrue(all12.contains("Belum Dinilai"))
    }
}
