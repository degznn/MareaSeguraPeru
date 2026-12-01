package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class OfflineNoticeTest {
    @Test
    fun `muestra la hora local en que se guardaron los datos`() {
        // 2026-12-01 15:30 UTC = 10:30 en Lima (UTC-5)
        val message = OfflineNotice.message(1_796_139_000_000L, TimeZone.getTimeZone("America/Lima"))

        assertTrue(message, message.startsWith("Datos guardados de las 10:30 (sin conexión)"))
    }
}
