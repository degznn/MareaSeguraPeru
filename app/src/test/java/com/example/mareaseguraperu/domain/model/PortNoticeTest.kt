package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class PortNoticeTest {
    private fun notice(id: String, at: Long?) =
        PortNotice(id = id, zoneId = "ilo", title = id, body = "", source = "DICAPI", publishedAtMillis = at, isTest = false)

    @Test
    fun `ordena los avisos del mas reciente al mas antiguo`() {
        val sorted = PortNotice.newestFirst(listOf(notice("viejo", 1L), notice("sin-fecha", null), notice("nuevo", 9L)))

        assertEquals(listOf("nuevo", "viejo", "sin-fecha"), sorted.map { it.id })
    }

    @Test
    fun `muestra la fecha con hora local`() {
        // 2026-12-01 15:30 UTC = 10:30 en Lima.
        assertEquals("01/12/2026 10:30", notice("a", 1_796_139_000_000L).publishedLabel(TimeZone.getTimeZone("America/Lima")))
    }

    @Test
    fun `los avisos de prueba lo dicen en el titulo, la fuente y la marca`() {
        TestPortNotices.all(nowMillis = 0L).forEach {
            assertTrue(it.isTest)
            assertTrue(it.title.startsWith("Aviso de prueba"))
            assertTrue(it.source.contains("prueba"))
        }
    }
}
