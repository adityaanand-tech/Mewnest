package com.mewnest.pet.game

/**
 * 2D position in device-independent pixels (dp) inside the playfield.
 * Pure Kotlin (no Android imports).
 */
data class PetPosition(
    val x: Float,
    val y: Float
)

/**
 * Axis-aligned safe roaming rectangle in dp so the pet stays clear of screen edges and UI bars.
 * Pure Kotlin (no Android imports).
 */
data class SafeRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    init {
        require(right >= left) { "SafeRect right ($right) must be >= left ($left)" }
        require(bottom >= top) { "SafeRect bottom ($bottom) must be >= top ($top)" }
    }

    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val center: PetPosition get() = PetPosition((left + right) * 0.5f, (top + bottom) * 0.5f)

    fun contains(x: Float, y: Float): Boolean =
        x in left..right && y in top..bottom

    fun clamp(x: Float, y: Float): PetPosition = PetPosition(
        x = x.coerceIn(left, right),
        y = y.coerceIn(top, bottom)
    )

    fun depthScale(y: Float): Float {
        if (height <= 0f) return 1f
        val fraction = ((y - top) / height).coerceIn(0f, 1f)
        return GameBalance.DEPTH_SCALE_MIN +
            (GameBalance.DEPTH_SCALE_MAX - GameBalance.DEPTH_SCALE_MIN) * fraction
    }
}

/**
 * Exclusive behavior state of the pet. Mood modifies speed and animation inside a state,
 * never the state type itself.
 */
sealed interface PetState {
    data class Idle(val remainingSeconds: Float) : PetState
    data class Walking(val targetX: Float, val targetY: Float) : PetState
    data class Eating(
        val remainingSeconds: Float,
        val targetX: Float? = null,
        val targetY: Float? = null,
        val hasArrived: Boolean = targetX == null || targetY == null
    ) : PetState
    data class Playing(
        val targetX: Float,
        val targetY: Float,
        val returning: Boolean = false,
        val remainingSeconds: Float = 0f
    ) : PetState
    data object Sleeping : PetState
    data class BeingPetted(val remainingSeconds: Float) : PetState
    data class BeingCleaned(val remainingSeconds: Float) : PetState
}

/**
 * Per-frame render output emitted by [PetBehavior].
 */
data class PetFrameState(
    val state: PetState,
    val visualMood: PetMood,
    val position: PetPosition,
    val facingLeft: Boolean,
    val depthScale: Float,
    val walkBobOffsetY: Float,
    val isStepping: Boolean,
    val idlePose: PetIdlePose
)
