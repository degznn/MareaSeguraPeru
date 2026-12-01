package com.example.mareaseguraperu.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun laMigracionConservaLosFavoritosYCreaLaCache() = runBlocking {
        context.deleteDatabase(DATABASE)
        // Base de datos tal como la dejaba la versión 1 de la app.
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(DATABASE), null).use { db ->
            db.execSQL("CREATE TABLE IF NOT EXISTS `favorite_zones` (`zoneId` TEXT NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`zoneId`))")
            db.execSQL("INSERT INTO favorite_zones (zoneId, addedAt) VALUES ('ilo', 1)")
            db.version = 1
        }

        val database = Room.databaseBuilder(context, MareaSeguraDatabase::class.java, DATABASE)
            .addMigrations(MIGRATION_1_2)
            .build()
        try {
            assertEquals(listOf("ilo"), database.favoriteZoneDao().observeAll().first().map { it.zoneId })
            assertNull(database.cachedForecastDao().findByZone("ilo"))
        } finally {
            database.close()
            context.deleteDatabase(DATABASE)
        }
    }

    private companion object {
        const val DATABASE = "migration-test"
    }
}
