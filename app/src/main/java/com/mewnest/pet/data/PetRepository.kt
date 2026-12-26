package com.mewnest.pet.data

import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.game.PetNameSanitizer
import com.mewnest.pet.game.PetStats
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock

/**
 * Coordinates serialized local persistence and offline decay calculation using an injected [Clock].
 * All Room reads/writes share one [Mutex] so foreground UI, background overlay, and WorkManager
 * cannot overwrite each other with stale snapshots.
 */
class PetRepository(
    private val petDao: PetDao,
    private val clock: Clock
) {
    private val ioMutex = Mutex()

    /**
     * Loads the saved pet and applies offline decay from `lastUpdated`, or creates
     * a new pet on first launch.
     */
    suspend fun loadOrCreatePet(): PetEntity = ioMutex.withLock {
        loadOrCreatePetLocked()
    }

    /**
     * Atomically updates stats/sleep/bond on top of the latest stored pet row (preserving newer
     * skinId, name, or bondPoints if another component changed them).
     */
    suspend fun savePet(
        current: PetEntity,
        stats: PetStats,
        isSleeping: Boolean,
        bondPoints: Int = current.bondPoints
    ): PetEntity = ioMutex.withLock {
        val latest = petDao.getPet() ?: current
        val mergedBond = maxOf(latest.bondPoints, bondPoints)
        val updated = latest.withStats(
            stats = stats,
            isSleeping = isSleeping,
            lastUpdated = clock.millis(),
            bondPoints = mergedBond
        )
        petDao.upsertPet(updated)
        updated
    }

    suspend fun getOrCreateSettings(): SettingsEntity = ioMutex.withLock {
        val existing = petDao.getSettings()
        if (existing != null) return@withLock existing
        val defaults = SettingsEntity()
        petDao.upsertSettings(defaults)
        defaults
    }

    suspend fun saveSettings(settings: SettingsEntity) = ioMutex.withLock {
        petDao.upsertSettings(settings)
    }

    suspend fun completeOnboarding(
        petName: String,
        skinId: String = PetEntity.DEFAULT_SKIN_ID,
        species: String = PetEntity.DEFAULT_SPECIES
    ): Pair<PetEntity, SettingsEntity> = ioMutex.withLock {
        val validPreset = PetCatalog.byId(skinId)
        val cleanName = PetNameSanitizer.sanitize(petName, fallback = validPreset.defaultPetName)
        val pet = loadOrCreatePetLocked().copy(
            name = cleanName,
            skinId = validPreset.id,
            species = validPreset.species.name.lowercase()
        )
        petDao.upsertPet(pet)

        val settings = (petDao.getSettings() ?: SettingsEntity()).copy(onboardingDone = true)
        petDao.upsertSettings(settings)
        pet to settings
    }

    suspend fun selectPetPreset(
        skinId: String,
        species: String
    ): PetEntity = ioMutex.withLock {
        val validPreset = PetCatalog.byId(skinId)
        val pet = loadOrCreatePetLocked().copy(
            skinId = validPreset.id,
            species = validPreset.species.name.lowercase()
        )
        petDao.upsertPet(pet)
        pet
    }

    suspend fun renamePet(newName: String): PetEntity = ioMutex.withLock {
        val current = loadOrCreatePetLocked()
        val preset = PetCatalog.byId(current.skinId)
        val cleanName = PetNameSanitizer.sanitize(newName, fallback = preset.defaultPetName)
        val updated = current.copy(name = cleanName)
        petDao.upsertPet(updated)
        updated
    }

    suspend fun resetPet(name: String? = null): PetEntity = ioMutex.withLock {
        val existing = petDao.getPet()
        val rawName = name ?: existing?.name ?: PetEntity.DEFAULT_PET_NAME
        val finalName = PetNameSanitizer.sanitize(rawName, fallback = PetEntity.DEFAULT_PET_NAME)
        val now = clock.millis()
        val validPreset = PetCatalog.byId(existing?.skinId)
        val fresh = PetEntity(
            name = finalName,
            species = validPreset.species.name.lowercase(),
            skinId = validPreset.id,
            bondPoints = existing?.bondPoints ?: 0,
            lastUpdated = now,
            createdAt = now
        )
        petDao.upsertPet(fresh)
        fresh
    }

    private suspend fun loadOrCreatePetLocked(): PetEntity {
        val now = clock.millis()
        val existing = petDao.getPet()
        if (existing == null) {
            val fresh = PetEntity(
                lastUpdated = now,
                createdAt = now
            )
            petDao.upsertPet(fresh)
            return fresh
        }

        val updated = applyOfflineDecay(existing, now)
        if (updated != existing) {
            petDao.upsertPet(updated)
        }
        return updated
    }

    private fun applyOfflineDecay(pet: PetEntity, nowMillis: Long): PetEntity {
        val elapsedMillis = nowMillis - pet.lastUpdated
        if (elapsedMillis <= 0L) {
            return if (elapsedMillis < 0L) pet.copy(lastUpdated = nowMillis) else pet
        }
        val decayedStats = pet.toStats().applyDecay(
            elapsedMillis = elapsedMillis,
            isSleeping = pet.isSleeping
        )
        return pet.withStats(
            stats = decayedStats,
            isSleeping = pet.isSleeping,
            lastUpdated = nowMillis
        )
    }
}
