package com.mewnest.pet.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.data.PetDao
import com.mewnest.pet.data.PetEntity
import com.mewnest.pet.data.PetRepository
import com.mewnest.pet.data.SettingsEntity
import com.mewnest.pet.game.FoodType
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class PetViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeClock(private var millis: Long = 1_700_000_000_000L) : Clock() {
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
        override fun instant(): Instant = Instant.ofEpochMilli(millis)
        override fun millis(): Long = millis
        fun advanceMillis(delta: Long) {
            millis += delta
        }
    }

    private class FakeDao : PetDao {
        var pet: PetEntity? = null
        var settings: SettingsEntity? = null
        override suspend fun getPet(id: Int): PetEntity? = pet
        override suspend fun upsertPet(pet: PetEntity) {
            this.pet = pet
        }
        override suspend fun getSettings(): SettingsEntity? = settings
        override suspend fun upsertSettings(settings: SettingsEntity) {
            this.settings = settings
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun allCareInteractionsSettingsAndPresetSelectionUpdateState() = runTest(testDispatcher) {
        val clock = FakeClock()
        val dao = FakeDao().apply {
            pet = PetEntity(
                name = "Mew",
                hunger = 50f,
                happiness = 50f,
                energy = 60f,
                cleanliness = 40f,
                lastUpdated = clock.millis(),
                createdAt = clock.millis()
            )
            settings = SettingsEntity(onboardingDone = true)
        }
        val repo = PetRepository(dao, clock)
        val playedSounds = mutableListOf<PetSound>()
        var mutedFlag = false

        val store = ViewModelStore()
        try {
            val vm = ViewModelProvider(
                store,
                viewModelFactory {
                    initializer {
                        PetViewModel(
                            repository = repo,
                            clock = clock,
                            soundPlayer = { playedSounds.add(it) },
                            onMuteChanged = { mutedFlag = it }
                        )
                    }
                }
            )[PetViewModel::class.java]

            testDispatcher.scheduler.runCurrent()
            assertFalse(vm.uiState.value.isLoading)

            // Feed
            vm.onEvent(PetEvent.Feed(FoodType.KIBBLE))
            assertEquals(75f, vm.uiState.value.stats.hunger, 0.01f)
            assertTrue(vm.uiState.value.pendingNotificationPrompt)
            vm.onEvent(PetEvent.NotificationPermissionHandled)
            testDispatcher.scheduler.runCurrent()
            assertFalse(vm.uiState.value.pendingNotificationPrompt)

            // Pet (rate limited 5s)
            vm.onEvent(PetEvent.PetTapped)
            assertEquals(57f, vm.uiState.value.stats.happiness, 0.01f)
            clock.advanceMillis(2_000L)
            vm.onEvent(PetEvent.PetTapped)
            assertEquals(57f, vm.uiState.value.stats.happiness, 0.01f)

            // Ball + Clean + Sleep
            vm.onEvent(PetEvent.FlickBall(100f, 300f, 200f, -200f))
            assertEquals(72f, vm.uiState.value.stats.happiness, 0.01f)
            vm.onEvent(PetEvent.CleanPet)
            assertEquals(80f, vm.uiState.value.stats.cleanliness, 0.01f)
            vm.onEvent(PetEvent.ToggleSleep)
            assertTrue(vm.uiState.value.isSleeping)

            // Sound mute + Preset switch
            vm.onEvent(PetEvent.SetSoundEnabled(false))
            testDispatcher.scheduler.runCurrent()
            assertTrue(mutedFlag)

            val corgi = PetCatalog.byId("dog_corgi")
            vm.onEvent(PetEvent.SelectPreset(corgi))
            testDispatcher.scheduler.runCurrent()
            assertEquals("dog_corgi", vm.uiState.value.preset.id)
            assertEquals("Hi! I'm Corgi!", vm.uiState.value.petBubble)

            vm.onEvent(PetEvent.RenamePet("Waffles"))
            testDispatcher.scheduler.runCurrent()
            assertEquals("Waffles", vm.uiState.value.petName)
            assertEquals("Call me Waffles!", vm.uiState.value.petBubble)

            // Reset restores initial stats
            vm.onEvent(PetEvent.ResetPet)
            testDispatcher.scheduler.runCurrent()
            assertEquals(GameBalance.INITIAL_STAT_VALUE, vm.uiState.value.stats.hunger, 0.01f)
            assertFalse(vm.uiState.value.isSleeping)

            vm.onEvent(PetEvent.SetOverlayEnabled(true))
            testDispatcher.scheduler.runCurrent()
            assertTrue(vm.uiState.value.settings.overlayEnabled)
        } finally {
            store.clear()
        }
    }
}
