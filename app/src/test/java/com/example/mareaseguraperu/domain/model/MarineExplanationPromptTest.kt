package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertTrue
import org.junit.Test

class MarineExplanationPromptTest {
    @Test
    fun `incluye datos reales del puerto y la audiencia de pesca`() {
        val prompt = MarineExplanationPrompt.build(forecast(), UserAudience.FISHER)

        assertTrue(prompt.contains("Mollendo"))
        assertTrue(prompt.contains("Oleaje: 1.5 m"))
        assertTrue(prompt.contains("pescador"))
        assertTrue(prompt.contains("Pleamar"))
    }

    @Test
    fun `pide no afirmar seguridad y recordar fuentes oficiales`() {
        val prompt = MarineExplanationPrompt.build(forecast(), UserAudience.BEACH_VISITOR)

        assertTrue(prompt.contains("playa"))
        assertTrue(prompt.contains("No afirmes que el mar es seguro"))
        assertTrue(prompt.contains("DICAPI"))
    }

    private fun forecast(): MarineForecast {
        val levels = listOf(0.1, 0.4, 0.7, 0.5, 0.2)
        val hourly = levels.mapIndexed { hour, level ->
            MarineForecastPoint(
                time = "2026-11-30T%02d:00".format(hour),
                waveHeightMeters = 1.5,
                waveDirectionDegrees = 200,
                wavePeriodSeconds = 10.0,
                windSpeedKmh = 12.0,
                windGustKmh = 18.0,
                windDirectionDegrees = 180,
                seaLevelMeters = level,
            )
        }
        return MarineForecast(
            zone = CoastalZones.mollendo,
            current = MarineConditions(
                zone = CoastalZones.mollendo,
                observedAt = "2026-11-30T00:00",
                waveHeightMeters = 1.5,
                waveDirectionDegrees = 200,
                wavePeriodSeconds = 10.0,
                windSpeedKmh = 12.0,
                windDirectionDegrees = 180,
            ),
            hourly = hourly,
        )
    }
}
