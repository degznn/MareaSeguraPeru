package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutInfoTest {
    @Test
    fun `muestra nombre y codigo de version`() {
        assertEquals("Versión 1.0 (compilación 1)", AboutInfo.versionLabel("1.0", 1))
    }

    @Test
    fun `lista las fuentes de datos usadas por la app`() {
        assertTrue(AboutInfo.sources.any { it.startsWith("Open-Meteo Marine") })
        assertTrue(AboutInfo.sources.any { it.startsWith("DIHIDRONAV") })
    }

    @Test
    fun `acredita a cada fotografo de Unsplash`() {
        val authors = listOf("Ivan Bandura", "Alex Voulgaris", "Aarom Ore", "Mauricio Artieda", "Silas Baisch")

        authors.forEach { author ->
            assertTrue(author, AboutInfo.photoCredits.any { it.contains(author) && it.contains("Unsplash") })
        }
    }
}
