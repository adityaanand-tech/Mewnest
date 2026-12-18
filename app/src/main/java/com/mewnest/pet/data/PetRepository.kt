package com.mewnest.pet.data

import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.game.PetNameSanitizer
import com.mewnest.pet.game.PetStats
import java.time.Clock

/**
 * Coordinates local persistence and offline decay calculation using an injected [Clock].
 */
class PetRepository(
    private val petDao: PetDao,
    private val clock: Clock
) {
    /**
     * Loads the saved pet and applies offline decay from `lastUpdated`, or creates
     * a new pet on first launch.
     *
     * If the device clock moved backwards (`now < lastUpdated`), zero decay is applied
     * and `lastUpdated` is reset to `now`.
     */
    suspend fun loadOrCreatePet(): PetEntity {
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

    suspend fun savePet(
        current: PetEntity,
        stats: PetStats,
        isSleeping: Boolean
    ): PetEntity {
        val updated = current.withStats(
            stats = stats,
            isSleeping = isSleeping,
            lastUpdated = clock.millis()
        )
        petDao.upsertPet(updated)
        return updated
    }

    suspend fun getOrCreateSettings(): SettingsEntity {
        val existing = petDao.getSettings()
        if (existing != null) return existing
        val defaults = SettingsEntity()
        petDao.upsertSettings(defaults)
        return defaults
    }

    suspend fun saveSettings(settings: SettingsEntity) {
        petDao.upsertSettings(settings)
    }

    suspend fun completeOnboarding(
        petName: String,
        skinId: String = PetEntity.DEFAULT_SKIN_ID,
        species: String = PetEntity.DEFAULT_SPECIES
    ): Pair<PetEntity, SettingsEntity> {
        val validPreset = PetCatalog.byId(skinId)
        val cleanName = PetNameSanitizer.sanitize(petName, fallback = validPreset.defaultPetName)
        val pet = loadOrCreatePet().copy(
            name = cleanName,
            skinId = validPreset.id,
            species = validPreset.species.name.lowercase()
        )
        petDao.upsertPet(pet)

        val settings = getOrCreateSettings().copy(onboardingDone = true)
        petDao.upsertSettings(settings)
        return pet to settings
    }

    suspend fun selectPetPreset(
        skinId: String,
        species: String
    ): PetEntity {
        val validPreset = PetCatalog.byId(skinId)
        val pet = loadOrCreatePet().copy(
            skinId = validPreset.id,
            species = validPreset.species.name.lowercase()
        )
        petDao.upsertPet(pet)
        return pet
    }

    suspend fun resetPet(name: String? = null): PetEntity {
        val existing = petDao.getPet()
        val rawName = name ?: existing?.name ?: PetEntity.DEFAULT_PET_NAME
        val finalName = PetNameSanitizer.sanitize(rawName, fallback = PetEntity.DEFAULT_PET_NAME)
        val now = clock.millis()
        val validPreset = PetCatalog.byId(existing?.skinId)
        val fresh = PetEntity(
            name = finalName,
            species = validPreset.species.name.lowercase(),
            skinId = validPreset.id,
            lastUpdated = now,
            createdAt = now
        )
        petDao.upsertPet(fresh)
        return fresh
    }

    private fun applyOfflineDecay(pet: PetEntity, nowMillis: Long): PetEntity {
        val elapsedMillis = nowMillis - pet.lastUpdated
        if (elapsedMillis <= 0L) {
            // Clock moved backwards (or same millisecond): apply no decay, reset timestamp.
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
