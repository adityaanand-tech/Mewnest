package com.mewnest.pet.data

import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetStats
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class PetRepositoryTest {

    private class FakeClock(private var currentMillis: Long) : Clock() {
        override fun getZone(): ZoneId = ZoneId.of("UTC")
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = Instant.ofEpochMilli(currentMillis)
        override fun millis(): Long = currentMillis

        fun advanceHours(hours: Long) {
            currentMillis += hours * 3_600_000L
        }

        fun rewindHours(hours: Long) {
            currentMillis -= hours * 3_600_000L
        }
    }

    private class FakePetDao : PetDao {
        var storedPet: PetEntity? = null
        var storedSettings: SettingsEntity? = null

        override suspend fun getPet(id: Int): PetEntity? = storedPet
        override suspend fun upsertPet(pet: PetEntity) {
            storedPet = pet
        }

        override suspend fun getSettings(): SettingsEntity? = storedSettings
        override suspend fun upsertSettings(settings: SettingsEntity) {
            storedSettings = settings
        }
    }

    @Test
    fun firstLaunchCreatesDefaultPetWithCurrentTimestamp() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)

        val pet = repo.loadOrCreatePet()

        assertEquals(GameBalance.INITIAL_STAT_VALUE, pet.hunger, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, pet.happiness, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, pet.energy, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, pet.cleanliness, 0.001f)
        assertEquals(1_700_000_000_000L, pet.lastUpdated)
        assertEquals(1_700_000_000_000L, pet.createdAt)
        assertEquals(pet, dao.storedPet)
    }

    @Test
    fun eightHoursAwakeAppliesAwakeDecay() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        repo.loadOrCreatePet()

        clock.advanceHours(8)
        val after = repo.loadOrCreatePet()

        // 85 - 8*8 = 21, 85 - 8*6 = 37, 85 - 8*5 = 45, 85 - 8*4 = 53
        assertEquals(21f, after.hunger, 0.001f)
        assertEquals(37f, after.happiness, 0.001f)
        assertEquals(45f, after.energy, 0.001f)
        assertEquals(53f, after.cleanliness, 0.001f)
        assertEquals(clock.millis(), after.lastUpdated)
    }

    @Test
    fun eightHoursAsleepRecoversEnergyAndDecaysSlowly() = runTest {
        val startMillis = 1_700_000_000_000L
        val clock = FakeClock(currentMillis = startMillis)
        val dao = FakePetDao().apply {
            storedPet = PetEntity(
                hunger = 80f,
                happiness = 80f,
                energy = 20f,
                cleanliness = 80f,
                isSleeping = true,
                lastUpdated = startMillis,
                createdAt = startMillis
            )
        }
        val repo = PetRepository(dao, clock)

        clock.advanceHours(8)
        val after = repo.loadOrCreatePet()

        // Sleeping: hunger 80 - 24 = 56, happiness 80 - 16 = 64, energy min(100, 20 + 96) = 100, cleanliness 80 - 8 = 72
        assertEquals(56f, after.hunger, 0.001f)
        assertEquals(64f, after.happiness, 0.001f)
        assertEquals(100f, after.energy, 0.001f)
        assertEquals(72f, after.cleanliness, 0.001f)
        assertEquals(clock.millis(), after.lastUpdated)
    }

    @Test
    fun clockMovedBackwardsAppliesNoDecayAndResetsTimestamp() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        val initial = repo.loadOrCreatePet()

        clock.rewindHours(5)
        val after = repo.loadOrCreatePet()

        assertEquals(initial.hunger, after.hunger, 0.001f)
        assertEquals(initial.happiness, after.happiness, 0.001f)
        assertEquals(initial.energy, after.energy, 0.001f)
        assertEquals(initial.cleanliness, after.cleanliness, 0.001f)
        assertEquals(clock.millis(), after.lastUpdated)
    }

    @Test
    fun completeOnboardingSavesNameAndMarksDone() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        repo.loadOrCreatePet()

        val (pet, settings) = repo.completeOnboarding("  Mochi  ")

        assertEquals("Mochi", pet.name)
        assertEquals(true, settings.onboardingDone)
        assertEquals("Mochi", dao.storedPet?.name)
        assertEquals(true, dao.storedSettings?.onboardingDone)
    }

    @Test
    fun resetPetRestoresDefaultStatsAndPreservesName() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao().apply {
            storedPet = PetEntity(
                name = "Mochi",
                hunger = 20f,
                happiness = 25f,
                energy = 15f,
                cleanliness = 30f,
                isSleeping = true,
                lastUpdated = 1_700_000_000_000L,
                createdAt = 1_700_000_000_000L
            )
        }
        val repo = PetRepository(dao, clock)
        clock.advanceHours(3)

        val reset = repo.resetPet()

        assertEquals("Mochi", reset.name)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, reset.hunger, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, reset.happiness, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, reset.energy, 0.001f)
        assertEquals(GameBalance.INITIAL_STAT_VALUE, reset.cleanliness, 0.001f)
        assertEquals(false, reset.isSleeping)
        assertEquals(clock.millis(), reset.lastUpdated)
    }

    @Test
    fun selectPetPresetPersistsBreedAndSpecies() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        repo.loadOrCreatePet()

        val updated = repo.selectPetPreset(skinId = "dog_corgi", species = "dog")

        assertEquals("dog_corgi", updated.skinId)
        assertEquals("dog", updated.species)
        assertEquals("dog_corgi", dao.storedPet?.skinId)
    }

    @Test
    fun savePetMergesLatestPresetAndMaxBondAgainstStaleSnapshots() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        val staleViewModelSnapshot = repo.loadOrCreatePet()

        // Overlay updates preset and earns higher bondPoints concurrently
        val newerOverlayRow = repo.selectPetPreset(skinId = "cat_siamese", species = "cat")
        repo.savePet(
            current = newerOverlayRow,
            stats = PetStats(hunger = 95f, happiness = 95f, energy = 90f, cleanliness = 90f),
            isSleeping = false,
            bondPoints = 32
        )

        // Foreground flush using an older entity snapshot must preserve newer skinId and higher bondPoints
        val merged = repo.savePet(
            current = staleViewModelSnapshot,
            stats = PetStats(hunger = 70f, happiness = 88f, energy = 80f, cleanliness = 85f),
            isSleeping = true,
            bondPoints = 10
        )

        assertEquals("cat_siamese", merged.skinId)
        assertEquals(32, merged.bondPoints)
        assertEquals(true, merged.isSleeping)
        assertEquals(70f, merged.hunger, 0.001f)
    }

    @Test
    fun renamePetSanitizesAndPersistsName() = runTest {
        val clock = FakeClock(currentMillis = 1_700_000_000_000L)
        val dao = FakePetDao()
        val repo = PetRepository(dao, clock)
        repo.selectPetPreset(skinId = "dog_shiba", species = "dog")

        val renamed = repo.renamePet("  Mochi \n Star  ")
        assertEquals("Mochi Star", renamed.name)
        assertEquals("Mochi Star", dao.storedPet?.name)

        val fallback = repo.renamePet("   ")
        assertEquals("Biscuit", fallback.name)
    }
}
