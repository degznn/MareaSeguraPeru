package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.CoastalZone

/**
 * Copia de los puertos favoritos en un servicio cloud.
 */
interface CloudFavoritesDataSource {
    suspend fun save(zone: CoastalZone)
    suspend fun delete(zoneId: String)
    suspend fun fetchIds(): Set<String>
}
