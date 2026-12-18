package com.mewnest.pet.game

/**
 * Stat effects for scrubbing/cleaning the pet with a sponge.
 * Pure Kotlin (no Android imports).
 */
object CleanAction {
    fun apply(stats: PetStats): PetStats = stats.copy(
        cleanliness = stats.cleanliness + GameBalance.CLEAN_CLEANLINESS_GAIN
    ).clamped()
}
