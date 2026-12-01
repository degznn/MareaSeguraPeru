package com.example.mareaseguraperu.domain.model

/**
 * Texto para compartir el pronóstico del puerto por WhatsApp, SMS u otra app.
 */
object ForecastShareText {
    private const val HOURS_TO_SHARE = 12
    private const val HOUR_STEP = 3

    fun build(forecast: MarineForecast, settings: AppSettings = AppSettings()): String {
        val current = forecast.current
        val level = MarineConditionEvaluator.evaluate(current).level
        val nextHours = forecast.hourly
            .take(HOURS_TO_SHARE + 1)
            .filter { ForecastTime.hour(it.time) % HOUR_STEP == 0 }
        return buildString {
            appendLine("🌊 ${forecast.zone.name}, ${forecast.zone.region} — ${ForecastTime.readable(current.observedAt)}")
            appendLine("Nivel referencial: ${level.title}")
            appendLine(
                "Ola ${UnitFormatter.waveText(current.waveHeightMeters, settings.waveUnit)} " +
                    "del ${CompassDirection.fromDegrees(current.waveDirectionDegrees)}, " +
                    "viento ${UnitFormatter.windText(current.windSpeedKmh, settings.windUnit)} " +
                    "del ${CompassDirection.fromDegrees(current.windDirectionDegrees)}",
            )
            nextHours.forEach { point ->
                appendLine(
                    "${ForecastTime.hourMinute(point.time)}: ola ${UnitFormatter.waveText(point.waveHeightMeters, settings.waveUnit)}, " +
                        "viento ${UnitFormatter.windText(point.windSpeedKmh, settings.windUnit)} " +
                        "(ráfagas ${UnitFormatter.windText(point.windGustKmh, settings.windUnit)})",
                )
            }
            append("Datos referenciales de Open-Meteo vía MareaSegura Perú. Revisa los avisos oficiales de DICAPI y DIHIDRONAV.")
        }
    }
}
