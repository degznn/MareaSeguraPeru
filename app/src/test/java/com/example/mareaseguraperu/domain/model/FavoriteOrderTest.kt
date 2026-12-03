package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteOrderTest {
    private val zones = listOf(CoastalZones.ilo, CoastalZones.paita, CoastalZones.callao)

    @Test
    fun `de norte a sur sigue la costa`() {
        assertEquals(listOf("paita", "callao", "ilo"), FavoriteOrder.NORTH_TO_SOUTH.sort(zones).map { it.id })
    }

    @Test
    fun `alfabetico ordena por nombre`() {
        assertEquals(listOf("callao", "ilo", "paita"), FavoriteOrder.ALPHABETICAL.sort(zones).map { it.id })
    }

    @Test
    fun `mas calmado pone primero el mar tranquilo y al final los puertos sin datos`() {
        fun c(zone: CoastalZone, wave: Double, wind: Double) = MarineConditions(
            zone = zone, observedAt = "2026-12-03T09:00", waveHeightMeters = wave, waveDirectionDegrees = 200,
            wavePeriodSeconds = 10.0, windSpeedKmh = wind, windDirectionDegrees = 180,
        )
        val conditions = mapOf("ilo" to c(CoastalZones.ilo, 2.3, 10.0), "paita" to c(CoastalZones.paita, 0.8, 12.0))
        val all = zones + CoastalZones.mollendo
        assertEquals(listOf("paita", "ilo", "callao", "mollendo").take(2), FavoriteOrder.CALMEST.sort(all, conditions).map { it.id }.take(2))
        assertEquals(setOf("callao", "mollendo"), FavoriteOrder.CALMEST.sort(all, conditions).map { it.id }.drop(2).toSet())
    }
}
