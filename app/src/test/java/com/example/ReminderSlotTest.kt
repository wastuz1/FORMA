package com.example

import com.example.data.local.ReminderSettings
import com.example.notifications.ReminderSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderSlotTest {

    @Test
    fun `formatMinutes formats hours and minutes with leading zeros`() {
        assertEquals("08:00", ReminderSlot.formatMinutes(8 * 60))
        assertEquals("13:05", ReminderSlot.formatMinutes(13 * 60 + 5))
        assertEquals("19:30", ReminderSlot.formatMinutes(19 * 60 + 30))
        assertEquals("21:00", ReminderSlot.formatMinutes(21 * 60))
    }

    @Test
    fun `masterEnabled gates all routine and night recap slots`() {
        val enabled = ReminderSettings(masterEnabled = true, morningEnabled = true, nightRecapEnabled = true)
        assertTrue(ReminderSlot.MORNING.isEnabled(enabled))
        assertTrue(ReminderSlot.NIGHT_RECAP.isEnabled(enabled))

        val disabledMaster = enabled.copy(masterEnabled = false)
        assertFalse(ReminderSlot.MORNING.isEnabled(disabledMaster))
        assertFalse(ReminderSlot.AFTERNOON.isEnabled(disabledMaster))
        assertFalse(ReminderSlot.EVENING.isEnabled(disabledMaster))
        assertFalse(ReminderSlot.NIGHT_RECAP.isEnabled(disabledMaster))
    }

    @Test
    fun `fromName falls back to NIGHT_RECAP on unknown input`() {
        assertEquals(ReminderSlot.MORNING, ReminderSlot.fromName("MORNING"))
        assertEquals(ReminderSlot.NIGHT_RECAP, ReminderSlot.fromName(null))
        assertEquals(ReminderSlot.NIGHT_RECAP, ReminderSlot.fromName("UNKNOWN"))
    }
}
