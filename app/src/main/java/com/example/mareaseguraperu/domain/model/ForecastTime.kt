package com.example.mareaseguraperu.domain.model

import java.util.Calendar

/**
 * Utilidades para horas ISO locales de Open-Meteo ("yyyy-MM-ddTHH:mm").
 * Usa Calendar para ser compatible con minSdk 24 sin desugaring.
 */
object ForecastTime {
    private val weekDays = listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")

    fun date(isoTime: String): String = isoTime.take(10)

    fun hour(isoTime: String): Int = isoTime.substring(11, 13).toInt()

    fun hourMinute(isoTime: String): String = isoTime.substringAfter("T").take(5)

    /** Fecha y hora legibles para "Actualizado", por ejemplo "Mar 1/12 a las 13:45". */
    fun readable(isoTime: String): String =
        if (isoTime.length < 16) isoTime else "${dayLabel(isoTime)} a las ${hourMinute(isoTime)}"

    fun dayLabel(isoTime: String): String {
        val year = isoTime.substring(0, 4).toInt()
        val month = isoTime.substring(5, 7).toInt()
        val day = isoTime.substring(8, 10).toInt()
        val calendar = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day)
        }
        return "${weekDays[calendar.get(Calendar.DAY_OF_WEEK) - 1]} $day/$month"
    }
}
