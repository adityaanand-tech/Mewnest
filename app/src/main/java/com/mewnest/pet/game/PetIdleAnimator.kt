package com.mewnest.pet.game

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Immutable snapshot of the pet's per-frame procedural idle pose.
 * Pure Kotlin (no Android imports).
 */
data class PetIdlePose(
    val bodyScaleY: Float = GameBalance.BREATH_SCALE_MIN,
    val headOffsetY: Float = 0f,
    val shadowScale: Float = 1f,
    val tailAngleDegrees: Float = 0f,
    val earAngleDegrees: Float = 0f,
    val isBlinking: Boolean = false,
    val effectProgress: Float = 0f
)

/**
 * Drives idle breathing, blinking, tail wagging, ear twitching, and floating effect phase.
 * Pure Kotlin (no Android imports) for fast deterministic unit testing.
 */
class PetIdleAnimator(
    private val randomUnit: () -> Float = { Random.nextFloat() }
) {
    private var totalSeconds = 0f
    private var tailPhaseSeconds = 0f
    private var effectSeconds = 0f

    private var blinkTimer = nextBlinkInterval()
    private var blinkRemaining = 0f

    private var earTimer = nextEarTwitchInterval()
    private var earRemaining = 0f

    var currentPose: PetIdlePose = PetIdlePose()
        private set

    fun update(deltaSeconds: Float, mood: PetMood): PetIdlePose {
        val dt = deltaSeconds.coerceIn(0f, GameBalance.MAX_FRAME_DELTA_SECONDS)
        totalSeconds += dt

        val breathWave = (sin((totalSeconds / GameBalance.BREATH_PERIOD_SECONDS) * TWO_PI) + 1f) * 0.5f
        val bodyScaleY = lerp(
            GameBalance.BREATH_SCALE_MIN,
            GameBalance.BREATH_SCALE_MAX,
            breathWave
        )
        val headOffsetY = -breathWave * GameBalance.HEAD_BREATH_BOB_UNITS
        val shadowScale = 1f - breathWave * 0.03f

        val (tailPeriod, tailAmp) = tailParamsForMood(mood)
        if (tailAmp > 0f) {
            tailPhaseSeconds = (tailPhaseSeconds + dt) % tailPeriod
        }
        val tailAngle = if (tailAmp > 0f) {
            sin((tailPhaseSeconds / tailPeriod) * TWO_PI) * tailAmp
        } else {
            0f
        }

        val isBlinking = updateBlink(dt, mood)
        val earAngle = updateEarTwitch(dt, mood)

        effectSeconds = (effectSeconds + dt) % GameBalance.EFFECT_FLOAT_PERIOD_SECONDS
        val effectProgress = effectSeconds / GameBalance.EFFECT_FLOAT_PERIOD_SECONDS

        currentPose = PetIdlePose(
            bodyScaleY = bodyScaleY,
            headOffsetY = headOffsetY,
            shadowScale = shadowScale,
            tailAngleDegrees = tailAngle,
            earAngleDegrees = earAngle,
            isBlinking = isBlinking,
            effectProgress = effectProgress
        )
        return currentPose
    }

    private fun updateBlink(dt: Float, mood: PetMood): Boolean {
        if (mood == PetMood.SLEEPING || mood == PetMood.EATING || mood == PetMood.HAPPY) {
            blinkRemaining = 0f
            return false
        }
        if (blinkRemaining > 0f) {
            blinkRemaining = (blinkRemaining - dt).coerceAtLeast(0f)
            return blinkRemaining > 0f
        }
        blinkTimer -= dt
        if (blinkTimer <= 0f) {
            blinkRemaining = GameBalance.BLINK_DURATION_SECONDS
            blinkTimer = nextBlinkInterval()
            return true
        }
        return false
    }

    private fun updateEarTwitch(dt: Float, mood: PetMood): Float {
        if (mood == PetMood.SLEEPING) {
            earRemaining = 0f
            return 0f
        }
        if (earRemaining > 0f) {
            earRemaining = (earRemaining - dt).coerceAtLeast(0f)
            val progress = 1f - (earRemaining / GameBalance.EAR_TWITCH_DURATION_SECONDS)
            // Double quick flick: sin(2*PI*progress) * envelope
            return sin(progress * TWO_PI) * GameBalance.EAR_TWITCH_AMPLITUDE_DEGREES
        }
        earTimer -= dt
        if (earTimer <= 0f) {
            earRemaining = GameBalance.EAR_TWITCH_DURATION_SECONDS
            earTimer = nextEarTwitchInterval()
        }
        return 0f
    }

    private fun tailParamsForMood(mood: PetMood): Pair<Float, Float> = when (mood) {
        PetMood.HAPPY -> GameBalance.TAIL_WAG_HAPPY_PERIOD_SECONDS to GameBalance.TAIL_WAG_HAPPY_AMPLITUDE_DEGREES
        PetMood.ANGRY -> GameBalance.TAIL_WAG_HAPPY_PERIOD_SECONDS * 0.85f to GameBalance.TAIL_WAG_AMPLITUDE_DEGREES * 1.2f
        PetMood.NEUTRAL, PetMood.EATING -> GameBalance.TAIL_WAG_PERIOD_SECONDS to GameBalance.TAIL_WAG_AMPLITUDE_DEGREES
        PetMood.HUNGRY, PetMood.SLEEPY, PetMood.SAD ->
            GameBalance.TAIL_WAG_PERIOD_SECONDS * 1.4f to GameBalance.TAIL_WAG_SLOW_AMPLITUDE_DEGREES
        PetMood.SLEEPING -> GameBalance.TAIL_WAG_PERIOD_SECONDS to 0f
    }

    private fun nextBlinkInterval(): Float = lerp(
        GameBalance.BLINK_MIN_INTERVAL_SECONDS,
        GameBalance.BLINK_MAX_INTERVAL_SECONDS,
        randomUnit().coerceIn(0f, 1f)
    )

    private fun nextEarTwitchInterval(): Float = lerp(
        GameBalance.EAR_TWITCH_MIN_INTERVAL_SECONDS,
        GameBalance.EAR_TWITCH_MAX_INTERVAL_SECONDS,
        randomUnit().coerceIn(0f, 1f)
    )

    private fun lerp(start: Float, end: Float, fraction: Float): Float =
        start + (end - start) * fraction

    private companion object {
        const val TWO_PI = (2.0 * PI).toFloat()
    }
}
