package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.local.CachedForecastDao
import com.example.mareaseguraperu.data.local.CachedForecastEntity
import com.example.mareaseguraperu.data.local.ForecastCacheCodec
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.repository.MarineRepository
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Guarda cada pronóstico descargado y, si la red falla, devuelve el último guardado de ese puerto.
 */
class CachedMarineRepository(
    private val remote: MarineRepository,
    private val dao: CachedForecastDao,
    private val now: () -> Long = System::currentTimeMillis,
    private val timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
) : MarineRepository {

    override suspend fun getForecast(zone: CoastalZone): MarineForecast {
        return try {
            // Límite propio: si el DNS del teléfono no responde, OkHttp puede quedarse esperando sin fin.
            val fresh = withTimeoutOrNull(timeoutMillis) { remote.getForecast(zone) }
                ?: throw IOException("La consulta del pronóstico tardó demasiado")
            fresh.also { forecast ->
                dao.upsert(CachedForecastEntity(zone.id, ForecastCacheCodec.encode(forecast), now()))
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val cached = dao.findByZone(zone.id) ?: throw error
            ForecastCacheCodec.decode(cached.json)?.copy(cachedAt = cached.savedAt) ?: throw error
        }
    }

    private companion object {
        const val DEFAULT_TIMEOUT_MS = 25_000L
    }
}
