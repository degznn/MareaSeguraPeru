package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastShareTextTest {
    private val point = MarineForecastPoint(
        time = "2026-12-01T09:00",
        waveHeightMeters = 1.5,
        waveDirectionDegrees = 225,
        wavePeriodSeconds = 10.0,
        windSpeedKmh = 18.52,
        windGustKmh = 27.78,
        windDirectionDegrees = 180,
        seaLevelMeters = null,
    )

    private val forecast = MarineForecast(
        zone = CoastalZones.pisco,
        current = MarineConditions(
            zone = CoastalZones.pisco,
            observedAt = "2026-12-01T09:00",
            waveHeightMeters = 1.5,
            waveDirectionDegrees = 225,
            wavePeriodSeconds = 10.0,
            windSpeedKmh = 18.52,
            windDirectionDegrees = 180,
        ),
        hourly = (9..14).map { hour -> point.copy(time = "2026-12-01T%02d:00".format(hour)) },
    )

    @Test
    fun `incluye puerto nivel valores actuales y aviso oficial`() {
        val text = ForecastShareText.build(forecast)

        assertTrue(text.startsWith("🌊 Pisco, Ica — Mar 1/12 a las 09:00"))
        assertTrue(text.contains("Nivel referencial: Requiere precaución"))
        assertTrue(text.contains("Ola 1.5 m del SO, viento 18.5 km/h del S"))
        assertTrue(text.endsWith("Revisa los avisos oficiales de DICAPI y DIHIDRONAV."))
        assertFalse(text.contains("seguro", ignoreCase = true))
    }

    @Test
    fun `lista las proximas horas cada tres horas con las unidades elegidas`() {
        val text = ForecastShareText.build(forecast, AppSettings(windUnit = WindUnit.KNOTS, waveUnit = WaveUnit.FEET))

        val hourLines = text.lines().filter { it.matches(Regex("""[0-9]{2}:[0-9]{2}: .*""")) }
        assertEquals(listOf("09:00", "12:00"), hourLines.map { it.take(5) })
        assertTrue(hourLines.first().contains("viento 10.0 kn (ráfagas 15.0 kn)"))
    }
}
