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
}
