package com.example.mareaseguraperu.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoriteZoneEntity::class, CachedForecastEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class MareaSeguraDatabase : RoomDatabase() {
    abstract fun favoriteZoneDao(): FavoriteZoneDao

    abstract fun cachedForecastDao(): CachedForecastDao
}

/**
 * Versión 2: agrega la tabla de pronósticos guardados sin tocar los favoritos existentes.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `cached_forecasts` (" +
                "`zoneId` TEXT NOT NULL, `json` TEXT NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`zoneId`))",
        )
    }
}

object MareaSeguraDatabaseProvider {
    @Volatile
    private var instance: MareaSeguraDatabase? = null

    fun get(context: Context): MareaSeguraDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            MareaSeguraDatabase::class.java,
            "marea_segura_database",
        )
            .addMigrations(MIGRATION_1_2)
            .build()
            .also { instance = it }
    }
}
