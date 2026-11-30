package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.repository.CloudFavoritesDataSource
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Favoritos offline-first: Room es la fuente que observa la UI y cada cambio se copia a la nube.
 * Si la nube falla, el cambio local se conserva y el error se propaga para mostrarlo.
 */
class SyncedFavoriteZoneRepository(
    private val local: FavoriteZoneRepository,
    private val cloud: CloudFavoritesDataSource,
) : FavoriteZoneRepository {

    override fun observeFavoriteIds(): Flow<Set<String>> = local.observeFavoriteIds()

    override suspend fun add(zone: CoastalZone) {
        local.add(zone)
        cloud.save(zone)
    }

    override suspend fun remove(zoneId: String) {
        local.remove(zoneId)
        cloud.delete(zoneId)
    }

    override suspend fun toggle(zone: CoastalZone) {
        if (zone.id in local.observeFavoriteIds().first()) remove(zone.id) else add(zone)
    }

    /** Trae de la nube los favoritos que no estén en este equipo y sube los que falten allá. */
    override suspend fun syncWithCloud() {
        val localIds = local.observeFavoriteIds().first()
        val cloudIds = cloud.fetchIds()
        CoastalZones.available
            .filter { it.id in cloudIds && it.id !in localIds }
            .forEach { local.add(it) }
        CoastalZones.available
            .filter { it.id in localIds && it.id !in cloudIds }
            .forEach { cloud.save(it) }
    }
}
