package com.mewnest.pet.game

/**
 * Gentle, zero-punishment friendship progression earned from daily care actions.
 * Pure Kotlin (no Android imports).
 */
object PetBond {
    const val POINTS_PER_LEVEL = 25
    const val FEED_POINTS = 4
    const val PET_POINTS = 2
    const val BALL_POINTS = 5
    const val CLEAN_POINTS = 4

    fun levelForPoints(bondPoints: Int): Int =
        1 + (bondPoints.coerceAtLeast(0) / POINTS_PER_LEVEL)

    fun progressInLevel(bondPoints: Int): Float =
        ((bondPoints.coerceAtLeast(0) % POINTS_PER_LEVEL).toFloat() / POINTS_PER_LEVEL.toFloat())
            .coerceIn(0f, 1f)

    fun awardPoints(currentPoints: Int, delta: Int): Int =
        (currentPoints.coerceAtLeast(0) + delta.coerceAtLeast(0))
}
