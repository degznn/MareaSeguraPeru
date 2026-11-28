package com.example.mareaseguraperu.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_zones")
data class FavoriteZoneEntity(
    @PrimaryKey val zoneId: String,
    val addedAt: Long,
)
