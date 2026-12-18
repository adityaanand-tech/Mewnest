package com.mewnest.pet.game

/**
 * Result of tapping or stroking the pet, enforcing the 5-second happiness cooldown.
 * Pure Kotlin (no Android imports).
 */
data class PetTapResult(
    val stats: PetStats,
    val happinessRewarded: Boolean,
    val lastPetMillis: Long
)

object PetAction {
    fun apply(
        stats: PetStats,
        nowMillis: Long,
        lastPetMillis: Long
    ): PetTapResult {
        val elapsed = nowMillis - lastPetMillis
        val canReward = lastPetMillis == 0L || elapsed >= GameBalance.PET_COOLDOWN_MILLIS || elapsed < 0L
        if (!canReward) {
            return PetTapResult(
                stats = stats,
                happinessRewarded = false,
                lastPetMillis = lastPetMillis
            )
        }
        val updatedStats = stats.copy(
            happiness = stats.happiness + GameBalance.PET_HAPPINESS_GAIN
        ).clamped()
        return PetTapResult(
            stats = updatedStats,
            happinessRewarded = true,
            lastPetMillis = nowMillis
        )
    }
}
