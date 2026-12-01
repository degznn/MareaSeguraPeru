package com.example.mareaseguraperu.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedForecastDao {
    @Query("SELECT * FROM cached_forecasts WHERE zoneId = :zoneId LIMIT 1")
    suspend fun findByZone(zoneId: String): CachedForecastEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(forecast: CachedForecastEntity)
}
