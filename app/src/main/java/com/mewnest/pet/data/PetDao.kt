package com.mewnest.pet.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PetDao {
    @Query("SELECT * FROM pet WHERE id = :id LIMIT 1")
    suspend fun getPet(id: Int = PetEntity.DEFAULT_PET_ID): PetEntity?

    @Upsert
    suspend fun upsertPet(pet: PetEntity)

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): SettingsEntity?

    @Upsert
    suspend fun upsertSettings(settings: SettingsEntity)
}
