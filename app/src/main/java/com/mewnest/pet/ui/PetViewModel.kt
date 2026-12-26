package com.mewnest.pet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mewnest.pet.AppContainer
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.art.PetSpecies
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
import com.mewnest.pet.game.PetBond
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
    data class RenamePet(val newName: String) : PetEvent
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
    val bondPoints: Int = 0,
    val bondLevel: Int = 1,
    val bondProgress: Float = 0f,
    val isSleeping: Boolean = false,
    val isNight: Boolean = false,
    val settings: SettingsEntity = SettingsEntity(),
    val showOnboarding: Boolean = false,
    val pendingNotificationPrompt: Boolean = false,
    val frameState: PetFrameState? = null,
    val droppedFood: DroppedFood? = null,
    val activeBallPosition: PetPosition? = null,
    val petBubble: String? = null
)

/**
 * Coordinates [PetRepository] persistence, offline/real-time decay, bond growth,
 * sound playback, settings, onboarding, and [PetBehavior] frame ticks.
 */
class PetViewModel(
    private val repository: PetRepository,
    private val clock: Clock,
    private val soundPlayer: PetSoundPlayer = PetSoundPlayer {},
    private val onMuteChanged: (Boolean) -> Unit = {},
    private val beforeForegroundReload: suspend () -> Unit = {}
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
    private var currentBondPoints: Int = 0
    private var currentSettings: SettingsEntity = SettingsEntity()
    private var isSleeping: Boolean = false
    private var lastSimClockMillis: Long = clock.millis()
    private var lastPetTapMillis: Long = 0L
    private var hasBeenBackgrounded: Boolean = false
    private var pendingNotificationPrompt: Boolean = false
    private var activeDroppedFood: DroppedFood? = null
    private var activeBubble: String? = null
    private var bubbleClearJob: Job? = null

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
                val levelBefore = PetBond.levelForPoints(currentBondPoints)
                currentBondPoints = PetBond.awardPoints(currentBondPoints, PetBond.FEED_POINTS)
                val levelAfter = PetBond.levelForPoints(currentBondPoints)
                val target = if (event.targetX != null && event.targetY != null) {
                    currentBounds.clamp(event.targetX, event.targetY)
                } else {
                    null
                }
                activeDroppedFood = target?.let { DroppedFood(event.food, it) }
                behavior.startEating(target?.x, target?.y)
                soundPlayer.play(PetSound.CHEW)
                val msg = if (levelAfter > levelBefore) {
                    "Level up! Lv.$levelAfter!"
                } else {
                    when (event.food) {
                        FoodType.TREAT -> "Sweet treat!"
                        FoodType.KIBBLE -> "Yum, crunchy!"
                        FoodType.FISH -> "Delicious fish!"
                    }
                }
                showBubble(msg)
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
                val levelBefore = PetBond.levelForPoints(currentBondPoints)
                if (result.happinessRewarded) {
                    currentBondPoints = PetBond.awardPoints(currentBondPoints, PetBond.PET_POINTS)
                }
                val levelAfter = PetBond.levelForPoints(currentBondPoints)
                currentStats = result.stats
                lastPetTapMillis = result.lastPetMillis
                activeDroppedFood = null
                behavior.startBeingPetted()
                soundPlayer.play(PetSound.PURR)
                val isDog = PetCatalog.byId(currentEntity?.skinId).species == PetSpecies.DOG
                val msg = when {
                    levelAfter > levelBefore -> "Level up! Lv.$levelAfter!"
                    isDog -> "Woof! Happy~"
                    else -> "Purr~ Happy!"
                }
                showBubble(msg)
            }

            is PetEvent.FlickBall -> {
                isSleeping = false
                currentStats = PlayBallAction.apply(currentStats)
                val levelBefore = PetBond.levelForPoints(currentBondPoints)
                currentBondPoints = PetBond.awardPoints(currentBondPoints, PetBond.BALL_POINTS)
                val levelAfter = PetBond.levelForPoints(currentBondPoints)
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
                showBubble(if (levelAfter > levelBefore) "Level up! Lv.$levelAfter!" else "Catch time!")
            }

            PetEvent.CleanPet -> {
                isSleeping = false
                currentStats = CleanAction.apply(currentStats)
                val levelBefore = PetBond.levelForPoints(currentBondPoints)
                currentBondPoints = PetBond.awardPoints(currentBondPoints, PetBond.CLEAN_POINTS)
                val levelAfter = PetBond.levelForPoints(currentBondPoints)
                activeDroppedFood = null
                behavior.startBeingCleaned()
                soundPlayer.play(PetSound.SPLASH)
                showBubble(if (levelAfter > levelBefore) "Level up! Lv.$levelAfter!" else "So sparkly clean!")
            }

            PetEvent.ToggleSleep -> {
                isSleeping = SleepAction.toggle(isSleeping)
                activeDroppedFood = null
                if (isSleeping) {
                    behavior.startSleeping()
                    soundPlayer.play(PetSound.YAWN)
                    showBubble("Sweet dreams...")
                } else {
                    behavior.wakeUp()
                    showBubble("Good morning!")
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
                    currentBondPoints = pet.bondPoints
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
                    showBubble("Hi! I'm ${event.preset.displayName}!")
                    publishState(deltaSeconds = 0f)
                }
                return
            }

            is PetEvent.RenamePet -> {
                viewModelScope.launch {
                    val renamed = repository.renamePet(event.newName)
                    currentEntity = renamed
                    showBubble("Call me ${renamed.name}!")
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
                    currentBondPoints = fresh.bondPoints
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
            beforeForegroundReload()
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
            bondPoints = currentBondPoints,
            bondLevel = PetBond.levelForPoints(currentBondPoints),
            bondProgress = PetBond.progressInLevel(currentBondPoints),
            isSleeping = isSleeping,
            isNight = DayNightCycle.isNight(clock),
            settings = currentSettings,
            showOnboarding = currentEntity != null && !currentSettings.onboardingDone,
            pendingNotificationPrompt = pendingNotificationPrompt,
            frameState = frameState,
            droppedFood = activeDroppedFood,
            activeBallPosition = ballPosition,
            petBubble = activeBubble
        )
    }

    private fun showBubble(text: String) {
        activeBubble = text
        bubbleClearJob?.cancel()
        bubbleClearJob = viewModelScope.launch {
            delay(BUBBLE_DURATION_MS)
            activeBubble = null
            publishState(deltaSeconds = 0f)
        }
    }

    private suspend fun loadFromRepository() {
        val loaded = repository.loadOrCreatePet()
        val settings = repository.getOrCreateSettings()
        currentEntity = loaded
        currentStats = loaded.toStats()
        currentBondPoints = loaded.bondPoints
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
            isSleeping = isSleeping,
            bondPoints = currentBondPoints
        )
    }

    companion object {
        private const val BUBBLE_DURATION_MS = 2_400L

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val soundManager = container.soundManager
                PetViewModel(
                    repository = container.petRepository,
                    clock = container.clock,
                    soundPlayer = soundManager,
                    onMuteChanged = { muted -> soundManager.isMuted = muted },
                    beforeForegroundReload = {
                        withTimeoutOrNull(1_500L) {
                            container.awaitOverlayStoppedIfActive()
                        }
                    }
                )
            }
        }
    }
}
