package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoastMapTest {
    private val width = 720f
    private val height = 1000f

    @Test
    fun `los ocho puertos caen dentro del mapa`() {
        assertEquals(8, CoastalZones.available.size)
        CoastalZones.available.forEach { zone ->
            val point = CoastMap.project(zone, width, height)
            assertTrue(zone.name, point.x in 0f..width && point.y in 0f..height)
        }
    }

    @Test
    fun `el norte queda arriba y el oeste a la izquierda`() {
        val paita = CoastMap.project(CoastalZones.paita, width, height)
        val ilo = CoastMap.project(CoastalZones.ilo, width, height)

        assertTrue(paita.y < ilo.y)
        assertTrue(paita.x < ilo.x)
    }

    @Test
    fun `tocar cerca de un puerto lo selecciona`() {
        val callao = CoastMap.project(CoastalZones.callao, width, height)

        val zone = CoastMap.zoneAt(MapPoint(callao.x + 10f, callao.y - 8f), width, height, maxDistance = 40f)

        assertEquals(CoastalZones.callao, zone)
    }

    @Test
    fun `tocar lejos de los puertos no selecciona nada`() {
        assertNull(CoastMap.zoneAt(MapPoint(width - 5f, 5f), width, height, maxDistance = 40f))
    }

    @Test
    fun `la costa va de norte a sur`() {
        val latitudes = CoastMap.coastline.map { it.latitude }
        assertEquals(latitudes.sortedDescending(), latitudes)
    }

    @Test
    fun `Mollendo y Matarani quedan separados y se pueden tocar por separado`() {
        val gap = 40f
        val positions = CoastMap.markerPositions(width, height, gap)
        val mollendo = positions.getValue(CoastalZones.mollendo)
        val matarani = positions.getValue(CoastalZones.matarani)

        assertTrue(kotlin.math.hypot(mollendo.x - matarani.x, mollendo.y - matarani.y) >= gap)
        assertEquals(CoastalZones.mollendo, CoastMap.zoneAt(mollendo, width, height, maxDistance = gap))
        assertEquals(CoastalZones.matarani, CoastMap.zoneAt(matarani, width, height, maxDistance = gap))
    }

    @Test
    fun `todos los marcadores separados siguen dentro del mapa`() {
        // Proporción real del mapa en el teléfono y radio de toque de 32 dp a 2.6x.
        val mapHeight = width / CoastMap.aspectRatio
        CoastMap.markerPositions(width, mapHeight, minGap = 84f).forEach { (zone, point) ->
            assertTrue(zone.name, point.x in 0f..width && point.y in 0f..mapHeight)
        }
    }
}
