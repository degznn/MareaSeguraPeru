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
}
