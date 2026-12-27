package com.example.bahtsul

import com.example.bahtsul.data.BahtsulAccessPolicy
import com.example.bahtsul.data.normalizeArabic
import com.example.bahtsul.data.sha256Short
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.UserRole
import org.junit.Assert.*
import org.junit.Test

class BahtsulModelsTest {

    @Test
    fun normalizeArabic_stripsHarakatAndUnifiesAlif() {
        val berharakat = "الْحَمْدُ لِلَّهِ إِذَا أَقَامَ الصَّلَاةَ"
        val gundul = "الحمد لله اذا اقام الصلاه"
        assertEquals(normalizeArabic(gundul), normalizeArabic(berharakat))
    }

    @Test
    fun rbac_deniesWaliOnlyAndJamaahOnly_allowsDualRoles() {
        val approved = "APPROVED"
        val waliOnly = CloudUserProfile(uid = "1", roleCode = "WALI_SANTRI", status = approved)
        val jamaahOnly = CloudUserProfile(uid = "2", roleCode = "JAMAAH", status = approved)
        val waliAlumni = CloudUserProfile(uid = "3", roleCode = "WALI_SANTRI", status = approved, isAlsoAlumni = true)
        val waliUstaz = CloudUserProfile(uid = "4", roleCode = "WALI_SANTRI", status = approved, isAlsoUstaz = true)
        val alumni = CloudUserProfile(uid = "5", roleCode = "ALUMNI", status = approved)
        val ustaz = CloudUserProfile(uid = "6", roleCode = "USTAZ", status = approved)
        val admin = CloudUserProfile(uid = "7", roleCode = "ADMIN", status = approved)
        val pimpinan = CloudUserProfile(uid = "8", roleCode = "PIMPINAN", status = approved)
        val superAdmin = CloudUserProfile(uid = "9", roleCode = "SUPER_ADMIN", status = approved)

        assertFalse(BahtsulAccessPolicy.canAccess(UserRole.WALI_SANTRI, waliOnly))
        assertFalse(BahtsulAccessPolicy.canAccess(UserRole.JAMAAH, jamaahOnly))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.WALI_SANTRI, waliAlumni))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.WALI_SANTRI, waliUstaz))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.ALUMNI, alumni))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.USTAZ, ustaz))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.ADMIN, admin))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.PIMPINAN, pimpinan))
        assertTrue(BahtsulAccessPolicy.canAccess(UserRole.SUPER_ADMIN, superAdmin))
    }

    @Test
    fun rbac_onlyPimpinanAndSuperAdminCanRatify() {
        assertTrue(BahtsulAccessPolicy.canRatifyDecision(UserRole.SUPER_ADMIN))
        assertTrue(BahtsulAccessPolicy.canRatifyDecision(UserRole.PIMPINAN))
        assertFalse(BahtsulAccessPolicy.canRatifyDecision(UserRole.ADMIN))
        assertFalse(BahtsulAccessPolicy.canRatifyDecision(UserRole.USTAZ))
        assertFalse(BahtsulAccessPolicy.canRatifyDecision(UserRole.ALUMNI))
        assertFalse(BahtsulAccessPolicy.canRatifyDecision(UserRole.WALI_SANTRI))
        assertFalse(BahtsulAccessPolicy.canRatifyDecision(UserRole.JAMAAH))
    }

    @Test
    fun dedupChecksum_isDeterministic() {
        val h1 = sha256Short("fathul qarib|ibnu qasim|dar al-fikr")
        val h2 = sha256Short("fathul qarib|ibnu qasim|dar al-fikr")
        val h3 = sha256Short("fathul muin|zainuddin al-malibari|dar al-fikr")
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)
    }

    @Test
    fun stripHarakat_removesTashkeelAndKeepsOriginalLetters() {
        val vocalized = "إِذَا بَلَغَ الْمَاءُ قُلَّتَيْنِ لَمْ يَحْمِلِ الْخَبَثَ"
        val bare = com.example.bahtsul.data.stripHarakat(vocalized)
        assertEquals("إذا بلغ الماء قلتين لم يحمل الخبث", bare)
        assertFalse(bare.contains('\u064E')) // fatha
        assertFalse(bare.contains('\u0650')) // kasra
        assertFalse(bare.contains('\u064F')) // damma
        assertFalse(bare.contains('\u0651')) // shadda
        assertFalse(bare.contains('\u0652')) // sukun
    }

    @Test
    fun ibarohQuote_firestoreRoundTripStripsHarakatAndPreservesFlag() {
        val original = com.example.bahtsul.data.IbarohQuote(
            arabicText = "لَا ضَرَرَ وَلَا ضِرَارَ",
            translationId = "Tidak boleh membahayakan diri sendiri dan orang lain.",
            kitabSource = "Al-Asybah wan Nazhair",
            isVerified = false
        )
        val map = original.toFirestoreMap()
        val restored = com.example.bahtsul.data.IbarohQuote.fromFirestoreMap(map)
        assertNotNull(restored)
        assertEquals("لا ضرر ولا ضرار", restored!!.arabicText)
        assertEquals("Al-Asybah wan Nazhair", restored.kitabSource)
        assertFalse(restored.isVerified)
    }

    @Test
    fun privateQaEntry_backwardCompatibleAndFiltersSelectedMazhabs() {
        val legacy = com.example.bahtsul.data.PrivateQaEntry(
            id = "old_1",
            question = "Hukum qunut subuh",
            selectedMazhabCodes = emptyList()
        )
        assertEquals(4, legacy.effectiveMazhabCodes().size)
        assertEquals(4, legacy.toFourMadzhabAnswer().selectedAnswers().size)

        val scoped = com.example.bahtsul.data.PrivateQaEntry(
            id = "new_1",
            question = "Hukum sentuh kulit suami istri",
            selectedMazhabCodes = listOf("SYAFIYYAH", "HANAFIYAH")
        )
        val selected = scoped.toFourMadzhabAnswer().selectedAnswers().map { it.mazhabCode }
        assertEquals(listOf("SYAFIYYAH", "HANAFIYAH"), selected)
    }
}
