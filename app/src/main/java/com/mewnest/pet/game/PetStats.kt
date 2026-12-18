package com.mewnest.pet.game

/**
 * Core pet vitals (0..100, floored at [GameBalance.STAT_MIN] = 10 in v1.0).
 * Pure Kotlin (no Android imports).
 */
data class PetStats(
    val hunger: Float = GameBalance.INITIAL_STAT_VALUE,
    val happiness: Float = GameBalance.INITIAL_STAT_VALUE,
    val energy: Float = GameBalance.INITIAL_STAT_VALUE,
    val cleanliness: Float = GameBalance.INITIAL_STAT_VALUE
) {
    fun clamped(): PetStats = PetStats(
        hunger = clampFinite(hunger),
        happiness = clampFinite(happiness),
        energy = clampFinite(energy),
        cleanliness = clampFinite(cleanliness)
    )

    private fun clampFinite(value: Float): Float {
        if (!value.isFinite()) return GameBalance.INITIAL_STAT_VALUE
        return value.coerceIn(GameBalance.STAT_MIN, GameBalance.STAT_MAX)
    }

    /**
     * Applies elapsed time decay (capped at 24 hours; negative elapsed time is ignored).
     */
    fun applyDecay(elapsedMillis: Long, isSleeping: Boolean): PetStats {
        if (elapsedMillis <= 0L) return this

        val cappedMillis = elapsedMillis.coerceAtMost(GameBalance.MAX_OFFLINE_DECAY_MILLIS)
        val hours = (cappedMillis / MILLIS_PER_HOUR).toFloat()

        val newHunger: Float
        val newHappiness: Float
        val newEnergy: Float
        val newCleanliness: Float

        if (isSleeping) {
            newHunger = hunger - GameBalance.HUNGER_DECAY_SLEEP_PER_HOUR * hours
            newHappiness = happiness - GameBalance.HAPPINESS_DECAY_SLEEP_PER_HOUR * hours
            newEnergy = energy + GameBalance.ENERGY_RECOVERY_SLEEP_PER_HOUR * hours
            newCleanliness = cleanliness - GameBalance.CLEANLINESS_DECAY_SLEEP_PER_HOUR * hours
        } else {
            newHunger = hunger - GameBalance.HUNGER_DECAY_AWAKE_PER_HOUR * hours
            newHappiness = happiness - GameBalance.HAPPINESS_DECAY_AWAKE_PER_HOUR * hours
            newEnergy = energy - GameBalance.ENERGY_DECAY_AWAKE_PER_HOUR * hours
            newCleanliness = cleanliness - GameBalance.CLEANLINESS_DECAY_AWAKE_PER_HOUR * hours
        }

        return PetStats(
            hunger = newHunger,
            happiness = newHappiness,
            energy = newEnergy,
            cleanliness = newCleanliness
        ).clamped()
    }

    /**
     * Computes mood from the lowest stat:
     * - Happiness under 15 -> Angry (needs play/attention)
     * - Any stat under 25 -> matching bad mood (Hungry, Sleepy, Sad)
     * - All above 70 -> Happy
     * - Otherwise -> Neutral
     */
    fun mood(isSleeping: Boolean = false): PetMood {
        if (isSleeping) return PetMood.SLEEPING

        if (happiness < GameBalance.ANGRY_HAPPINESS_THRESHOLD) {
            return PetMood.ANGRY
        }

        val lowestValue = minOf(hunger, happiness, energy, cleanliness)
        if (lowestValue < GameBalance.LOW_STAT_THRESHOLD) {
            return when (lowestValue) {
                hunger -> PetMood.HUNGRY
                energy -> PetMood.SLEEPY
                else -> PetMood.SAD
            }
        }

        val allHappy = hunger > GameBalance.HAPPY_STAT_THRESHOLD &&
            happiness > GameBalance.HAPPY_STAT_THRESHOLD &&
            energy > GameBalance.HAPPY_STAT_THRESHOLD &&
            cleanliness > GameBalance.HAPPY_STAT_THRESHOLD

        return if (allHappy) PetMood.HAPPY else PetMood.NEUTRAL
    }

    private companion object {
        const val MILLIS_PER_HOUR = 3_600_000.0
    }
}
