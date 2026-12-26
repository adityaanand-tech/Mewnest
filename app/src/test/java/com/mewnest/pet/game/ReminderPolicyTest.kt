package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class ReminderPolicyTest {

    private val daytimeClock = Clock.fixed(Instant.parse("2026-12-18T14:00:00Z"), ZoneOffset.UTC)

    @Test
    fun postsHungryReminderWithPetNameWhenHungerBelow25() {
        val decision = ReminderPolicy.evaluate(
            petName = "Mochi",
            stats = PetStats(hunger = 20f, happiness = 80f, energy = 80f, cleanliness = 80f),
            isSleeping = false,
            notificationsEnabled = true,
            quietHoursStart = 22,
            quietHoursEnd = 8,
            lastReminderSentAt = 0L,
            clock = daytimeClock
        )

        assertTrue(decision is ReminderDecision.Post)
        val post = decision as ReminderDecision.Post
        assertTrue(post.title.contains("Mochi"))
        assertTrue(post.body.contains("Mochi"))
    }

    @Test
    fun postsMissYouReminderWhenHappinessBelow25() {
        val decision = ReminderPolicy.evaluate(
            petName = "Mew",
            stats = PetStats(hunger = 70f, happiness = 18f, energy = 80f, cleanliness = 80f),
            isSleeping = false,
            notificationsEnabled = true,
            quietHoursStart = 22,
            quietHoursEnd = 8,
            lastReminderSentAt = 0L,
            clock = daytimeClock
        )

        assertTrue(decision is ReminderDecision.Post)
        val post = decision as ReminderDecision.Post
        assertTrue(post.title.contains("Mew"))
    }

    @Test
    fun skipsWhenSleepingOrDisabledOrHealthy() {
        val hungry = PetStats(hunger = 15f, happiness = 15f, energy = 80f, cleanliness = 80f)

        assertEquals(
            ReminderDecision.Skip,
            ReminderPolicy.evaluate("Mew", hungry, isSleeping = true, notificationsEnabled = true, 22, 8, 0L, daytimeClock)
        )
        assertEquals(
            ReminderDecision.Skip,
            ReminderPolicy.evaluate("Mew", hungry, isSleeping = false, notificationsEnabled = false, 22, 8, 0L, daytimeClock)
        )
        assertEquals(
            ReminderDecision.Skip,
            ReminderPolicy.evaluate(
                "Mew",
                PetStats(hunger = 50f, happiness = 50f, energy = 50f, cleanliness = 50f),
                isSleeping = false,
                notificationsEnabled = true,
                22,
                8,
                0L,
                daytimeClock
            )
        )
    }

    @Test
    fun skipsDuringWrapAroundQuietHours() {
        assertTrue(ReminderPolicy.isInQuietHours(hour = 23, startHour = 22, endHour = 8))
        assertTrue(ReminderPolicy.isInQuietHours(hour = 7, startHour = 22, endHour = 8))
        assertFalse(ReminderPolicy.isInQuietHours(hour = 8, startHour = 22, endHour = 8))
        assertFalse(ReminderPolicy.isInQuietHours(hour = 14, startHour = 22, endHour = 8))

        val nightClock = Clock.fixed(Instant.parse("2026-12-18T23:30:00Z"), ZoneOffset.UTC)
        val decision = ReminderPolicy.evaluate(
            petName = "Mew",
            stats = PetStats(hunger = 12f, happiness = 60f, energy = 60f, cleanliness = 60f),
            isSleeping = false,
            notificationsEnabled = true,
            quietHoursStart = 22,
            quietHoursEnd = 8,
            lastReminderSentAt = 0L,
            clock = nightClock
        )
        assertEquals(ReminderDecision.Skip, decision)
    }

    @Test
    fun enforcesFourHourCooldownBetweenReminders() {
        val now = daytimeClock.millis()
        val hungry = PetStats(hunger = 18f, happiness = 60f, energy = 60f, cleanliness = 60f)

        val tooSoon = ReminderPolicy.evaluate(
            petName = "Mew",
            stats = hungry,
            isSleeping = false,
            notificationsEnabled = true,
            quietHoursStart = 22,
            quietHoursEnd = 8,
            lastReminderSentAt = now - (3L * 3_600_000L + 3_540_000L), // 3h 59m ago
            clock = daytimeClock
        )
        assertEquals(ReminderDecision.Skip, tooSoon)

        val allowed = ReminderPolicy.evaluate(
            petName = "Mew",
            stats = hungry,
            isSleeping = false,
            notificationsEnabled = true,
            quietHoursStart = 22,
            quietHoursEnd = 8,
            lastReminderSentAt = now - 4L * 3_600_000L, // exactly 4h ago
            clock = daytimeClock
        )
        assertTrue(allowed is ReminderDecision.Post)
    }

    @Test
    fun handlesMidnightBoundaryAndTimezoneShiftCorrectly() {
        val hungry = PetStats(hunger = 18f, happiness = 80f, energy = 80f, cleanliness = 80f)
        val instant = Instant.parse("2026-12-24T17:30:00Z")
        // In UTC (17:30), 22:00..08:00 is awake daytime -> Post
        val utcClock = Clock.fixed(instant, ZoneOffset.UTC)
        assertTrue(
            ReminderPolicy.evaluate("Mochi", hungry, false, true, 22, 8, 0L, utcClock) is ReminderDecision.Post
        )
        // Same instant in Asia/Tokyo (+09:00 -> 02:30 AM next day) falls inside quiet hours -> Skip
        val tokyoClock = Clock.fixed(instant, ZoneId.of("Asia/Tokyo"))
        assertEquals(
            ReminderDecision.Skip,
            ReminderPolicy.evaluate("Mochi", hungry, false, true, 22, 8, 0L, tokyoClock)
        )
    }
}
