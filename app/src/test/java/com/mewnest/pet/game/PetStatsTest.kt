package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Test

class PetStatsTest {

    @Test
    fun moodReflectsLowestStatAndThresholds() {
        assertEquals(
            PetMood.HAPPY,
            PetStats(hunger = 75f, happiness = 80f, energy = 90f, cleanliness = 71f).mood()
        )
        assertEquals(
            PetMood.NEUTRAL,
            PetStats(hunger = 70f, happiness = 80f, energy = 90f, cleanliness = 85f).mood()
        )
        assertEquals(
            PetMood.HUNGRY,
            PetStats(hunger = 20f, happiness = 24f, energy = 90f, cleanliness = 85f).mood()
        )
        assertEquals(
            PetMood.SLEEPY,
            PetStats(hunger = 40f, happiness = 40f, energy = 18f, cleanliness = 85f).mood()
        )
        assertEquals(
            PetMood.SAD,
            PetStats(hunger = 60f, happiness = 22f, energy = 60f, cleanliness = 60f).mood()
        )
        assertEquals(
            PetMood.ANGRY,
            PetStats(hunger = 60f, happiness = 12f, energy = 60f, cleanliness = 60f).mood()
        )
        assertEquals(
            PetMood.SAD,
            PetStats(hunger = 60f, happiness = 60f, energy = 60f, cleanliness = 15f).mood()
        )
        assertEquals(
            PetMood.SLEEPING,
            PetStats(hunger = 15f, happiness = 15f, energy = 15f, cleanliness = 15f).mood(isSleeping = true)
        )
    }

    @Test
    fun decayCapsAt24HoursAndRespectsFloor10() {
        val stats = PetStats(hunger = 100f, happiness = 100f, energy = 100f, cleanliness = 100f)
        val after48Hours = stats.applyDecay(elapsedMillis = 48L * 3_600_000L, isSleeping = false)

        // 24h * 8/h = 192 -> floored at 10; 24h * 4/h = 96 -> floored at 10
        assertEquals(GameBalance.STAT_MIN, after48Hours.hunger, 0.001f)
        assertEquals(GameBalance.STAT_MIN, after48Hours.happiness, 0.001f)
        assertEquals(GameBalance.STAT_MIN, after48Hours.energy, 0.001f)
        assertEquals(GameBalance.STAT_MIN, after48Hours.cleanliness, 0.001f)
    }

    @Test
    fun clampedReplacesNonFiniteStatsWithInitialValue() {
        val corrupted = PetStats(
            hunger = Float.NaN,
            happiness = Float.POSITIVE_INFINITY,
            energy = Float.NEGATIVE_INFINITY,
            cleanliness = 5f
        ).clamped()

        assertEquals(GameBalance.INITIAL_STAT_VALUE, corrupted.hunger, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, corrupted.happiness, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, corrupted.energy, 0.001f)
        assertEquals(GameBalance.STAT_MIN, corrupted.cleanliness, 0.001f)
    }
}
