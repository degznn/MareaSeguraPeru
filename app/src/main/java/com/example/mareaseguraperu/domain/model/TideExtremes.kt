package com.example.mareaseguraperu.domain.model

import java.util.Locale

enum class TideType(val label: String) {
    HIGH("Pleamar"),
    LOW("Bajamar"),
}

data class TideEvent(
    val time: String,
    val heightMeters: Double,
    val type: TideType,
) {
    /** Lectura para TalkBack, sin los símbolos ▲ ▼ ni el signo abreviado. */
    fun spokenDescription(): String {
        val sign = if (heightMeters < 0) "menos " else ""
        val meters = String.format(Locale.US, "%.2f", kotlin.math.abs(heightMeters))
        return "${type.label} aproximadamente a las ${ForecastTime.hourMinute(time)}, $sign$meters metros."
    }
}

/**
 * Busca pleamares y bajamares (máximos y mínimos locales) en una serie horaria de nivel del mar.
 * Con datos horarios, la hora es aproximada (±30 min).
 */
object TideExtremes {
    fun find(points: List<MarineForecastPoint>): List<TideEvent> {
        val series = points.mapNotNull { point -> point.seaLevelMeters?.let { point.time to it } }
        if (series.size < 3) return emptyList()

        return (1 until series.lastIndex).mapNotNull { index ->
            val previous = series[index - 1].second
            val (time, current) = series[index]
            val next = series[index + 1].second
            when {
                current > previous && current >= next -> TideEvent(time, current, TideType.HIGH)
                current < previous && current <= next -> TideEvent(time, current, TideType.LOW)
                else -> null
            }
        }
    }
}
