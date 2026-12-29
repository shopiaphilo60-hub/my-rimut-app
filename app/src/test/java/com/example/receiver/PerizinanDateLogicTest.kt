package com.example.receiver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerizinanDateLogicTest {

    @Test
    fun durationDaysInclusive_calculatesSingleAndMultiDayCorrectly() {
        assertEquals(1, PerizinanReminderReceiver.durationDaysInclusive("2026-12-28", "2026-12-28"))
        assertEquals(3, PerizinanReminderReceiver.durationDaysInclusive("2026-12-28", "2026-12-30"))
        assertEquals(5, PerizinanReminderReceiver.durationDaysInclusive("2026-12-29", "2027-01-02"))
    }

    @Test
    fun durationDaysInclusive_isSafeOnReversedOrInvalidDates() {
        assertEquals(1, PerizinanReminderReceiver.durationDaysInclusive("2026-12-30", "2026-12-28"))
        assertEquals(1, PerizinanReminderReceiver.durationDaysInclusive("invalid", "2026-12-28"))
    }

    @Test
    fun isDateWithinRange_handlesMultiDayAndSingleDayRanges() {
        assertTrue(PerizinanReminderReceiver.isDateWithinRange("2026-12-28", "2026-12-28", "2026-12-30"))
        assertTrue(PerizinanReminderReceiver.isDateWithinRange("2026-12-29", "2026-12-28", "2026-12-30"))
        assertTrue(PerizinanReminderReceiver.isDateWithinRange("2026-12-30", "2026-12-28", "2026-12-30"))
        assertFalse(PerizinanReminderReceiver.isDateWithinRange("2026-12-27", "2026-12-28", "2026-12-30"))
        assertFalse(PerizinanReminderReceiver.isDateWithinRange("2026-12-31", "2026-12-28", "2026-12-30"))
        assertFalse(PerizinanReminderReceiver.isDateWithinRange("bad", "2026-12-28", "2026-12-30"))
    }

    @Test
    fun parseDateTimeMillis_parsesValidIsoAndRejectsMalformed() {
        assertNotNull(PerizinanReminderReceiver.parseDateTimeMillis("2026-12-30", "16:30"))
        assertNull(PerizinanReminderReceiver.parseDateTimeMillis("30-12-2026", "16:30"))
        assertNull(PerizinanReminderReceiver.parseDateTimeMillis("2026-13-01", "16:30"))
    }
}
