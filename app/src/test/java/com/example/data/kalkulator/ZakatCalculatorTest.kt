package com.example.data.kalkulator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZakatCalculatorTest {

    @Test
    fun maal_belowNishabOrWithoutHaul_isNotWajib() {
        val below = ZakatCalculator.calculateMaal(
            totalHarta = 50_000_000L,
            hutangJatuhTempo = 0L,
            hargaEmasPerGram = 1_400_000L,
            sudahHaul = true
        )
        assertFalse(below.isWajib)
        assertEquals(0L, below.zakatNominalRupiah)

        val noHaul = ZakatCalculator.calculateMaal(
            totalHarta = 200_000_000L,
            hutangJatuhTempo = 0L,
            hargaEmasPerGram = 1_400_000L,
            sudahHaul = false
        )
        assertFalse(noHaul.isWajib)
        assertEquals(0L, noHaul.zakatNominalRupiah)
    }

    @Test
    fun maal_aboveNishabWithHaul_computes2Point5Percent() {
        val res = ZakatCalculator.calculateMaal(
            totalHarta = 200_000_000L,
            hutangJatuhTempo = 20_000_000L,
            hargaEmasPerGram = 1_400_000L,
            sudahHaul = true
        )
        assertTrue(res.isWajib)
        assertEquals(4_500_000L, res.zakatNominalRupiah) // 2.5% * 180jt
    }

    @Test
    fun profesi_computesMonthlyNishabAndZakat() {
        // Nishab bulanan = (85 * 1.400.000) / 12 = 9.916.666
        val res = ZakatCalculator.calculateProfesi(
            penghasilanBulanan = 15_000_000L,
            kebutuhanPokokBulanan = 3_000_000L,
            hargaEmasPerGram = 1_400_000L
        )
        assertTrue(res.isWajib)
        assertEquals(300_000L, res.zakatNominalRupiah) // 2.5% * 12jt
    }

    @Test
    fun pertanian_applies5PercentPaidIrrigationAnd10PercentRainfed() {
        val rain = ZakatCalculator.calculatePertanian(
            hasilPanenKg = 1000.0,
            isGabah = true,
            irigasiBerbayar = false,
            hargaPerKg = 6_000L
        )
        assertTrue(rain.isWajib)
        assertEquals(600_000L, rain.zakatNominalRupiah) // 10% * 1000kg * 6000

        val pump = ZakatCalculator.calculatePertanian(
            hasilPanenKg = 1000.0,
            isGabah = true,
            irigasiBerbayar = true,
            hargaPerKg = 6_000L
        )
        assertTrue(pump.isWajib)
        assertEquals(300_000L, pump.zakatNominalRupiah) // 5% * 1000kg * 6000
    }

    @Test
    fun fitrah_uses2Point75KgPerPerson() {
        val res = ZakatCalculator.calculateFitrah(jumlahJiwa = 4, hargaBerasPerKg = 15_000L)
        assertTrue(res.isWajib)
        assertEquals(165_000L, res.zakatNominalRupiah) // 4 * 2.75 * 15.000
    }
}
