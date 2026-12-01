package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ForecastTimeTest {
    @Test
    fun `genera etiqueta de dia en espanol`() {
        assertEquals("Lun 30/11", ForecastTime.dayLabel("2026-11-30T05:00"))
        assertEquals("Dom 6/12", ForecastTime.dayLabel("2026-12-06T00:00"))
    }

    @Test
    fun `extrae fecha y hora`() {
        assertEquals("2026-11-30", ForecastTime.date("2026-11-30T15:00"))
        assertEquals(15, ForecastTime.hour("2026-11-30T15:00"))
        assertEquals("15:00", ForecastTime.hourMinute("2026-11-30T15:00"))
    }

    @Test
    fun `cambio de año y dia bisiesto`() {
        assertEquals("Jue 31/12", ForecastTime.dayLabel("2026-12-31T23:00"))
        assertEquals("Vie 1/1", ForecastTime.dayLabel("2027-01-01T00:00"))
        assertEquals("Mar 29/2", ForecastTime.dayLabel("2028-02-29T12:00"))
    }

    @Test
    fun `medianoche se lee como hora cero`() {
        assertEquals(0, ForecastTime.hour("2026-12-01T00:00"))
        assertEquals("00:00", ForecastTime.hourMinute("2026-12-01T00:00"))
    }

    @Test
    fun `fecha legible para la hora de actualizacion`() {
        assertEquals("Mar 1/12 a las 13:45", ForecastTime.readable("2026-12-01T13:45"))
        assertEquals("sin dato", ForecastTime.readable("sin dato"))
    }
}
