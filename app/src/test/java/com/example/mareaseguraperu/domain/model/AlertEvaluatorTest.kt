package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEvaluatorTest {
    private fun point(hour: Int, wave: Double, wind: Double) = MarineForecastPoint(
        time = "2026-12-01T%02d:00".format(hour),
        waveHeightMeters = wave,
        waveDirectionDegrees = 200,
        wavePeriodSeconds = 10.0,
        windSpeedKmh = wind,
        windGustKmh = wind + 5,
        windDirectionDegrees = 180,
        seaLevelMeters = null,
    )

    private val forecast = MarineForecast(
        zone = CoastalZones.callao,
        current = MarineConditions(
            zone = CoastalZones.callao,
            observedAt = "2026-12-01T00:00",
            waveHeightMeters = 1.0,
            waveDirectionDegrees = 200,
            wavePeriodSeconds = 10.0,
            windSpeedKmh = 10.0,
            windDirectionDegrees = 180,
        ),
        hourly = listOf(point(0, 1.0, 10.0), point(1, 1.6, 12.0), point(2, 1.2, 22.0), point(3, 1.5, 20.0)),
    )

    @Test
    fun `detecta las horas que superan la ola o el viento`() {
        val hits = AlertEvaluator.check(PortAlert("callao", maxWaveMeters = 1.5, maxWindKmh = 20.0), forecast)

        assertEquals(listOf("2026-12-01T01:00", "2026-12-01T02:00"), hits.map { it.time })
        assertEquals(1.6, hits[0].waveMeters!!, 0.001)
        assertNull(hits[0].windKmh)
        assertEquals(22.0, hits[1].windKmh!!, 0.001)
    }

    @Test
    fun `igual al umbral no avisa`() {
        val hits = AlertEvaluator.check(PortAlert("callao", maxWaveMeters = 1.6, maxWindKmh = 22.0), forecast)

        assertTrue(hits.isEmpty())
    }

    @Test
    fun `sin umbrales o de otro puerto no avisa`() {
        assertTrue(AlertEvaluator.check(PortAlert("callao"), forecast).isEmpty())
        assertTrue(AlertEvaluator.check(PortAlert("ilo", maxWaveMeters = 0.1), forecast).isEmpty())
    }
}
