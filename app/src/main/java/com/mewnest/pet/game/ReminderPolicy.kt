package com.mewnest.pet.game

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

sealed interface ReminderDecision {
    data object Skip : ReminderDecision
    data class Post(val title: String, val body: String) : ReminderDecision
}

/**
 * Pure Kotlin policy deciding whether a background care reminder notification should be posted.
 */
object ReminderPolicy {

    fun isInQuietHours(hour: Int, startHour: Int, endHour: Int): Boolean {
        val h = ((hour % 24) + 24) % 24
        val start = ((startHour % 24) + 24) % 24
        val end = ((endHour % 24) + 24) % 24
        if (start == end) return false
        return if (start < end) {
            h in start until end
        } else {
            h >= start || h < end
        }
    }

    fun evaluate(
        petName: String,
        stats: PetStats,
        isSleeping: Boolean,
        notificationsEnabled: Boolean,
        quietHoursStart: Int,
        quietHoursEnd: Int,
        lastReminderSentAt: Long,
        clock: Clock
    ): ReminderDecision {
        if (!notificationsEnabled || isSleeping) {
            return ReminderDecision.Skip
        }

        val nowMillis = clock.millis()
        val currentHour = Instant.ofEpochMilli(nowMillis)
            .atZone(clock.zone ?: ZoneId.systemDefault())
            .hour

        if (isInQuietHours(currentHour, quietHoursStart, quietHoursEnd)) {
            return ReminderDecision.Skip
        }

        if (lastReminderSentAt > 0L) {
            val elapsed = nowMillis - lastReminderSentAt
            if (elapsed in 0L until GameBalance.REMINDER_COOLDOWN_MILLIS) {
                return ReminderDecision.Skip
            }
        }

        val hungry = stats.hunger < GameBalance.LOW_STAT_THRESHOLD
        val lonely = stats.happiness < GameBalance.LOW_STAT_THRESHOLD
        if (!hungry && !lonely) {
            return ReminderDecision.Skip
        }

        val safeName = petName.trim().ifEmpty { "Mew" }
        return if (hungry && (!lonely || stats.hunger <= stats.happiness)) {
            ReminderDecision.Post(
                title = "$safeName is getting hungry!",
                body = "Come give $safeName a tasty snack."
            )
        } else {
            ReminderDecision.Post(
                title = "$safeName misses you!",
                body = "Give $safeName a pat or toss the ball."
            )
        }
    }
}
