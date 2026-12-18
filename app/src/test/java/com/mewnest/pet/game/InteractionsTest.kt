package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractionsTest {

    @Test
    fun feedActionAppliesFoodValuesAndClamps() {
        val hungry = PetStats(hunger = 50f, happiness = 50f, energy = 50f, cleanliness = 50f)

        val afterFish = FeedAction.apply(hungry, FoodType.FISH)
        assertEquals(90f, afterFish.hunger, 0.001f)
        assertEquals(55f, afterFish.happiness, 0.001f)
        assertEquals(48f, afterFish.energy, 0.001f)

        val afterTreat = FeedAction.apply(hungry, FoodType.TREAT)
        assertEquals(65f, afterTreat.hunger, 0.001f)
        assertEquals(60f, afterTreat.happiness, 0.001f)
        assertEquals(49f, afterTreat.energy, 0.001f)

        val full = PetStats(hunger = 95f, happiness = 98f, energy = 10f, cleanliness = 80f)
        val clamped = FeedAction.apply(full, FoodType.KIBBLE)
        assertEquals(GameBalance.STAT_MAX, clamped.hunger, 0.001f)
        assertEquals(GameBalance.STAT_MAX, clamped.happiness, 0.001f)
        assertEquals(GameBalance.STAT_MIN, clamped.energy, 0.001f)
    }

    @Test
    fun petActionEnforcesFiveSecondCooldown() {
        val start = PetStats(happiness = 50f)

        val first = PetAction.apply(start, nowMillis = 10_000L, lastPetMillis = 0L)
        assertTrue(first.happinessRewarded)
        assertEquals(55f, first.stats.happiness, 0.001f)
        assertEquals(10_000L, first.lastPetMillis)

        val tooSoon = PetAction.apply(first.stats, nowMillis = 13_000L, lastPetMillis = first.lastPetMillis)
        assertFalse(tooSoon.happinessRewarded)
        assertEquals(55f, tooSoon.stats.happiness, 0.001f)

        val afterCooldown = PetAction.apply(tooSoon.stats, nowMillis = 15_000L, lastPetMillis = tooSoon.lastPetMillis)
        assertTrue(afterCooldown.happinessRewarded)
        assertEquals(60f, afterCooldown.stats.happiness, 0.001f)
    }

    @Test
    fun playBallUpdatesStatsAndClampsThrowInsideSafeRect() {
        val start = PetStats(hunger = 50f, happiness = 50f, energy = 50f, cleanliness = 50f)
        val played = PlayBallAction.apply(start)

        assertEquals(65f, played.happiness, 0.001f)
        assertEquals(42f, played.energy, 0.001f)
        assertEquals(47f, played.hunger, 0.001f)

        val bounds = SafeRect(left = 50f, top = 150f, right = 300f, bottom = 400f)
        val landing = PlayBallAction.computeBallLanding(
            startX = 200f,
            startY = 300f,
            velocityX = 2000f,
            velocityY = -2000f,
            bounds = bounds
        )
        assertTrue(bounds.contains(landing.x, landing.y))
        assertEquals(300f, landing.x, 0.001f)
        assertEquals(150f, landing.y, 0.001f)
    }

    @Test
    fun cleanActionRestoresCleanlinessUpToMax() {
        val dirty = PetStats(cleanliness = 30f)
        assertEquals(70f, CleanAction.apply(dirty).cleanliness, 0.001f)

        val mostlyClean = PetStats(cleanliness = 80f)
        assertEquals(100f, CleanAction.apply(mostlyClean).cleanliness, 0.001f)
    }

    @Test
    fun sleepActionTogglesSleepState() {
        assertTrue(SleepAction.toggle(false))
        assertFalse(SleepAction.toggle(true))
    }

    @Test
    fun eatingTargetWalksToFoodBeforeChewing() {
        val bounds = SafeRect(left = 50f, top = 150f, right = 300f, bottom = 400f)
        val behavior = PetBehavior(
            initialBounds = bounds,
            initialPosition = PetPosition(80f, 250f)
        )

        behavior.startEating(targetX = 220f, targetY = 250f)
        val initialEating = behavior.state as PetState.Eating
        assertFalse(initialEating.hasArrived)

        // Advance until arrival at food
        var arrived = false
        repeat(80) {
            val frame = behavior.update(0.05f, PetMood.NEUTRAL)
            val state = frame.state
            if (state is PetState.Eating && state.hasArrived) {
                arrived = true
                assertEquals(220f, frame.position.x, 2.5f)
            }
        }
        assertTrue("Pet should reach dropped food", arrived)
    }
}
