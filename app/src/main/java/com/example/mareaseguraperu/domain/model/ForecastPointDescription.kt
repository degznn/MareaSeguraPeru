package com.example.mareaseguraperu.domain.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Lectura en voz alta de una hora del pronóstico, para lectores de pantalla como TalkBack.
 * Usa las mismas unidades que el usuario eligió en Ajustes, dichas con palabras.
 */
object ForecastPointDescription {
    fun describe(
        point: MarineForecastPoint,
        windUnit: WindUnit = WindUnit.KMH,
        waveUnit: WaveUnit = WaveUnit.METERS,
    ): String {
        val hour = ForecastTime.hour(point.time)
        val wind = UnitFormatter.wind(point.windSpeedKmh, windUnit).roundToInt()
        val gust = UnitFormatter.wind(point.windGustKmh, windUnit).roundToInt()
        val wave = String.format(Locale.US, "%.1f", UnitFormatter.wave(point.waveHeightMeters, waveUnit))
        return "${ForecastTime.dayLabel(point.time)}, $hour horas. " +
            "Viento de $wind ${spokenWind(windUnit)} del ${CompassDirection.fullName(point.windDirectionDegrees)}, " +
            "ráfagas de $gust. " +
            "Ola de $wave ${spokenWave(waveUnit)} del ${CompassDirection.fullName(point.waveDirectionDegrees)}, " +
            "período de ${point.wavePeriodSeconds.roundToInt()} segundos."
    }

    private fun spokenWind(unit: WindUnit) = when (unit) {
        WindUnit.KMH -> "kilómetros por hora"
        WindUnit.KNOTS -> "nudos"
    }

    private fun spokenWave(unit: WaveUnit) = when (unit) {
        WaveUnit.METERS -> "metros"
        WaveUnit.FEET -> "pies"
    }
}
