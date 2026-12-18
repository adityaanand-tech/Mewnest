package com.mewnest.pet.game

/**
 * Mood and visual expression recipes for the pet.
 * Pure Kotlin (no Android imports).
 */
enum class PetMood(val label: String) {
    HAPPY("Happy"),
    NEUTRAL("Neutral"),
    HUNGRY("Hungry"),
    SLEEPY("Sleepy"),
    SAD("Sad"),
    ANGRY("Angry"),
    SLEEPING("Sleeping"),
    EATING("Eating")
}
