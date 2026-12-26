package com.mewnest.pet.data

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {

    private class MutableClock(private var millis: Long) : Clock() {
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
        override fun instant(): Instant = Instant.ofEpochMilli(millis)
        override fun millis(): Long = millis
        fun advanceHours(hours: Long) {
            millis += hours * 3_600_000L
        }
    }

    @Test
    fun saveReloadAndOfflineDecayPersistInRoom() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val clock = MutableClock(1_700_000_000_000L)
            val repo = PetRepository(db.petDao(), clock)

            val initial = repo.loadOrCreatePet()
            assertEquals(85f, initial.hunger, 0.01f)

            repo.selectPetPreset(skinId = "dog_corgi", species = "dog")
            clock.advanceHours(4)

            val reloaded = repo.loadOrCreatePet()
            assertEquals("dog_corgi", reloaded.skinId)
            assertEquals("dog", reloaded.species)
            assertEquals(53f, reloaded.hunger, 0.1f) // 85 - 4*8
        } finally {
            db.close()
        }
    }

    @Test
    fun migrationsFromVersion1ToVersion3PreserveSettings() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE settings (id INTEGER NOT NULL PRIMARY KEY, soundOn INTEGER NOT NULL, notificationsOn INTEGER NOT NULL, quietHoursStart INTEGER NOT NULL, quietHoursEnd INTEGER NOT NULL, onboardingDone INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE pet (id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, species TEXT NOT NULL, skinId TEXT NOT NULL, hunger REAL NOT NULL, happiness REAL NOT NULL, energy REAL NOT NULL, cleanliness REAL NOT NULL, isSleeping INTEGER NOT NULL, lastUpdated INTEGER NOT NULL, createdAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO settings VALUES (1, 0, 1, 21, 7, 1)"
                )
                db.execSQL(
                    "INSERT INTO pet VALUES (1, 'Mew', 'cat', 'cat_tabby_ginger', 80.0, 80.0, 80.0, 80.0, 0, 1000, 1000)"
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(callback)
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        try {
            AppDatabase.MIGRATION_1_2.migrate(db)
            AppDatabase.MIGRATION_2_3.migrate(db)
            AppDatabase.MIGRATION_3_4.migrate(db)

            db.query("SELECT soundOn, notificationsOn, quietHoursStart, quietHoursEnd, onboardingDone, lastReminderSentAt, hasPromptedNotificationPermission, overlayEnabled FROM settings WHERE id = 1")
                .use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                    assertEquals(1, cursor.getInt(1))
                    assertEquals(21, cursor.getInt(2))
                    assertEquals(7, cursor.getInt(3))
                    assertEquals(1, cursor.getInt(4))
                    assertEquals(0L, cursor.getLong(5))
                    assertEquals(0, cursor.getInt(6))
                    assertFalse(cursor.getInt(7) != 0)
                }

            db.query("SELECT bondPoints FROM pet WHERE id = 1").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
        } finally {
            db.close()
            helper.close()
        }
    }
}
