package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CoastalZonesOrderTest {
    @Test
    fun `los puertos van del mas cercano al mas lejano de Arequipa`() {
        val ids = CoastalZones.available.map { it.id }

        assertEquals(setOf("mollendo", "matarani"), ids.take(2).toSet())
        assertEquals("zorritos", ids.last())
        assertEquals(ids.size, ids.toSet().size)
        val distances = CoastalZones.available.map {
            CoastalZones.distanceKm(CoastalZones.ORIGIN_LATITUDE, CoastalZones.ORIGIN_LONGITUDE, it.latitude, it.longitude)
        }
        assertEquals(distances.sorted(), distances)
    }
}
