package com.mewnest.pet

import android.app.Application
import android.content.Context
import com.mewnest.pet.audio.SoundManager
import com.mewnest.pet.data.AppDatabase
import com.mewnest.pet.data.PetRepository
import com.mewnest.pet.work.Notifications
import com.mewnest.pet.work.ReminderScheduler
import kotlinx.coroutines.CompletableDeferred
import java.time.Clock

/**
 * Application entry point holding the manual dependency injection container.
 */
class PetApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(
            context = this,
            clock = Clock.systemDefaultZone()
        )
        Notifications.ensureChannel(this)
        ReminderScheduler.ensureScheduled(this)
    }
}

/**
 * Manual constructor-injection container and session handoff coordinator for Mewnest.
 */
class AppContainer(
    context: Context,
    val clock: Clock
) {
    private val appContext = context.applicationContext

    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    val petRepository: PetRepository by lazy {
        PetRepository(
            petDao = database.petDao(),
            clock = clock
        )
    }
    val soundManager: SoundManager by lazy { SoundManager(appContext) }

    @Volatile
    private var activeOverlayFlush: CompletableDeferred<Unit>? = null

    fun markOverlayRunning() {
        activeOverlayFlush = CompletableDeferred()
    }

    fun markOverlayStopped() {
        activeOverlayFlush?.complete(Unit)
        activeOverlayFlush = null
    }

    suspend fun awaitOverlayStoppedIfActive() {
        activeOverlayFlush?.await()
    }
}
