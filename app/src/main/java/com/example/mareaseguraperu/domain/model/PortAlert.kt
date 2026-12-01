package com.example.mareaseguraperu.domain.model

/**
 * Umbral personal de un puerto: avisar si el pronóstico supera esta ola o este viento.
 * Un valor null significa que ese dato no se vigila.
 */
data class PortAlert(
    val zoneId: String,
    val maxWaveMeters: Double? = null,
    val maxWindKmh: Double? = null,
) {
    val isActive: Boolean
        get() = maxWaveMeters != null || maxWindKmh != null
}

/** Hora del pronóstico que supera algún umbral, con los valores que lo superan. */
data class AlertHit(
    val time: String,
    val waveMeters: Double?,
    val windKmh: Double?,
)

/**
 * Compara las próximas horas del pronóstico con el umbral personal del puerto.
 */
object AlertEvaluator {
    const val HOURS_TO_CHECK = 24

    fun check(alert: PortAlert, forecast: MarineForecast): List<AlertHit> {
        if (!alert.isActive || alert.zoneId != forecast.zone.id) return emptyList()
        return forecast.hourly.take(HOURS_TO_CHECK).mapNotNull { point ->
            val wave = point.waveHeightMeters.takeIf { value -> alert.maxWaveMeters?.let { value > it } == true }
            val wind = point.windSpeedKmh.takeIf { value -> alert.maxWindKmh?.let { value > it } == true }
            if (wave == null && wind == null) null else AlertHit(point.time, wave, wind)
        }
    }
}
