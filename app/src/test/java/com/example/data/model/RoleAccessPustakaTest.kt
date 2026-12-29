package com.example.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleAccessPustakaTest {

    @Test
    fun pustakaAndKalkulator_hiddenFromWaliSantriAndJamaah() {
        assertFalse(RoleAccess.canViewPustakaAndKalkulator(UserRole.WALI_SANTRI, isAlsoUstaz = false))
        assertFalse(RoleAccess.canViewPustakaAndKalkulator(UserRole.JAMAAH, isAlsoUstaz = false))
    }

    @Test
    fun pustakaAndKalkulator_allowedForDualRoleUstazAndOtherRoles() {
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.WALI_SANTRI, isAlsoUstaz = true))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.JAMAAH, isAlsoUstaz = true))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.USTAZ))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.ADMIN))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.PIMPINAN))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.SUPER_ADMIN))
        assertTrue(RoleAccess.canViewPustakaAndKalkulator(UserRole.ALUMNI))
    }
}
