package com.mewnest.pet.game

/**
 * Sleep toggle state helper.
 * Pure Kotlin (no Android imports).
 */
object SleepAction {
    fun toggle(isSleeping: Boolean): Boolean = !isSleeping
}
