package com.example.mareaseguraperu.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteZoneDao {
    @Query("SELECT * FROM favorite_zones ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<FavoriteZoneEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_zones WHERE zoneId = :zoneId)")
    fun observeIsFavorite(zoneId: String): Flow<Boolean>

    @Query("SELECT * FROM favorite_zones WHERE zoneId = :zoneId LIMIT 1")
    suspend fun findById(zoneId: String): FavoriteZoneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteZoneEntity)

    @Query("DELETE FROM favorite_zones WHERE zoneId = :zoneId")
    suspend fun deleteById(zoneId: String)
}
