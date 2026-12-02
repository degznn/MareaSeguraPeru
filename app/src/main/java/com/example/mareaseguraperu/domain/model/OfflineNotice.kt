package com.example.mareaseguraperu.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Texto que avisa que el pronóstico viene de la caché y de qué hora es.
 */
object OfflineNotice {
    fun message(savedAtMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String =
        "Datos guardados de las ${time(savedAtMillis, timeZone)} (sin conexión). " +
            "Pueden no reflejar las condiciones actuales."

    /** Versión de una línea para el aviso; [message] queda en el detalle. */
    fun short(savedAtMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String =
        "Sin conexión · datos de las ${time(savedAtMillis, timeZone)}"

    private fun time(savedAtMillis: Long, timeZone: TimeZone): String =
        SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }.format(Date(savedAtMillis))
}
