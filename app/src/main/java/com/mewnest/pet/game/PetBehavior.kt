package com.mewnest.pet.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Explicit behavior state machine and safe-rect roaming controller for the pet.
 * Pure Kotlin (no Android imports) for fast unit testing.
 */
class PetBehavior(
    initialBounds: SafeRect,
    initialPosition: PetPosition = initialBounds.center,
    private val idleAnimator: PetIdleAnimator = PetIdleAnimator(),
    private val randomUnit: () -> Float = { Random.nextFloat() }
) {
    private var safeRect: SafeRect = initialBounds
    private var position: PetPosition = initialBounds.clamp(initialPosition.x, initialPosition.y)
    private var facingLeft: Boolean = false
    private var walkCycleSeconds: Float = 0f
    private var walkBobOffsetY: Float = 0f
    private var isStepping: Boolean = false

    var state: PetState = PetState.Idle(remainingSeconds = nextIdlePauseSeconds())
        private set

    fun updateBounds(newBounds: SafeRect) {
        safeRect = newBounds
        position = newBounds.clamp(position.x, position.y)
        state = when (val current = state) {
            is PetState.Walking -> {
                val clamped = newBounds.clamp(current.targetX, current.targetY)
                PetState.Walking(clamped.x, clamped.y)
            }
            is PetState.Eating -> {
                if (current.targetX != null && current.targetY != null) {
                    val clamped = newBounds.clamp(current.targetX, current.targetY)
                    current.copy(targetX = clamped.x, targetY = clamped.y)
                } else {
                    current
                }
            }
            is PetState.Playing -> {
                val clamped = newBounds.clamp(current.targetX, current.targetY)
                current.copy(targetX = clamped.x, targetY = clamped.y)
            }
            else -> current
        }
    }

    fun startSleeping() {
        resetWalkCycle()
        state = PetState.Sleeping
    }

    fun wakeUp() {
        if (state is PetState.Sleeping) {
            state = PetState.Idle(remainingSeconds = nextIdlePauseSeconds())
        }
    }

    fun startEating(targetX: Float? = null, targetY: Float? = null) {
        resetWalkCycle()
        val clamped = if (targetX != null && targetY != null) {
            safeRect.clamp(targetX, targetY)
        } else {
            null
        }
        state = PetState.Eating(
            remainingSeconds = GameBalance.EATING_DURATION_SECONDS,
            targetX = clamped?.x,
            targetY = clamped?.y,
            hasArrived = clamped == null
        )
    }

    fun startBeingPetted() {
        resetWalkCycle()
        state = PetState.BeingPetted(remainingSeconds = GameBalance.PETTING_DURATION_SECONDS)
    }

    fun startBeingCleaned() {
        resetWalkCycle()
        state = PetState.BeingCleaned(remainingSeconds = GameBalance.CLEANING_DURATION_SECONDS)
    }

    fun startPlaying(targetX: Float, targetY: Float) {
        val clamped = safeRect.clamp(targetX, targetY)
        state = PetState.Playing(targetX = clamped.x, targetY = clamped.y)
    }

    fun setPosition(x: Float, y: Float) {
        position = safeRect.clamp(x, y)
    }

    fun update(deltaSeconds: Float, mood: PetMood): PetFrameState {
        val dt = deltaSeconds.coerceIn(0f, GameBalance.MAX_FRAME_DELTA_SECONDS)
        val visualMood = resolveVisualMood(mood)
        val idlePose = idleAnimator.update(dt, visualMood)

        state = advanceState(dt, mood)

        return PetFrameState(
            state = state,
            visualMood = visualMood,
            position = position,
            facingLeft = facingLeft,
            depthScale = safeRect.depthScale(position.y),
            walkBobOffsetY = walkBobOffsetY,
            isStepping = isStepping,
            idlePose = idlePose
        )
    }

    private fun advanceState(dt: Float, mood: PetMood): PetState = when (val current = state) {
        is PetState.Idle -> {
            resetWalkCycle()
            val remaining = current.remainingSeconds - dt
            if (remaining <= 0f) {
                val target = pickRandomTarget()
                PetState.Walking(targetX = target.x, targetY = target.y)
            } else {
                current.copy(remainingSeconds = remaining)
            }
        }

        is PetState.Walking -> {
            val arrived = stepToward(current.targetX, current.targetY, walkSpeedForMood(mood), dt, mood)
            if (arrived) {
                resetWalkCycle()
                PetState.Idle(remainingSeconds = nextIdlePauseSeconds())
            } else {
                current
            }
        }

        is PetState.Playing -> {
            if (current.remainingSeconds > 0f) {
                resetWalkCycle()
                val remaining = current.remainingSeconds - dt
                if (remaining <= 0f) {
                    PetState.Idle(remainingSeconds = nextIdlePauseSeconds())
                } else {
                    current.copy(remainingSeconds = remaining)
                }
            } else {
                val speed = walkSpeedForMood(PetMood.HAPPY) * 1.15f
                val arrived = stepToward(current.targetX, current.targetY, speed, dt, PetMood.HAPPY)
                if (!arrived) {
                    current
                } else if (!current.returning) {
                    val center = safeRect.center
                    current.copy(targetX = center.x, targetY = center.y, returning = true)
                } else {
                    resetWalkCycle()
                    current.copy(remainingSeconds = GameBalance.PLAYING_PAUSE_SECONDS)
                }
            }
        }

        is PetState.Eating -> {
            if (!current.hasArrived && current.targetX != null && current.targetY != null) {
                val arrived = stepToward(
                    current.targetX,
                    current.targetY,
                    walkSpeedForMood(PetMood.HAPPY),
                    dt,
                    PetMood.HAPPY
                )
                if (arrived) {
                    resetWalkCycle()
                    current.copy(hasArrived = true)
                } else {
                    current
                }
            } else {
                resetWalkCycle()
                val remaining = current.remainingSeconds - dt
                if (remaining <= 0f) PetState.Idle(nextIdlePauseSeconds())
                else current.copy(remainingSeconds = remaining)
            }
        }

        is PetState.BeingPetted -> {
            val remaining = current.remainingSeconds - dt
            if (remaining <= 0f) {
                resetWalkCycle()
                PetState.Idle(nextIdlePauseSeconds())
            } else {
                // Joyful purr bounce when touched
                walkCycleSeconds += dt
                isStepping = false
                walkBobOffsetY = -abs(sin(walkCycleSeconds * 10f)) * 5f
                current.copy(remainingSeconds = remaining)
            }
        }

        is PetState.BeingCleaned -> {
            val remaining = current.remainingSeconds - dt
            if (remaining <= 0f) {
                resetWalkCycle()
                PetState.Idle(nextIdlePauseSeconds())
            } else {
                // Quick happy shake-off near the end
                walkCycleSeconds += dt
                isStepping = false
                walkBobOffsetY = if (remaining < 0.6f) -abs(sin(walkCycleSeconds * 16f)) * 3f else 0f
                current.copy(remainingSeconds = remaining)
            }
        }

        PetState.Sleeping -> {
            resetWalkCycle()
            PetState.Sleeping
        }
    }

    private fun stepToward(
        targetX: Float,
        targetY: Float,
        speedDpPerSec: Float,
        dt: Float,
        mood: PetMood = PetMood.NEUTRAL
    ): Boolean {
        val clampedTarget = safeRect.clamp(targetX, targetY)
        val dx = clampedTarget.x - position.x
        val dy = clampedTarget.y - position.y
        val distance = hypot(dx, dy)

        if (abs(dx) > FACING_EPSILON) {
            facingLeft = dx < 0f
        }

        val maxStep = speedDpPerSec * dt
        if (distance <= GameBalance.ARRIVAL_THRESHOLD_DP || distance <= maxStep) {
            position = clampedTarget
            return true
        }

        val ratio = maxStep / distance
        position = safeRect.clamp(
            position.x + dx * ratio,
            position.y + dy * ratio
        )
        advanceWalkCycle(dt, mood)
        return false
    }

    private fun advanceWalkCycle(dt: Float, mood: PetMood) {
        walkCycleSeconds += dt
        val phase = walkCycleSeconds * GameBalance.WALK_STEP_FREQUENCY_HZ
        isStepping = (phase.toInt() % 2) == 1
        val bobAmp = if (mood == PetMood.HAPPY) {
            GameBalance.HAPPY_HOP_AMPLITUDE_DP
        } else {
            GameBalance.WALK_BOB_AMPLITUDE_DP
        }
        walkBobOffsetY = -abs(sin(phase * PI.toFloat())) * bobAmp
    }

    private fun resetWalkCycle() {
        walkCycleSeconds = 0f
        walkBobOffsetY = 0f
        isStepping = false
    }

    private fun pickRandomTarget(): PetPosition {
        val rx = randomUnit().coerceIn(0f, 1f)
        val ry = randomUnit().coerceIn(0f, 1f)
        return safeRect.clamp(
            x = safeRect.left + safeRect.width * rx,
            y = safeRect.top + safeRect.height * ry
        )
    }

    private fun nextIdlePauseSeconds(): Float {
        val fraction = randomUnit().coerceIn(0f, 1f)
        return GameBalance.IDLE_PAUSE_MIN_SECONDS +
            (GameBalance.IDLE_PAUSE_MAX_SECONDS - GameBalance.IDLE_PAUSE_MIN_SECONDS) * fraction
    }

    private fun resolveVisualMood(mood: PetMood): PetMood = when (val current = state) {
        PetState.Sleeping -> PetMood.SLEEPING
        is PetState.Eating -> if (current.hasArrived) PetMood.EATING else PetMood.HAPPY
        is PetState.BeingPetted, is PetState.Playing -> PetMood.HAPPY
        else -> mood
    }

    private fun walkSpeedForMood(mood: PetMood): Float = when (mood) {
        PetMood.HAPPY, PetMood.EATING -> GameBalance.WALK_SPEED_HAPPY
        PetMood.NEUTRAL -> GameBalance.WALK_SPEED_NEUTRAL
        PetMood.HUNGRY -> GameBalance.WALK_SPEED_HUNGRY
        PetMood.SLEEPY, PetMood.SLEEPING -> GameBalance.WALK_SPEED_SLEEPY
        PetMood.SAD -> GameBalance.WALK_SPEED_SAD
        PetMood.ANGRY -> GameBalance.WALK_SPEED_ANGRY
    }

    private companion object {
        const val FACING_EPSILON = 0.5f
    }
}
