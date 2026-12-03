package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BeachGuideTest {
    @Test
    fun `mar bajo se lee como tranquilo con olas pequenas y viento suave`() {
        val calm = conditions(waveHeight = 0.5, period = 8.0, wind = 8.0)

        assertEquals(BeachGuide.Mood.CALM, BeachGuide.mood(calm))
        assertEquals("Pequeñas", BeachGuide.waveWord(calm.waveHeightMeters))
        assertEquals("Suave", BeachGuide.windWord(calm.windSpeedKmh))
    }

    @Test
    fun `mar alto se lee como bravo`() {
        assertEquals(BeachGuide.Mood.WILD, BeachGuide.mood(conditions(waveHeight = 2.4, period = 10.0, wind = 10.0)))
        assertEquals("Grandes", BeachGuide.waveWord(2.4))
        assertEquals("Fuerte", BeachGuide.windWord(30.0))
    }

    @Test
    fun `consejos del dia van primero y son maximo cuatro`() {
        val tips = BeachGuide.tips(conditions(waveHeight = 1.5, period = 13.0, wind = 20.0))

        assertEquals(4, tips.size)
        assertEquals(BeachGuide.Tip.STAY_SHORE, tips.first())
        assertTrue(BeachGuide.Tip.NO_FLOATS in tips)
    }

    @Test
    fun `nunca afirma que el mar sea seguro o apto`() {
        val texts = BeachGuide.Mood.entries.flatMap { listOf(it.title, it.line) } + BeachGuide.Tip.entries.map { it.text }

        texts.forEach { text ->
            assertFalse(text.contains("seguro", ignoreCase = true))
            assertFalse(text.contains("apto", ignoreCase = true))
        }
    }

    private fun conditions(waveHeight: Double, period: Double, wind: Double) = MarineConditions(
        zone = CoastalZones.callao,
        observedAt = "2026-11-30T10:00",
        waveHeightMeters = waveHeight,
        wavePeriodSeconds = period,
        waveDirectionDegrees = 200,
        windSpeedKmh = wind,
        windDirectionDegrees = 180,
    )
}
