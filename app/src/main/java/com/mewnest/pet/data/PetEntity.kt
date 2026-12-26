package com.mewnest.pet.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetStats

@Entity(tableName = "pet")
data class PetEntity(
    @PrimaryKey val id: Int = DEFAULT_PET_ID,
    val name: String = DEFAULT_PET_NAME,
    val species: String = DEFAULT_SPECIES,
    val skinId: String = DEFAULT_SKIN_ID,
    val hunger: Float = GameBalance.INITIAL_STAT_VALUE,
    val happiness: Float = GameBalance.INITIAL_STAT_VALUE,
    val energy: Float = GameBalance.INITIAL_STAT_VALUE,
    val cleanliness: Float = GameBalance.INITIAL_STAT_VALUE,
    val isSleeping: Boolean = false,
    val bondPoints: Int = 0,
    val lastUpdated: Long,
    val createdAt: Long
) {
    fun toStats(): PetStats = PetStats(
        hunger = hunger,
        happiness = happiness,
        energy = energy,
        cleanliness = cleanliness
    ).clamped()

    fun withStats(
        stats: PetStats,
        isSleeping: Boolean,
        lastUpdated: Long,
        bondPoints: Int = this.bondPoints
    ): PetEntity {
        val clamped = stats.clamped()
        return copy(
            hunger = clamped.hunger,
            happiness = clamped.happiness,
            energy = clamped.energy,
            cleanliness = clamped.cleanliness,
            isSleeping = isSleeping,
            bondPoints = bondPoints.coerceAtLeast(0),
            lastUpdated = lastUpdated
        )
    }

    companion object {
        const val DEFAULT_PET_ID = 1
        const val DEFAULT_PET_NAME = "Mew"
        const val DEFAULT_SPECIES = "cat"
        const val DEFAULT_SKIN_ID = "cat_tabby_ginger"
    }
}

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val itemId: String,
    val count: Int
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val soundOn: Boolean = true,
    val notificationsOn: Boolean = true,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 8,
    val onboardingDone: Boolean = false,
    val lastReminderSentAt: Long = 0L,
    val hasPromptedNotificationPermission: Boolean = false,
    val overlayEnabled: Boolean = false
)
