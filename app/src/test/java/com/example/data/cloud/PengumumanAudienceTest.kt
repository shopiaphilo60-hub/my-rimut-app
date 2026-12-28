package com.example.data.cloud

import com.example.data.model.UserRole
import org.junit.Assert.*
import org.junit.Test

class PengumumanAudienceTest {

    @Test
    fun formatAndParse_supportsAllSingleTwoThreeAndFullNormalization() {
        assertEquals("Semua Pengguna", CloudPayloadMapper.formatPengumumanTargets(emptySet(), isAll = true))
        assertEquals("Wali Santri", CloudPayloadMapper.formatPengumumanTargets(setOf("Wali Santri"), isAll = false))
        assertEquals(
            "Wali Santri, Ustaz",
            CloudPayloadMapper.formatPengumumanTargets(setOf("Ustaz", "Wali Santri"), isAll = false)
        )
        assertEquals(
            "Wali Santri, Alumni, Jama'ah",
            CloudPayloadMapper.formatPengumumanTargets(setOf("Jama'ah", "Alumni", "Wali Santri"), isAll = false)
        )
        // Selecting all 5 specific roles collapses cleanly back to Semua Pengguna
        assertEquals(
            "Semua Pengguna",
            CloudPayloadMapper.formatPengumumanTargets(
                CloudPayloadMapper.PENGUMUMAN_TARGET_OPTIONS.toSet(),
                isAll = false
            )
        )

        assertEquals(
            listOf("Wali Santri", "Ustaz", "Alumni"),
            CloudPayloadMapper.parsePengumumanTargets("Wali Santri, Ustaz, Alumni")
        )
        assertEquals(
            listOf("Semua Pengguna"),
            CloudPayloadMapper.parsePengumumanTargets("Semua Pengguna")
        )
    }

    @Test
    fun matchesAudience_singleWaliSantriDoesNotLeakToUstaz() {
        val target = "Wali Santri"
        assertTrue(CloudPayloadMapper.matchesAudience(target, UserRole.WALI_SANTRI))
        assertFalse(CloudPayloadMapper.matchesAudience(target, UserRole.USTAZ))
        assertFalse(CloudPayloadMapper.matchesAudience(target, UserRole.ALUMNI))
        assertFalse(CloudPayloadMapper.matchesAudience(target, UserRole.JAMAAH))
        // Admin, Super Admin, Pimpinan always see every announcement
        assertTrue(CloudPayloadMapper.matchesAudience(target, UserRole.SUPER_ADMIN))
        assertTrue(CloudPayloadMapper.matchesAudience(target, UserRole.ADMIN))
        assertTrue(CloudPayloadMapper.matchesAudience(target, UserRole.PIMPINAN))
    }

    @Test
    fun matchesAudience_twoAndThreeTargetsAndDualRolesWork() {
        val two = "Alumni, Jama'ah"
        assertTrue(CloudPayloadMapper.matchesAudience(two, UserRole.ALUMNI))
        assertTrue(CloudPayloadMapper.matchesAudience(two, UserRole.JAMAAH))
        assertFalse(CloudPayloadMapper.matchesAudience(two, UserRole.USTAZ))
        assertFalse(CloudPayloadMapper.matchesAudience(two, UserRole.WALI_SANTRI))
        // Dual role Wali Santri who is also Alumni receives it
        assertTrue(CloudPayloadMapper.matchesAudience(two, UserRole.WALI_SANTRI, isAlsoAlumni = true))

        val three = "Wali Santri, Ustaz, Pengurus"
        assertTrue(CloudPayloadMapper.matchesAudience(three, UserRole.WALI_SANTRI))
        assertTrue(CloudPayloadMapper.matchesAudience(three, UserRole.USTAZ))
        assertFalse(CloudPayloadMapper.matchesAudience(three, UserRole.ALUMNI))
        assertFalse(CloudPayloadMapper.matchesAudience(three, UserRole.JAMAAH))
    }

    @Test
    fun matchesAudience_semuaPenggunaMatchesEveryRole() {
        val all = "Semua Pengguna"
        UserRole.entries.forEach { role ->
            assertTrue("Expected $role to match $all", CloudPayloadMapper.matchesAudience(all, role))
        }
    }
}
