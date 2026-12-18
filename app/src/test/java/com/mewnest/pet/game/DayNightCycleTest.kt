package com.mewnest.pet.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class DayNightCycleTest {

    @Test
    fun daytimeHoursReturnFalseAndNightHoursReturnTrue() {
        val noon = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC)
        val morning = Clock.fixed(Instant.parse("2026-12-18T06:00:00Z"), ZoneOffset.UTC)
        val evening = Clock.fixed(Instant.parse("2026-12-18T19:00:00Z"), ZoneOffset.UTC)
        val midnight = Clock.fixed(Instant.parse("2026-12-18T02:00:00Z"), ZoneOffset.UTC)

        assertFalse(DayNightCycle.isNight(noon))
        assertFalse(DayNightCycle.isNight(morning))
        assertTrue(DayNightCycle.isNight(evening))
        assertTrue(DayNightCycle.isNight(midnight))
    }
}
