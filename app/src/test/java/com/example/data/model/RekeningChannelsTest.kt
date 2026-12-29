package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RekeningChannelsTest {

    @Test
    fun matchesPurpose_separatesBulananAndJajanStrictly() {
        assertTrue(RekeningChannels.matchesPurpose("Uang Bulanan", "Kirim Uang Anak", "Uang Bulanan"))
        assertFalse(RekeningChannels.matchesPurpose("Uang Bulanan", "Kirim Uang Anak", "Uang Jajan"))

        assertTrue(RekeningChannels.matchesPurpose("Uang Jajan", "Kirim Uang Anak", "Uang Jajan"))
        assertFalse(RekeningChannels.matchesPurpose("Uang Jajan", "Kirim Uang Anak", "Uang Bulanan"))

        // Sender preview (jenisAnak = null) shows both Bulanan and Jajan
        assertTrue(RekeningChannels.matchesPurpose("Uang Bulanan", "Kirim Uang Anak", null))
        assertTrue(RekeningChannels.matchesPurpose("Uang Jajan", "Kirim Uang Anak", null))
        assertFalse(RekeningChannels.matchesPurpose("Zakat", "Kirim Uang Anak", null))
    }

    @Test
    fun matchesPurpose_preservesSemuaAndLegacyKirimUangAnak() {
        assertTrue(RekeningChannels.matchesPurpose("Semua", "Kirim Uang Anak", "Uang Bulanan"))
        assertTrue(RekeningChannels.matchesPurpose("Semua", "Kirim Uang Anak", "Uang Jajan"))
        assertTrue(RekeningChannels.matchesPurpose("Semua", "Zakat"))
        assertTrue(RekeningChannels.matchesPurpose("Semua", "Shodaqoh"))

        assertTrue(RekeningChannels.matchesPurpose("Kirim Uang Anak", "Kirim Uang Anak", "Uang Bulanan"))
        assertTrue(RekeningChannels.matchesPurpose("Kirim Uang Anak", "Kirim Uang Anak", "Uang Jajan"))
        assertFalse(RekeningChannels.matchesPurpose("Kirim Uang Anak", "Zakat"))
    }

    @Test
    fun isEWallet_andPaymentMethodLabel_detectCommonIndonesianEWallets() {
        assertTrue(RekeningChannels.isEWallet("DANA"))
        assertTrue(RekeningChannels.isEWallet("GoPay"))
        assertTrue(RekeningChannels.isEWallet("OVO"))
        assertTrue(RekeningChannels.isEWallet("ShopeePay"))
        assertTrue(RekeningChannels.isEWallet("LinkAja"))
        assertTrue(RekeningChannels.isEWallet("Custom Wallet", "E-Wallet"))

        assertFalse(RekeningChannels.isEWallet("BSI", "Bank"))
        assertFalse(RekeningChannels.isEWallet("BRI"))

        assertEquals("E-Wallet DANA", RekeningChannels.paymentMethodLabel("DANA", "E-Wallet"))
        assertEquals("Transfer BSI", RekeningChannels.paymentMethodLabel("BSI", "Bank"))
    }
}
