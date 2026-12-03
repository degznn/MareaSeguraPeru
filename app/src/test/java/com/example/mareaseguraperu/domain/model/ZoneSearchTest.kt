package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoneSearchTest {
    @Test
    fun `una busqueda vacia devuelve todos los puertos`() {
        assertEquals(CoastalZones.available, ZoneSearch.filter("  "))
    }

    @Test
    fun `busca por nombre sin importar mayusculas`() {
        assertEquals(listOf("callao"), ZoneSearch.filter("CALL").map { it.id })
    }

    @Test
    fun `busca por region`() {
        assertEquals(setOf("mollendo", "matarani", "quilca", "camana", "atico", "chala"), ZoneSearch.filter("arequipa").map { it.id }.toSet())
    }

    @Test
    fun `ignora las tildes`() {
        val zones = listOf(CoastalZones.ilo.copy(id = "tambo", name = "Puerto Tambó"))

        assertEquals(listOf("tambo"), ZoneSearch.filter("tambo", zones).map { it.id })
        assertEquals(listOf("tambo"), ZoneSearch.filter("TAMBÓ", zones).map { it.id })
    }

    @Test
    fun `sin coincidencias devuelve una lista vacia`() {
        assertTrue(ZoneSearch.filter("lima norte").isEmpty())
    }
}
