package com.example.mareaseguraperu.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteZoneEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MareaSeguraDatabase : RoomDatabase() {
    abstract fun favoriteZoneDao(): FavoriteZoneDao
}

object MareaSeguraDatabaseProvider {
    @Volatile
    private var instance: MareaSeguraDatabase? = null

    fun get(context: Context): MareaSeguraDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            MareaSeguraDatabase::class.java,
            "marea_segura_database",
        ).build().also { instance = it }
    }
}
