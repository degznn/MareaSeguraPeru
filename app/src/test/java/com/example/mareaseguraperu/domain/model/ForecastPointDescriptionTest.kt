package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ForecastPointDescriptionTest {
    @Test
    fun `describe la hora con palabras completas`() {
        val point = MarineForecastPoint(
            time = "2026-12-01T15:00",
            waveHeightMeters = 1.46,
            waveDirectionDegrees = 225,
            wavePeriodSeconds = 10.4,
            windSpeedKmh = 15.9,
            windGustKmh = 32.8,
            windDirectionDegrees = 180,
            seaLevelMeters = 0.5,
        )

        assertEquals(
            "Mar 1/12, 15 horas. Viento de 16 kilómetros por hora del sur, ráfagas de 33. " +
                "Ola de 1.5 metros del suroeste, período de 10 segundos.",
            ForecastPointDescription.describe(point),
        )
    }

    @Test
    fun `usa las unidades elegidas con palabras`() {
        val point = MarineForecastPoint(
            time = "2026-12-01T06:00",
            waveHeightMeters = 1.5,
            waveDirectionDegrees = 180,
            wavePeriodSeconds = 9.0,
            windSpeedKmh = 18.52,
            windGustKmh = 37.04,
            windDirectionDegrees = 0,
            seaLevelMeters = null,
        )

        val text = ForecastPointDescription.describe(point, WindUnit.KNOTS, WaveUnit.FEET)

        assertEquals(
            "Mar 1/12, 6 horas. Viento de 10 nudos del norte, ráfagas de 20. " +
                "Ola de 4.9 pies del sur, período de 9 segundos.",
            text,
        )
    }
}
