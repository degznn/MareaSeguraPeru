package com.example.mareaseguraperu.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Último pronóstico descargado de un puerto, guardado como JSON para mostrarlo sin conexión.
 */
@Entity(tableName = "cached_forecasts")
data class CachedForecastEntity(
    @PrimaryKey val zoneId: String,
    val json: String,
    val savedAt: Long,
)
