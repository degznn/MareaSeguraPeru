package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CompassDirectionTest {
    @Test
    fun `convierte grados principales en rumbos cardinales`() {
        assertEquals("N", CompassDirection.fromDegrees(0))
        assertEquals("E", CompassDirection.fromDegrees(90))
        assertEquals("S", CompassDirection.fromDegrees(180))
        assertEquals("O", CompassDirection.fromDegrees(270))
    }

    @Test
    fun `redondea al rumbo mas cercano y normaliza valores fuera de rango`() {
        assertEquals("N", CompassDirection.fromDegrees(350))
        assertEquals("NE", CompassDirection.fromDegrees(30))
        assertEquals("SO", CompassDirection.fromDegrees(225))
        assertEquals("NO", CompassDirection.fromDegrees(-45))
        assertEquals("E", CompassDirection.fromDegrees(450))
    }

    @Test
    fun `los bordes de cada sector van al rumbo correcto`() {
        assertEquals("N", CompassDirection.fromDegrees(22))
        assertEquals("NE", CompassDirection.fromDegrees(23))
        assertEquals("NO", CompassDirection.fromDegrees(337))
        assertEquals("N", CompassDirection.fromDegrees(338))
    }

    @Test
    fun `valores de varias vueltas se normalizan`() {
        assertEquals("N", CompassDirection.fromDegrees(720))
        assertEquals("S", CompassDirection.fromDegrees(-540))
    }

    @Test
    fun `el nombre completo coincide con la abreviatura`() {
        assertEquals("sur", CompassDirection.fullName(180))
        assertEquals("suroeste", CompassDirection.fullName(225))
        assertEquals("norte", CompassDirection.fullName(355))
    }
}
