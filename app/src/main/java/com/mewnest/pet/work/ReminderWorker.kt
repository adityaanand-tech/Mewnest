package com.mewnest.pet.work

import android.content.Context
import androidx.annotation.Keep
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mewnest.pet.AppContainer
import com.mewnest.pet.PetApp
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.ReminderDecision
import com.mewnest.pet.game.ReminderPolicy
import java.time.Clock
import java.util.concurrent.TimeUnit

/**
 * Periodic background check (every 60 minutes) that loads the pet, applies offline decay,
 * and posts at most one care reminder every 4 hours outside quiet hours and sleep.
 */
@Keep
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as? PetApp)?.container
            ?: AppContainer(applicationContext, Clock.systemDefaultZone())

        val pet = container.petRepository.loadOrCreatePet()
        val settings = container.petRepository.getOrCreateSettings()

        val decision = ReminderPolicy.evaluate(
            petName = pet.name,
            stats = pet.toStats(),
            isSleeping = pet.isSleeping,
            notificationsEnabled = settings.notificationsOn,
            quietHoursStart = settings.quietHoursStart,
            quietHoursEnd = settings.quietHoursEnd,
            lastReminderSentAt = settings.lastReminderSentAt,
            clock = container.clock
        )

        if (decision is ReminderDecision.Post) {
            val posted = Notifications.showCareReminder(
                context = applicationContext,
                title = decision.title,
                body = decision.body
            )
            if (posted) {
                container.petRepository.saveSettings(
                    settings.copy(lastReminderSentAt = container.clock.millis())
                )
            }
        }

        return Result.success()
    }
}

object ReminderScheduler {
    private const val WORK_NAME = "mewnest_care_reminder"

    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(
            GameBalance.REMINDER_CHECK_INTERVAL_MINUTES,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
