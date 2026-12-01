package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.local.CachedForecastDao
import com.example.mareaseguraperu.data.local.CachedForecastEntity
import com.example.mareaseguraperu.data.local.ForecastCacheCodec
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.repository.MarineRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Guarda cada pronóstico descargado y, si la red falla, devuelve el último guardado de ese puerto.
 */
class CachedMarineRepository(
    private val remote: MarineRepository,
    private val dao: CachedForecastDao,
    private val now: () -> Long = System::currentTimeMillis,
) : MarineRepository {

    override suspend fun getForecast(zone: CoastalZone): MarineForecast {
        return try {
            remote.getForecast(zone).also { forecast ->
                dao.upsert(CachedForecastEntity(zone.id, ForecastCacheCodec.encode(forecast), now()))
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val cached = dao.findByZone(zone.id) ?: throw error
            ForecastCacheCodec.decode(cached.json)?.copy(cachedAt = cached.savedAt) ?: throw error
        }
    }
}
