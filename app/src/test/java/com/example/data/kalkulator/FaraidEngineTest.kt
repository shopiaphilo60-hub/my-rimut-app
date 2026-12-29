package com.example.data.kalkulator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FaraidEngineTest {

    @Test
    fun normalSonAndDaughter_getsTwoToOneRatio() {
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 90_000_000L,
                sons = 1,
                daughters = 1
            )
        )
        assertFalse(result.isAul)
        assertFalse(result.isRadd)
        val sonRow = result.shares.first { it.heirLabel.contains("Anak Laki-laki") }
        val daughterRow = result.shares.first { it.heirLabel.contains("Anak Perempuan") }
        assertEquals(60_000_000L, sonRow.totalRupiah)
        assertEquals(30_000_000L, daughterRow.totalRupiah)
    }

    @Test
    fun hijab_grandfatherBlockedByFather_siblingsBlockedBySon() {
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 120_000_000L,
                sons = 1,
                hasFather = true,
                hasPaternalGrandfather = true,
                fullBrothers = 2
            )
        )
        val kakek = result.shares.first { it.heirLabel.contains("Kakek") }
        val saudara = result.shares.first { it.heirLabel.contains("Saudara Laki-laki Kandung") }
        assertTrue(kakek.isBlocked)
        assertTrue(saudara.isBlocked)
        assertEquals(0L, kakek.totalRupiah)
        assertEquals(0L, saudara.totalRupiah)
    }

    @Test
    fun aul_wifeTwoFullSistersMotherMaternalSiblings() {
        // Suami (1/2) + 2 Saudari Kandung (2/3) + Ibu (1/6) -> Asal Masalah 6 naik ('aul) ke 8
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 80_000_000L,
                pewarisGender = PewarisGender.PEREMPUAN,
                hasSpouse = true,
                hasMother = true,
                fullSisters = 2
            )
        )
        assertTrue("Kasus 1/2 + 2/3 + 1/6 harus 'Aul", result.isAul)
        assertEquals(6, result.asalMasalahAwal)
        assertEquals(8, result.asalMasalahAkhir)
        val suami = result.shares.first { it.heirLabel.contains("Suami") }
        val ibu = result.shares.first { it.heirLabel.contains("Ibu") }
        val saudari = result.shares.first { it.heirLabel.contains("Saudara Perempuan Kandung") }
        assertEquals(30_000_000L, suami.totalRupiah)
        assertEquals(10_000_000L, ibu.totalRupiah)
        assertEquals(40_000_000L, saudari.totalRupiah)
    }

    @Test
    fun radd_excludesSpousePerSyafiiyahMutamad() {
        // Istri (1/4) + Ibu (1/3) -> sisa 5/12 diradd ke Ibu saja (bukan Istri)
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 120_000_000L,
                pewarisGender = PewarisGender.LAKI_LAKI,
                hasSpouse = true,
                hasMother = true
            )
        )
        assertTrue("Kasus Istri + Ibu harus Radd", result.isRadd)
        val istri = result.shares.first { it.heirLabel.contains("Istri") }
        val ibu = result.shares.first { it.heirLabel.contains("Ibu") }
        assertEquals(30_000_000L, istri.totalRupiah) // tetap 1/4
        assertEquals(90_000_000L, ibu.totalRupiah)   // dapat seluruh sisa (3/4)
    }

    @Test
    fun gharawain_husbandMotherFather() {
        // Suami (1/2) + Ibu (1/3 sisa = 1/6) + Ayah (2/3 sisa = 1/3)
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 60_000_000L,
                pewarisGender = PewarisGender.PEREMPUAN,
                hasSpouse = true,
                hasMother = true,
                hasFather = true
            )
        )
        assertTrue("Harus terdeteksi Gharawain / Umariyyatain", result.isGharawain)
        val suami = result.shares.first { it.heirLabel.contains("Suami") }
        val ibu = result.shares.first { it.heirLabel.contains("Ibu") }
        val ayah = result.shares.first { it.heirLabel.contains("Ayah") }
        assertEquals(30_000_000L, suami.totalRupiah)
        assertEquals(10_000_000L, ibu.totalRupiah)
        assertEquals(20_000_000L, ayah.totalRupiah)
    }

    @Test
    fun wasiatAboveOneThird_isCappedToOneThird() {
        val result = FaraidEngine.calculate(
            FaraidInput(
                totalTirkah = 90_000_000L,
                wasiatDiminta = 50_000_000L,
                sons = 1
            )
        )
        assertEquals(30_000_000L, result.wasiatSah)
        assertEquals(60_000_000L, result.hartaWarisBersih)
        assertNotNull(result.wasiatDipotongNote)
    }
}
