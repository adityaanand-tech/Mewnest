package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayFramePolicyTest {

    @Test
    fun adaptsFrameDelayToPetActivityAndPowerStates() {
        assertEquals(
            OverlayFramePolicy.ACTIVE_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Walking(targetX = 50f, targetY = 50f),
                isScreenOn = true,
                isPowerSaveMode = false,
                isDragging = false
            )
        )
        assertEquals(
            OverlayFramePolicy.IDLE_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Idle(remainingSeconds = 1f),
                isScreenOn = true,
                isPowerSaveMode = false,
                isDragging = false
            )
        )
        assertEquals(
            OverlayFramePolicy.SLEEP_OR_POWER_SAVE_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Sleeping,
                isScreenOn = true,
                isPowerSaveMode = false,
                isDragging = false
            )
        )
        assertEquals(
            OverlayFramePolicy.SLEEP_OR_POWER_SAVE_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Walking(targetX = 50f, targetY = 50f),
                isScreenOn = true,
                isPowerSaveMode = true,
                isDragging = false
            )
        )
        assertEquals(
            OverlayFramePolicy.SCREEN_OFF_POLL_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Walking(targetX = 50f, targetY = 50f),
                isScreenOn = false,
                isPowerSaveMode = false,
                isDragging = false
            )
        )
        assertEquals(
            OverlayFramePolicy.ACTIVE_DELAY_MS,
            OverlayFramePolicy.frameDelayMillis(
                state = PetState.Idle(remainingSeconds = 1f),
                isScreenOn = true,
                isPowerSaveMode = true,
                isDragging = true
            )
        )
    }

    @Test
    fun suppressesWindowLayoutUpdatesInsideOnePixelDeadband() {
        assertFalse(OverlayFramePolicy.shouldUpdateWindowLayout(100, 200, 101, 200))
        assertFalse(OverlayFramePolicy.shouldUpdateWindowLayout(100, 200, 100, 201))
        assertTrue(OverlayFramePolicy.shouldUpdateWindowLayout(100, 200, 102, 200))
        assertTrue(OverlayFramePolicy.shouldUpdateWindowLayout(100, 200, 100, 198))
    }
}
