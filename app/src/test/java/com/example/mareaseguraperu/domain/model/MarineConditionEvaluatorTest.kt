package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarineConditionEvaluatorTest {
    @Test
    fun `clasifica oleaje alto como condiciones exigentes`() {
        val assessment = MarineConditionEvaluator.evaluate(
            conditions(waveHeightMeters = 2.2, windSpeedKmh = 9.0),
        )

        assertEquals(MarineConditionLevel.HIGH, assessment.level)
        assertTrue(assessment.reasons.any { it.contains("Oleaje") })
    }

    @Test
    fun `clasifica valores bajos sin recomendacion de seguridad`() {
        val assessment = MarineConditionEvaluator.evaluate(
            conditions(waveHeightMeters = 0.4, windSpeedKmh = 8.0),
        )

        assertEquals(MarineConditionLevel.LOW, assessment.level)
        assertTrue(assessment.disclaimer.contains("referencial"))
    }

    private fun conditions(
        waveHeightMeters: Double,
        windSpeedKmh: Double,
    ) = MarineConditions(
        zone = CoastalZones.matarani,
        observedAt = "2026-11-28T10:00",
        waveHeightMeters = waveHeightMeters,
        waveDirectionDegrees = 180,
        wavePeriodSeconds = 8.0,
        windSpeedKmh = windSpeedKmh,
        windDirectionDegrees = 90,
    )

    @Test
    fun `los umbrales exactos ya cuentan para el nivel`() {
        assertEquals(
            MarineConditionLevel.MODERATE,
            MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 1.0, windSpeedKmh = 0.0)).level,
        )
        assertEquals(
            MarineConditionLevel.HIGH,
            MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 0.0, windSpeedKmh = 25.0)).level,
        )
    }

    @Test
    fun `justo bajo los umbrales sigue en nivel bajo sin motivos`() {
        val assessment = MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 0.99, windSpeedKmh = 14.9))

        assertEquals(MarineConditionLevel.LOW, assessment.level)
        assertTrue(assessment.reasons.isEmpty())
    }

    @Test
    fun `viento alto con oleaje moderado da nivel exigente con ambos motivos`() {
        val assessment = MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 1.4, windSpeedKmh = 30.0))

        assertEquals(MarineConditionLevel.HIGH, assessment.level)
        assertEquals(2, assessment.reasons.size)
    }

    @Test
    fun `ningun texto afirma que el mar sea seguro o apto`() {
        val texts = MarineConditionLevel.entries.flatMap { listOf(it.title, it.summary, it.shortSummary) } +
            MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 0.2, windSpeedKmh = 3.0)).disclaimer

        texts.forEach { text ->
            assertFalse(text, text.contains("seguro", ignoreCase = true))
            assertFalse(text, text.contains("apto", ignoreCase = true))
        }
    }

    @Test
    fun `el titular usa los motivos o la frase corta del nivel`() {
        val moderate = MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 1.5, windSpeedKmh = 18.0))
        val low = MarineConditionEvaluator.evaluate(conditions(waveHeightMeters = 0.4, windSpeedKmh = 8.0))

        assertEquals("Oleaje moderado de 1.5 m · Viento moderado de 18.0 km/h", moderate.headline)
        assertEquals(MarineConditionLevel.LOW.shortSummary, low.headline)
    }
}
