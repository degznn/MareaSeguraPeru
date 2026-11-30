package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TideExtremesTest {
    @Test
    fun `detecta pleamar y bajamar en la serie horaria`() {
        val levels = listOf(0.0, 0.4, 0.7, 0.5, 0.1, -0.3, -0.5, -0.2, 0.2)

        val events = TideExtremes.find(points(levels))

        assertEquals(2, events.size)
        assertEquals(TideType.HIGH, events[0].type)
        assertEquals("2026-11-30T02:00", events[0].time)
        assertEquals(0.7, events[0].heightMeters, 0.001)
        assertEquals(TideType.LOW, events[1].type)
        assertEquals("2026-11-30T06:00", events[1].time)
    }

    @Test
    fun `ignora horas sin dato y series cortas`() {
        assertTrue(TideExtremes.find(points(listOf(0.1, 0.3))).isEmpty())
        assertTrue(TideExtremes.find(points(listOf(null, null, null, null))).isEmpty())
    }

    private fun points(levels: List<Double?>) = levels.mapIndexed { hour, level ->
        MarineForecastPoint(
            time = "2026-11-30T%02d:00".format(hour),
            waveHeightMeters = 1.0,
            waveDirectionDegrees = 200,
            wavePeriodSeconds = 10.0,
            windSpeedKmh = 10.0,
            windGustKmh = 15.0,
            windDirectionDegrees = 180,
            seaLevelMeters = level,
        )
    }
}
