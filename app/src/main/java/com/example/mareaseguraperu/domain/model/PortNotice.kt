package com.example.mareaseguraperu.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Aviso publicado para un puerto (colección "avisos" de Firestore). Los avisos de prueba se marcan
 * siempre como tales para no confundirlos con los comunicados oficiales de DICAPI.
 */
data class PortNotice(
    val id: String,
    val zoneId: String,
    val title: String,
    val body: String,
    val source: String,
    val publishedAtMillis: Long?,
    val isTest: Boolean,
) {
    fun publishedLabel(timeZone: TimeZone = TimeZone.getDefault()): String? = publishedAtMillis?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).apply { this.timeZone = timeZone }.format(Date(it))
    }

    companion object {
        /** Más recientes primero; los que no tienen fecha van al final. */
        fun newestFirst(notices: List<PortNotice>): List<PortNotice> =
            notices.sortedWith(compareByDescending<PortNotice> { it.publishedAtMillis ?: Long.MIN_VALUE }.thenBy { it.title })
    }
}

/**
 * Avisos de prueba para la demostración: se guardan en Firestore con prueba = true y la fuente lo dice.
 */
object TestPortNotices {
    const val SOURCE = "Datos de prueba de MareaSegura (no oficial)"

    fun all(nowMillis: Long): List<PortNotice> = listOf(
        PortNotice(
            id = "prueba-mollendo-oleaje",
            zoneId = CoastalZones.mollendo.id,
            title = "Aviso de prueba: oleaje anómalo",
            body = "Ejemplo de aviso para la demostración. Un aviso real de oleaje anómalo lo publica la " +
                "Capitanía de Puerto (DICAPI) con su vigencia y recomendaciones.",
            source = SOURCE,
            publishedAtMillis = nowMillis,
            isTest = true,
        ),
        PortNotice(
            id = "prueba-callao-puerto",
            zoneId = CoastalZones.callao.id,
            title = "Aviso de prueba: restricción de zarpe",
            body = "Ejemplo de aviso para la demostración. Las restricciones reales de zarpe las comunica " +
                "la Capitanía de Puerto del Callao.",
            source = SOURCE,
            publishedAtMillis = nowMillis - HOUR_MILLIS,
            isTest = true,
        ),
        PortNotice(
            id = "prueba-paita-viento",
            zoneId = CoastalZones.paita.id,
            title = "Aviso de prueba: vientos fuertes",
            body = "Ejemplo de aviso para la demostración. Consulta siempre los avisos oficiales vigentes.",
            source = SOURCE,
            publishedAtMillis = nowMillis - 2 * HOUR_MILLIS,
            isTest = true,
        ),
    )

    private const val HOUR_MILLIS = 3_600_000L
}
