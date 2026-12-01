package com.example.mareaseguraperu.data.local

import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForecastCacheCodecTest {
    @Test
    fun `el pronostico sobrevive a la ida y vuelta por JSON`() {
        val forecast = forecast()

        val decoded = ForecastCacheCodec.decode(ForecastCacheCodec.encode(forecast))

        assertEquals(forecast, decoded)
    }

    @Test
    fun `un JSON dañado no rompe la lectura`() {
        assertNull(ForecastCacheCodec.decode("{no es json"))
    }

    private fun forecast() = MarineForecast(
        zone = CoastalZones.ilo,
        current = MarineConditions(
            zone = CoastalZones.ilo,
            observedAt = "2026-12-01T10:00",
            waveHeightMeters = 1.2,
            waveDirectionDegrees = 210,
            wavePeriodSeconds = 11.0,
            windSpeedKmh = 14.0,
            windDirectionDegrees = 190,
        ),
        hourly = listOf(
            MarineForecastPoint(
                time = "2026-12-01T10:00",
                waveHeightMeters = 1.2,
                waveDirectionDegrees = 210,
                wavePeriodSeconds = 11.0,
                windSpeedKmh = 14.0,
                windGustKmh = 20.0,
                windDirectionDegrees = 190,
                seaLevelMeters = null,
            ),
        ),
    )
}
