package com.example.mareaseguraperu.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Texto que avisa que el pronóstico viene de la caché y de qué hora es.
 */
object OfflineNotice {
    fun message(savedAtMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val format = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        return "Datos guardados de las ${format.format(Date(savedAtMillis))} (sin conexión). " +
            "Pueden no reflejar las condiciones actuales."
    }
}
