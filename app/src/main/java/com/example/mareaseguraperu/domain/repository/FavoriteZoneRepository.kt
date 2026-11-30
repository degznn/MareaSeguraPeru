package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.CoastalZone
import kotlinx.coroutines.flow.Flow

interface FavoriteZoneRepository {
    fun observeFavoriteIds(): Flow<Set<String>>
    suspend fun add(zone: CoastalZone)
    suspend fun remove(zoneId: String)
    suspend fun toggle(zone: CoastalZone)

    /** Sincroniza con la nube cuando la implementación la usa; por defecto no hace nada. */
    suspend fun syncWithCloud() = Unit
}
