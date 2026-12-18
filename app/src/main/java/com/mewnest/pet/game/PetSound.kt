package com.mewnest.pet.game

/**
 * Sound effect identifiers and pure-Kotlin player interface.
 */
enum class PetSound {
    CHEW,
    PURR,
    BALL,
    SPLASH,
    YAWN
}

fun interface PetSoundPlayer {
    fun play(sound: PetSound)
}
