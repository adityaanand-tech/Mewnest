package com.mewnest.pet.game

/**
 * Ball throw physics target and stat effects for Play Ball.
 * Pure Kotlin (no Android imports).
 */
object PlayBallAction {
    fun apply(stats: PetStats): PetStats = stats.copy(
        happiness = stats.happiness + GameBalance.BALL_HAPPINESS_GAIN,
        energy = stats.energy - GameBalance.BALL_ENERGY_COST,
        hunger = stats.hunger - GameBalance.BALL_HUNGER_COST
    ).clamped()

    fun computeBallLanding(
        startX: Float,
        startY: Float,
        velocityX: Float,
        velocityY: Float,
        bounds: SafeRect
    ): PetPosition {
        val targetX = startX + velocityX * GameBalance.BALL_THROW_TIME_SCALE
        val targetY = startY + velocityY * GameBalance.BALL_THROW_TIME_SCALE
        return bounds.clamp(targetX, targetY)
    }
}
