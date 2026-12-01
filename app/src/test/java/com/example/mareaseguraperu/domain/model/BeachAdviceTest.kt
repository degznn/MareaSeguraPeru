package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BeachAdviceTest {
    @Test
    fun `condiciones bajas solo muestran recordatorios generales`() {
        val advice = BeachAdvice.forConditions(conditions(waveHeight = 0.5, period = 8.0, wind = 8.0))

        assertEquals(2, advice.size)
        assertTrue(advice.any { it.contains("salvavidas") })
        assertTrue(advice.any { it.contains("avisos oficiales") })
    }

    @Test
    fun `oleaje periodo largo y viento agregan advertencias`() {
        val advice = BeachAdvice.forConditions(conditions(waveHeight = 1.5, period = 13.0, wind = 20.0))

        assertEquals(5, advice.size)
        assertTrue(advice.first().contains("1.5 m"))
    }

    @Test
    fun `nunca afirma que el mar sea seguro o apto`() {
        val advice = BeachAdvice.forConditions(conditions(waveHeight = 0.3, period = 6.0, wind = 5.0)) +
            BeachAdvice.forConditions(conditions(waveHeight = 2.5, period = 14.0, wind = 30.0))

        advice.forEach { message ->
            assertFalse(message.contains("seguro", ignoreCase = true))
            assertFalse(message.contains("apto", ignoreCase = true))
        }
    }

    private fun conditions(waveHeight: Double, period: Double, wind: Double) = MarineConditions(
        zone = CoastalZones.callao,
        observedAt = "2026-11-30T10:00",
        waveHeightMeters = waveHeight,
        waveDirectionDegrees = 200,
        wavePeriodSeconds = period,
        windSpeedKmh = wind,
        windDirectionDegrees = 180,
    )

    @Test
    fun `cada umbral exacto agrega solo su advertencia`() {
        val waveOnly = BeachAdvice.forConditions(conditions(waveHeight = 1.0, period = 8.0, wind = 8.0))
        val periodOnly = BeachAdvice.forConditions(conditions(waveHeight = 0.5, period = 12.0, wind = 8.0))
        val windOnly = BeachAdvice.forConditions(conditions(waveHeight = 0.5, period = 8.0, wind = 15.0))

        assertEquals(3, waveOnly.size)
        assertTrue(waveOnly.first().startsWith("Oleaje de 1.0 m"))
        assertEquals(3, periodOnly.size)
        assertTrue(periodOnly.first().startsWith("Período de ola de 12.0 s"))
        assertEquals(3, windOnly.size)
        assertTrue(windOnly.first().startsWith("Viento de 15.0 km/h"))
    }

    @Test
    fun `los recordatorios oficiales van siempre al final`() {
        val advice = BeachAdvice.forConditions(conditions(waveHeight = 2.5, period = 14.0, wind = 30.0))

        assertTrue(advice[advice.size - 2].contains("salvavidas"))
        assertTrue(advice.last().contains("DIHIDRONAV"))
    }
}
