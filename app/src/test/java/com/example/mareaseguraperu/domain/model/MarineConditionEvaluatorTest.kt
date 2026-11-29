package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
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
}
