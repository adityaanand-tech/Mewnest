package com.mewnest.pet.game

/**
 * Computes adaptive overlay frame intervals and pixel deadbands to minimize background battery usage.
 * Pure Kotlin (no Android imports).
 */
object OverlayFramePolicy {
    const val ACTIVE_DELAY_MS = 33L
    const val IDLE_DELAY_MS = 200L
    const val SLEEP_OR_POWER_SAVE_DELAY_MS = 800L
    const val SCREEN_OFF_POLL_DELAY_MS = 1000L
    const val LAYOUT_UPDATE_THRESHOLD_PX = 2

    fun frameDelayMillis(
        state: PetState,
        isScreenOn: Boolean,
        isPowerSaveMode: Boolean,
        isDragging: Boolean
    ): Long {
        if (!isScreenOn) return SCREEN_OFF_POLL_DELAY_MS
        if (isDragging) return ACTIVE_DELAY_MS
        if (state is PetState.Sleeping || isPowerSaveMode) return SLEEP_OR_POWER_SAVE_DELAY_MS
        return when (state) {
            is PetState.Walking,
            is PetState.Eating,
            is PetState.Playing,
            is PetState.BeingPetted,
            is PetState.BeingCleaned -> ACTIVE_DELAY_MS
            is PetState.Idle -> IDLE_DELAY_MS
        }
    }

    fun shouldUpdateWindowLayout(
        currentX: Int,
        currentY: Int,
        targetX: Int,
        targetY: Int
    ): Boolean {
        return kotlin.math.abs(targetX - currentX) >= LAYOUT_UPDATE_THRESHOLD_PX ||
            kotlin.math.abs(targetY - currentY) >= LAYOUT_UPDATE_THRESHOLD_PX
    }
}
