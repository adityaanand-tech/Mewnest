package com.mewnest.pet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mewnest.pet.AppContainer
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.data.PetEntity
import com.mewnest.pet.data.PetRepository
import com.mewnest.pet.data.SettingsEntity
import com.mewnest.pet.game.CleanAction
import com.mewnest.pet.game.DayNightCycle
import com.mewnest.pet.game.FeedAction
import com.mewnest.pet.game.FoodType
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetAction
import com.mewnest.pet.game.PetBehavior
import com.mewnest.pet.game.PetFrameState
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetPosition
import com.mewnest.pet.game.PetSound
import com.mewnest.pet.game.PetSoundPlayer
import com.mewnest.pet.game.PetState
import com.mewnest.pet.game.PetStats
import com.mewnest.pet.game.PlayBallAction
import com.mewnest.pet.game.SafeRect
import com.mewnest.pet.game.SleepAction
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock

data class DroppedFood(
    val food: FoodType,
    val position: PetPosition
)

sealed interface PetEvent {
    data class Feed(
        val food: FoodType,
        val targetX: Float? = null,
        val targetY: Float? = null
    ) : PetEvent

    data object PetTapped : PetEvent

    data class FlickBall(
        val startX: Float,
        val startY: Float,
        val velocityX: Float,
        val velocityY: Float
    ) : PetEvent

    data object CleanPet : PetEvent
    data object ToggleSleep : PetEvent

    data class CompleteOnboarding(val petName: String, val preset: PetPreset) : PetEvent
    data class SelectPreset(val preset: PetPreset) : PetEvent
    data class SetSoundEnabled(val enabled: Boolean) : PetEvent
    data class SetNotificationsEnabled(val enabled: Boolean) : PetEvent
    data class SetQuietHours(val startHour: Int, val endHour: Int) : PetEvent
    data class SetOverlayEnabled(val enabled: Boolean) : PetEvent
    data object NotificationPermissionHandled : PetEvent
    data object ResetPet : PetEvent
}

data class PetUiState(
    val isLoading: Boolean = true,
    val petName: String = PetEntity.DEFAULT_PET_NAME,
    val preset: PetPreset = PetCatalog.byId(PetEntity.DEFAULT_SKIN_ID),
    val stats: PetStats = PetStats(),
    val mood: PetMood = PetMood.HAPPY,
    val isSleeping: Boolean = false,
    val isNight: Boolean = false,
    val settings: SettingsEntity = SettingsEntity(),
    val showOnboarding: Boolean = false,
    val pendingNotificationPrompt: Boolean = false,
    val frameState: PetFrameState? = null,
    val droppedFood: DroppedFood? = null,
    val activeBallPosition: PetPosition? = null
)

/**
 * Coordinates [PetRepository] persistence, offline/real-time decay, sound playback,
 * settings, onboarding, and [PetBehavior] frame ticks.
 */
class PetViewModel(
    private val repository: PetRepository,
    private val clock: Clock,
    private val soundPlayer: PetSoundPlayer = PetSoundPlayer {},
    private val onMuteChanged: (Boolean) -> Unit = {}
) : ViewModel() {

    private var currentBounds = SafeRect(
        left = GameBalance.ROAM_MARGIN_HORIZONTAL_DP,
        top = 200f,
        right = 320f,
        bottom = 420f
    )
    private val behavior = PetBehavior(initialBounds = currentBounds)

    private var currentEntity: PetEntity? = null
    private var currentStats: PetStats = PetStats()
    private var currentSettings: SettingsEntity = SettingsEntity()
    private var isSleeping: Boolean = false
    private var lastSimClockMillis: Long = clock.millis()
    private var lastPetTapMillis: Long = 0L
    private var hasBeenBackgrounded: Boolean = false
    private var pendingNotificationPrompt: Boolean = false
    private var activeDroppedFood: DroppedFood? = null

    private val _uiState = MutableStateFlow(
        PetUiState(
            isNight = DayNightCycle.isNight(clock),
            frameState = behavior.update(0f, PetMood.HAPPY)
        )
    )
    val uiState: StateFlow<PetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadFromRepository()
        }
        viewModelScope.launch {
            while (isActive) {
                delay(GameBalance.AUTO_SAVE_INTERVAL_MILLIS)
                saveCurrentState()
            }
        }
    }

    fun onUpdateBounds(bounds: SafeRect) {
        currentBounds = bounds
        behavior.updateBounds(bounds)
    }

    fun onEvent(event: PetEvent) {
        when (event) {
            is PetEvent.Feed -> {
                isSleeping = false
                currentStats = FeedAction.apply(currentStats, event.food)
                val target = if (event.targetX != null && event.targetY != null) {
                    currentBounds.clamp(event.targetX, event.targetY)
                } else {
                    null
                }
                activeDroppedFood = target?.let { DroppedFood(event.food, it) }
                behavior.startEating(target?.x, target?.y)
                soundPlayer.play(PetSound.CHEW)
                if (!currentSettings.hasPromptedNotificationPermission && currentSettings.notificationsOn) {
                    pendingNotificationPrompt = true
                }
            }

            PetEvent.PetTapped -> {
                isSleeping = false
                val result = PetAction.apply(
                    stats = currentStats,
                    nowMillis = clock.millis(),
                    lastPetMillis = lastPetTapMillis
                )
                currentStats = result.stats
                lastPetTapMillis = result.lastPetMillis
                activeDroppedFood = null
                behavior.startBeingPetted()
                soundPlayer.play(PetSound.PURR)
            }

            is PetEvent.FlickBall -> {
                isSleeping = false
                currentStats = PlayBallAction.apply(currentStats)
                activeDroppedFood = null
                val landing = PlayBallAction.computeBallLanding(
                    startX = event.startX,
                    startY = event.startY,
                    velocityX = event.velocityX,
                    velocityY = event.velocityY,
                    bounds = currentBounds
                )
                behavior.startPlaying(landing.x, landing.y)
                soundPlayer.play(PetSound.BALL)
            }

            PetEvent.CleanPet -> {
                isSleeping = false
                currentStats = CleanAction.apply(currentStats)
                activeDroppedFood = null
                behavior.startBeingCleaned()
                soundPlayer.play(PetSound.SPLASH)
            }

            PetEvent.ToggleSleep -> {
                isSleeping = SleepAction.toggle(isSleeping)
                activeDroppedFood = null
                if (isSleeping) {
                    behavior.startSleeping()
                    soundPlayer.play(PetSound.YAWN)
                } else {
                    behavior.wakeUp()
                }
            }

            is PetEvent.CompleteOnboarding -> {
                viewModelScope.launch {
                    val (pet, settings) = repository.completeOnboarding(
                        petName = event.petName,
                        skinId = event.preset.id,
                        species = event.preset.species.name.lowercase()
                    )
                    currentEntity = pet
                    currentSettings = settings
                    publishState(deltaSeconds = 0f)
                }
                return
            }

            is PetEvent.SelectPreset -> {
                viewModelScope.launch {
                    currentEntity = repository.selectPetPreset(
                        skinId = event.preset.id,
                        species = event.preset.species.name.lowercase()
                    )
                    publishState(deltaSeconds = 0f)
                }
                return
            }

            is PetEvent.SetSoundEnabled -> {
                updateSettings(currentSettings.copy(soundOn = event.enabled))
                onMuteChanged(!event.enabled)
                return
            }

            is PetEvent.SetNotificationsEnabled -> {
                updateSettings(currentSettings.copy(notificationsOn = event.enabled))
                return
            }

            is PetEvent.SetQuietHours -> {
                updateSettings(
                    currentSettings.copy(
                        quietHoursStart = event.startHour.coerceIn(0, 23),
                        quietHoursEnd = event.endHour.coerceIn(0, 23)
                    )
                )
                return
            }

            PetEvent.NotificationPermissionHandled -> {
                pendingNotificationPrompt = false
                updateSettings(currentSettings.copy(hasPromptedNotificationPermission = true))
                return
            }

            is PetEvent.SetOverlayEnabled -> {
                updateSettings(currentSettings.copy(overlayEnabled = event.enabled))
                return
            }

            PetEvent.ResetPet -> {
                viewModelScope.launch {
                    val fresh = repository.resetPet()
                    currentEntity = fresh
                    currentStats = fresh.toStats()
                    isSleeping = false
                    lastSimClockMillis = clock.millis()
                    lastPetTapMillis = 0L
                    activeDroppedFood = null
                    behavior.wakeUp()
                    publishState(deltaSeconds = 0f)
                }
                return
            }
        }
        publishState(deltaSeconds = 0f)
    }

    fun onFrameTick(deltaSeconds: Float) {
        if (currentEntity == null) return

        val nowMillis = clock.millis()
        val elapsedMillis = nowMillis - lastSimClockMillis
        if (elapsedMillis > 0L) {
            currentStats = currentStats.applyDecay(elapsedMillis, isSleeping)
            lastSimClockMillis = nowMillis
        } else if (elapsedMillis < 0L) {
            lastSimClockMillis = nowMillis
        }

        if (!isSleeping && currentStats.energy < GameBalance.AUTO_SLEEP_ENERGY_THRESHOLD) {
            isSleeping = true
            behavior.startSleeping()
        } else if (isSleeping && currentStats.energy >= GameBalance.STAT_MAX) {
            isSleeping = false
            behavior.wakeUp()
        }

        publishState(deltaSeconds)
    }

    fun onAppForeground() {
        if (!hasBeenBackgrounded) return
        hasBeenBackgrounded = false
        viewModelScope.launch {
            loadFromRepository()
        }
    }

    fun onAppBackground(onSaved: () -> Unit = {}) {
        hasBeenBackgrounded = true
        viewModelScope.launch {
            withContext(NonCancellable) {
                saveCurrentState()
            }
            onSaved()
        }
    }

    private fun updateSettings(updated: SettingsEntity) {
        currentSettings = updated
        publishState(deltaSeconds = 0f)
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    private fun publishState(deltaSeconds: Float) {
        val mood = currentStats.mood(isSleeping = isSleeping)
        val frameState = behavior.update(deltaSeconds, mood)

        val currentBehavior = frameState.state
        if (currentBehavior !is PetState.Eating || currentBehavior.hasArrived) {
            activeDroppedFood = null
        }

        val ballPosition = if (currentBehavior is PetState.Playing) {
            if (currentBehavior.returning || currentBehavior.remainingSeconds > 0f) {
                PetPosition(frameState.position.x + if (frameState.facingLeft) -24f else 24f, frameState.position.y)
            } else {
                PetPosition(currentBehavior.targetX, currentBehavior.targetY)
            }
        } else {
            null
        }

        _uiState.value = PetUiState(
            isLoading = false,
            petName = currentEntity?.name ?: PetEntity.DEFAULT_PET_NAME,
            preset = PetCatalog.byId(currentEntity?.skinId),
            stats = currentStats,
            mood = mood,
            isSleeping = isSleeping,
            isNight = DayNightCycle.isNight(clock),
            settings = currentSettings,
            showOnboarding = currentEntity != null && !currentSettings.onboardingDone,
            pendingNotificationPrompt = pendingNotificationPrompt,
            frameState = frameState,
            droppedFood = activeDroppedFood,
            activeBallPosition = ballPosition
        )
    }

    private suspend fun loadFromRepository() {
        val loaded = repository.loadOrCreatePet()
        val settings = repository.getOrCreateSettings()
        currentEntity = loaded
        currentStats = loaded.toStats()
        currentSettings = settings
        isSleeping = loaded.isSleeping
        lastSimClockMillis = clock.millis()
        onMuteChanged(!settings.soundOn)

        if (isSleeping) {
            behavior.startSleeping()
        } else {
            behavior.wakeUp()
        }
        publishState(deltaSeconds = 0f)
    }

    private suspend fun saveCurrentState() {
        val entity = currentEntity ?: return
        currentEntity = repository.savePet(
            current = entity,
            stats = currentStats,
            isSleeping = isSleeping
        )
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val soundManager = container.soundManager
                PetViewModel(
                    repository = container.petRepository,
                    clock = container.clock,
                    soundPlayer = soundManager,
                    onMuteChanged = { muted -> soundManager.isMuted = muted }
                )
            }
        }
    }
}
