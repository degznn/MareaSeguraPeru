package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FishingWindowPromptTest {
    private val point = MarineForecastPoint(
        time = "2026-12-01T00:00",
        waveHeightMeters = 1.2,
        waveDirectionDegrees = 200,
        wavePeriodSeconds = 10.0,
        windSpeedKmh = 12.0,
        windGustKmh = 18.0,
        windDirectionDegrees = 180,
        seaLevelMeters = 0.1,
    )

    private val forecast = MarineForecast(
        zone = CoastalZones.paita,
        current = MarineConditions(
            zone = CoastalZones.paita,
            observedAt = "2026-12-01T00:00",
            waveHeightMeters = 1.2,
            waveDirectionDegrees = 200,
            wavePeriodSeconds = 10.0,
            windSpeedKmh = 12.0,
            windDirectionDegrees = 180,
        ),
        hourly = (0..7).map { hour -> point.copy(time = "2026-12-01T%02d:00".format(hour)) },
    )

    @Test
    fun `incluye solo las filas cada tres horas con dia y valores`() {
        val prompt = FishingWindowPrompt.build(forecast)

        val rows = prompt.lines().filter { it.startsWith("Mar 1/12 |") }
        assertEquals(listOf("00:00", "03:00", "06:00"), rows.map { it.split(" | ")[1] })
        assertTrue(rows.first().endsWith("12.0 | 18.0 | 1.2 | 10.0"))
    }

    @Test
    fun `pide no afirmar seguridad y recordar fuentes oficiales`() {
        val prompt = FishingWindowPrompt.build(forecast)

        assertTrue(prompt.contains("Paita"))
        assertTrue(prompt.contains("No afirmes que alguna franja es segura"))
        assertTrue(prompt.contains("DICAPI"))
    }
}
