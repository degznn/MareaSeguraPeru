package com.example.mareaseguraperu.domain.model

import java.util.Locale
import kotlin.math.roundToInt

/** Unidad para mostrar la velocidad del viento. Los datos internos siempre están en km/h. */
enum class WindUnit(val label: String, val symbol: String) {
    KMH(label = "Kilómetros por hora", symbol = "km/h"),
    KNOTS(label = "Nudos", symbol = "kn"),
}

/** Unidad para mostrar la altura de ola. Los datos internos siempre están en metros. */
enum class WaveUnit(val label: String, val symbol: String) {
    METERS(label = "Metros", symbol = "m"),
    FEET(label = "Pies", symbol = "ft"),
}

/**
 * Convierte y formatea viento y oleaje según las unidades elegidas en Ajustes.
 */
object UnitFormatter {
    private const val KMH_PER_KNOT = 1.852
    private const val METERS_PER_FOOT = 0.3048

    fun wind(kmh: Double, unit: WindUnit): Double = when (unit) {
        WindUnit.KMH -> kmh
        WindUnit.KNOTS -> kmh / KMH_PER_KNOT
    }

    fun wave(meters: Double, unit: WaveUnit): Double = when (unit) {
        WaveUnit.METERS -> meters
        WaveUnit.FEET -> meters / METERS_PER_FOOT
    }

    /** Viento con un decimal y su símbolo, por ejemplo "8.1 kn". */
    fun windText(kmh: Double, unit: WindUnit): String = "${oneDecimal(wind(kmh, unit))} ${unit.symbol}"

    /** Viento redondeado sin símbolo, para celdas pequeñas de la tabla. */
    fun windShort(kmh: Double, unit: WindUnit): String = wind(kmh, unit).roundToInt().toString()

    /** Ola con un decimal y su símbolo, por ejemplo "4.9 ft". Ver [waveNumber]. */
    fun waveText(meters: Double, unit: WaveUnit): String = "${waveNumber(meters, unit)} ${unit.symbol}"

    /** Ola sin símbolo, para celdas pequeñas de la tabla. Ver [waveNumber]. */
    fun waveShort(meters: Double, unit: WaveUnit): String = waveNumber(meters, unit)

    /**
     * Ola con un decimal, salvo que redondear la haga cruzar un umbral de la app: 1.96 m no se muestra
     * como "2.0" (eso ya sería oleaje alto) sino como "1.96", para que la cifra coincida con el estado del mar.
     */
    fun waveNumber(meters: Double, unit: WaveUnit): String {
        val rounded = (meters * 10).roundToInt() / 10.0
        val crossesThreshold = WAVE_THRESHOLDS.any { (meters < it) != (rounded < it) }
        val value = wave(meters, unit)
        return if (crossesThreshold) String.format(Locale.US, "%.2f", value) else oneDecimal(value)
    }

    private val WAVE_THRESHOLDS = listOf(
        MarineConditionEvaluator.MODERATE_WAVE_HEIGHT,
        MarineConditionEvaluator.HIGH_WAVE_HEIGHT,
    )

    private fun oneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)
}
