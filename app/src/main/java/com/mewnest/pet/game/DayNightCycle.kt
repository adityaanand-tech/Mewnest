package com.mewnest.pet.game

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/**
 * Determines day vs night visuals from the device clock.
 * Pure Kotlin (no Android imports).
 */
object DayNightCycle {
    const val DAY_START_HOUR = 6
    const val NIGHT_START_HOUR = 19

    fun isNight(clock: Clock): Boolean {
        val hour = Instant.ofEpochMilli(clock.millis())
            .atZone(clock.zone ?: ZoneId.systemDefault())
            .hour
        return hour < DAY_START_HOUR || hour >= NIGHT_START_HOUR
    }
}
