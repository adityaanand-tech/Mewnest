package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetIdleAnimatorTest {

    @Test
    fun breathingStaysWithinConfiguredScaleRange() {
        val animator = PetIdleAnimator { 0.5f }
        var minScale = Float.MAX_VALUE
        var maxScale = Float.MIN_VALUE

        repeat(200) {
            val pose = animator.update(0.025f, PetMood.NEUTRAL)
            assertTrue(
                "bodyScaleY ${pose.bodyScaleY} out of bounds",
                pose.bodyScaleY in GameBalance.BREATH_SCALE_MIN..GameBalance.BREATH_SCALE_MAX
            )
            minScale = minOf(minScale, pose.bodyScaleY)
            maxScale = maxOf(maxScale, pose.bodyScaleY)
        }

        assertTrue("Expected breathing to reach near min", minScale < 1.005f)
        assertTrue("Expected breathing to reach near max", maxScale > 1.035f)
    }

    @Test
    fun blinkTriggersAtIntervalAndLasts120Ms() {
        // randomUnit = 0f -> interval is BLINK_MIN_INTERVAL_SECONDS (3.0s)
        val animator = PetIdleAnimator { 0f }

        var blinked = false
        var blinkSteps = 0
        val stepSeconds = 0.02f
        repeat(170) { // 3.4 seconds
            val pose = animator.update(stepSeconds, PetMood.NEUTRAL)
            if (pose.isBlinking) {
                blinked = true
                blinkSteps++
            }
        }

        assertTrue("Expected a blink around 3.0s", blinked)
        val observedDuration = blinkSteps * stepSeconds
        assertTrue(
            "Expected ~0.12s blink duration, got $observedDuration",
            observedDuration in 0.08f..0.16f
        )
    }

    @Test
    fun sleepingStopsBlinkingAndTailWag() {
        val animator = PetIdleAnimator { 0f }

        repeat(400) {
            val pose = animator.update(0.03f, PetMood.SLEEPING)
            assertFalse(pose.isBlinking)
            assertEquals(0f, pose.tailAngleDegrees, 0.0001f)
            assertEquals(0f, pose.earAngleDegrees, 0.0001f)
        }
    }

    @Test
    fun earTwitchTriggersBetween8And12Seconds() {
        // randomUnit = 0.5f -> ear twitch interval = 10.0s
        val animator = PetIdleAnimator { 0.5f }
        var twitchedBefore9s = false
        var twitchedAround10s = false

        repeat(450) { // 9.0 seconds
            val pose = animator.update(0.02f, PetMood.NEUTRAL)
            if (pose.earAngleDegrees != 0f) twitchedBefore9s = true
        }
        repeat(100) { // 9.0s to 11.0s
            val pose = animator.update(0.02f, PetMood.NEUTRAL)
            if (pose.earAngleDegrees != 0f) twitchedAround10s = true
        }

        assertFalse("Ear should not twitch before 9s when interval is 10s", twitchedBefore9s)
        assertTrue("Ear should twitch around 10s", twitchedAround10s)
    }
}
