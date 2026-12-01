package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class AlertMessageTest {
    private val hits = listOf(
        AlertHit(time = "2026-12-01T14:00", waveMeters = 1.6, windKmh = null),
        AlertHit(time = "2026-12-01T15:00", waveMeters = 1.8, windKmh = 26.0),
    )

    @Test
    fun `resume desde cuando y cuanto se supera el umbral`() {
        assertEquals(
            "Tu umbral se supera desde las 14:00 (Mar 1/12) durante 2 horas: ola de hasta 1.8 m y " +
                "viento de hasta 26.0 km/h. Aviso personal y referencial: revisa los avisos oficiales de DICAPI.",
            AlertMessage.summary(hits),
        )
    }

    @Test
    fun `usa las unidades elegidas`() {
        val text = AlertMessage.summary(hits, WindUnit.KNOTS, WaveUnit.FEET)!!

        assertFalse(text.contains("km/h"))
        assertFalse(text.contains(" m "))
    }

    @Test
    fun `sin horas que superen no hay aviso`() {
        assertNull(AlertMessage.summary(emptyList()))
    }
}
