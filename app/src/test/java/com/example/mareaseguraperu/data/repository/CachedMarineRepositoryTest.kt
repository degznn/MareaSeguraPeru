package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.local.CachedForecastDao
import com.example.mareaseguraperu.data.local.CachedForecastEntity
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.repository.MarineRepository
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class CachedMarineRepositoryTest {
    private val dao = FakeDao()
    private val remote = FakeRemote()
    private val repository = CachedMarineRepository(remote, dao, now = { 1_000L })

    @Test
    fun `con red devuelve el pronostico nuevo y lo guarda`() = runBlocking {
        val forecast = repository.getForecast(CoastalZones.callao)

        assertNull(forecast.cachedAt)
        assertEquals(1_000L, dao.rows["callao"]?.savedAt)
    }

    @Test
    fun `sin red devuelve el ultimo guardado con su hora`() = runBlocking {
        repository.getForecast(CoastalZones.callao)
        remote.failing = true

        val forecast = repository.getForecast(CoastalZones.callao)

        assertEquals(1_000L, forecast.cachedAt)
        assertEquals("callao", forecast.zone.id)
    }

    @Test
    fun `sin red y sin caché propaga el error`() = runBlocking {
        remote.failing = true

        try {
            repository.getForecast(CoastalZones.paita)
            fail("Se esperaba el error de red")
        } catch (error: IOException) {
            assertEquals("Sin red", error.message)
        }
    }

    private class FakeRemote : MarineRepository {
        var failing = false

        override suspend fun getForecast(zone: CoastalZone): MarineForecast {
            if (failing) throw IOException("Sin red")
            return MarineForecast(
                zone = zone,
                current = MarineConditions(
                    zone = zone,
                    observedAt = "2026-12-01T10:00",
                    waveHeightMeters = 1.0,
                    waveDirectionDegrees = 200,
                    wavePeriodSeconds = 10.0,
                    windSpeedKmh = 12.0,
                    windDirectionDegrees = 180,
                ),
                hourly = emptyList(),
            )
        }
    }

    private class FakeDao : CachedForecastDao {
        val rows = mutableMapOf<String, CachedForecastEntity>()

        override suspend fun findByZone(zoneId: String): CachedForecastEntity? = rows[zoneId]

        override suspend fun upsert(forecast: CachedForecastEntity) {
            rows[forecast.zoneId] = forecast
        }
    }

    @Test
    fun `una caché dañada no oculta el error de red`() = runBlocking {
        dao.rows["callao"] = CachedForecastEntity("callao", "{dañado", 500L)
        remote.failing = true

        try {
            repository.getForecast(CoastalZones.callao)
            fail("Se esperaba el error de red")
        } catch (error: IOException) {
            assertEquals("Sin red", error.message)
        }
    }

    @Test
    fun `si la red no responde a tiempo usa la cache`() = runTest {
        val slowRemote = object : MarineRepository {
            override suspend fun getForecast(zone: CoastalZone): MarineForecast {
                delay(60_000)
                error("No debería llegar aquí")
            }
        }
        dao.rows["callao"] = CachedForecastEntity(
            "callao",
            com.example.mareaseguraperu.data.local.ForecastCacheCodec.encode(FakeRemote().getForecast(CoastalZones.callao)),
            700L,
        )
        val repository = CachedMarineRepository(slowRemote, dao, now = { 1_000L }, timeoutMillis = 25_000L)

        val forecast = repository.getForecast(CoastalZones.callao)

        assertEquals(700L, forecast.cachedAt)
    }
}
