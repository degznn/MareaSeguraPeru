package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.local.FavoriteZoneDao
import com.example.mareaseguraperu.data.local.FavoriteZoneEntity
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFavoriteZoneRepository(
    private val dao: FavoriteZoneDao,
) : FavoriteZoneRepository {
    override fun observeFavoriteIds(): Flow<Set<String>> = dao.observeAll()
        .map { favorites -> favorites.map { it.zoneId }.toSet() }

    override suspend fun add(zone: CoastalZone) {
        dao.insert(FavoriteZoneEntity(zoneId = zone.id, addedAt = System.currentTimeMillis()))
    }

    override suspend fun remove(zoneId: String) {
        dao.deleteById(zoneId)
    }

    override suspend fun toggle(zone: CoastalZone) {
        if (dao.findById(zone.id) == null) add(zone) else remove(zone.id)
    }
}
