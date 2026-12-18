package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class PetBehaviorTest {

    private val defaultBounds = SafeRect(left = 72f, top = 220f, right = 340f, bottom = 520f)

    @Test
    fun roamingNeverLeavesSafeRectOver10000Steps() {
        val rng = Random(42)
        val behavior = PetBehavior(
            initialBounds = defaultBounds,
            idleAnimator = PetIdleAnimator { rng.nextFloat() },
            randomUnit = { rng.nextFloat() }
        )

        var sawIdle = false
        var sawWalking = false
        var sawFacingLeft = false
        var sawFacingRight = false
        val moods = listOf(
            PetMood.HAPPY,
            PetMood.NEUTRAL,
            PetMood.HUNGRY,
            PetMood.SLEEPY,
            PetMood.SAD
        )

        repeat(10_000) { step ->
            val mood = moods[(step / 500) % moods.size]
            val frame = behavior.update(deltaSeconds = 0.03f, mood = mood)

            assertTrue(
                "Step $step position ${frame.position} escaped $defaultBounds",
                defaultBounds.contains(frame.position.x, frame.position.y)
            )
            assertTrue(
                "Step $step depthScale ${frame.depthScale} out of range",
                frame.depthScale in GameBalance.DEPTH_SCALE_MIN..GameBalance.DEPTH_SCALE_MAX
            )

            when (frame.state) {
                is PetState.Idle -> sawIdle = true
                is PetState.Walking -> {
                    sawWalking = true
                    assertTrue(
                        "Walking target escaped bounds: ${frame.state}",
                        defaultBounds.contains(frame.state.targetX, frame.state.targetY)
                    )
                }
                else -> Unit
            }

            if (frame.facingLeft) sawFacingLeft = true else sawFacingRight = true
        }

        assertTrue("Expected Idle state during simulation", sawIdle)
        assertTrue("Expected Walking state during simulation", sawWalking)
        assertTrue("Expected pet to face left at least once", sawFacingLeft)
        assertTrue("Expected pet to face right at least once", sawFacingRight)
    }

    @Test
    fun happyWalksFasterThanSleepy() {
        val happyDistance = measureWalkDistanceOverOneSecond(PetMood.HAPPY)
        val sleepyDistance = measureWalkDistanceOverOneSecond(PetMood.SLEEPY)

        assertTrue(
            "Expected HAPPY ($happyDistance) to walk faster than SLEEPY ($sleepyDistance)",
            happyDistance > sleepyDistance * 1.5f
        )
        assertEquals(GameBalance.WALK_SPEED_HAPPY, happyDistance, 2f)
        assertEquals(GameBalance.WALK_SPEED_SLEEPY, sleepyDistance, 2f)
    }

    @Test
    fun depthScaleIncreasesWithY() {
        val topScale = defaultBounds.depthScale(defaultBounds.top)
        val midScale = defaultBounds.depthScale(defaultBounds.center.y)
        val bottomScale = defaultBounds.depthScale(defaultBounds.bottom)

        assertEquals(GameBalance.DEPTH_SCALE_MIN, topScale, 0.0001f)
        assertEquals(GameBalance.DEPTH_SCALE_MAX, bottomScale, 0.0001f)
        assertTrue(midScale > topScale && midScale < bottomScale)
    }

    @Test
    fun walkCycleAlternatesPawsAndResetsWhenIdle() {
        // randomUnit = 0f -> pause 1.0s, target = (left, top)
        val seq = ArrayDeque(listOf(0f, 0f, 0f, 1f, 1f))
        val behavior = PetBehavior(
            initialBounds = defaultBounds,
            initialPosition = defaultBounds.center,
            randomUnit = { if (seq.isNotEmpty()) seq.removeFirst() else 1f }
        )

        // Exhaust initial idle pause (1.0s)
        repeat(25) { behavior.update(0.05f, PetMood.NEUTRAL) }
        assertTrue(behavior.state is PetState.Walking)

        var sawStepTrue = false
        var sawStepFalse = false
        var sawBob = false

        repeat(15) {
            val frame = behavior.update(0.04f, PetMood.NEUTRAL)
            if (frame.state is PetState.Walking) {
                if (frame.isStepping) sawStepTrue = true else sawStepFalse = true
                if (frame.walkBobOffsetY < 0f) sawBob = true
            }
        }

        assertTrue("Expected stepping true while walking", sawStepTrue)
        assertTrue("Expected stepping false while walking", sawStepFalse)
        assertTrue("Expected negative walk bob offset while walking", sawBob)

        // Advance until arrival back to Idle
        repeat(200) {
            val frame = behavior.update(0.05f, PetMood.HAPPY)
            if (frame.state is PetState.Idle) {
                assertFalse(frame.isStepping)
                assertEquals(0f, frame.walkBobOffsetY, 0.0001f)
                return
            }
        }
        throw AssertionError("Pet did not return to Idle after arriving at target")
    }

    @Test
    fun updateBoundsClampsPositionAndWalkingTarget() {
        val values = ArrayDeque(listOf(0f, 1f, 1f)) // min idle, target at (right, bottom)
        val behavior = PetBehavior(
            initialBounds = defaultBounds,
            initialPosition = PetPosition(defaultBounds.right, defaultBounds.bottom),
            randomUnit = { if (values.isNotEmpty()) values.removeFirst() else 1f }
        )
        repeat(25) { behavior.update(0.05f, PetMood.NEUTRAL) }

        val smallerBounds = SafeRect(left = 80f, top = 240f, right = 180f, bottom = 340f)
        behavior.updateBounds(smallerBounds)
        val frame = behavior.update(0.01f, PetMood.NEUTRAL)

        assertTrue(smallerBounds.contains(frame.position.x, frame.position.y))
        val state = frame.state
        if (state is PetState.Walking) {
            assertTrue(smallerBounds.contains(state.targetX, state.targetY))
        }
    }

    @Test
    fun actionStatesTransitionBackToIdle() {
        val behavior = PetBehavior(initialBounds = defaultBounds)

        behavior.startEating()
        assertTrue(behavior.state is PetState.Eating)
        repeat(60) { behavior.update(0.05f, PetMood.NEUTRAL) }
        assertTrue(behavior.state is PetState.Idle)

        behavior.startSleeping()
        assertEquals(PetState.Sleeping, behavior.state)
        val sleepingFrame = behavior.update(0.05f, PetMood.HAPPY)
        assertEquals(PetMood.SLEEPING, sleepingFrame.visualMood)

        behavior.wakeUp()
        assertTrue(behavior.state is PetState.Idle)
    }

    private fun measureWalkDistanceOverOneSecond(mood: PetMood): Float {
        // Initial idle = 1.0s (randomUnit=0f), then target at (right, center.y)
        val targets = ArrayDeque(listOf(0f, 1f, 0.5f))
        val behavior = PetBehavior(
            initialBounds = SafeRect(left = 0f, top = 0f, right = 1000f, bottom = 200f),
            initialPosition = PetPosition(0f, 100f),
            randomUnit = { if (targets.isNotEmpty()) targets.removeFirst() else 0.5f }
        )
        repeat(20) { behavior.update(0.05f, mood) } // 1.0s -> enters Walking
        val start = behavior.update(0.0f, mood).position
        repeat(20) { behavior.update(0.05f, mood) } // 1.0s of walking
        val end = behavior.update(0.0f, mood).position
        return hypot(end.x - start.x, end.y - start.y)
    }
}
