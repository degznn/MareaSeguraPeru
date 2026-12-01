package com.example.mareaseguraperu.domain.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Lectura en voz alta de una hora del pronóstico, para lectores de pantalla como TalkBack.
 */
object ForecastPointDescription {
    fun describe(point: MarineForecastPoint): String {
        val hour = ForecastTime.hour(point.time)
        return "${ForecastTime.dayLabel(point.time)}, $hour horas. " +
            "Viento de ${point.windSpeedKmh.roundToInt()} kilómetros por hora del " +
            "${CompassDirection.fullName(point.windDirectionDegrees)}, ráfagas de ${point.windGustKmh.roundToInt()}. " +
            "Ola de ${String.format(Locale.US, "%.1f", point.waveHeightMeters)} metros del " +
            "${CompassDirection.fullName(point.waveDirectionDegrees)}, período de ${point.wavePeriodSeconds.roundToInt()} segundos."
    }
}
