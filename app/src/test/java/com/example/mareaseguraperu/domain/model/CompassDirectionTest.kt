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
}
