package com.example.mareaseguraperu.domain.model

import java.util.Locale

/**
 * Construye el texto que se envía a la IA con los datos reales del pronóstico.
 * Le pide no afirmar que el mar es seguro y recordar las fuentes oficiales.
 */
object MarineExplanationPrompt {
    private const val HOURS_TO_DESCRIBE = 12
    private const val HOUR_STEP = 3
    private const val TIDE_HOURS = 24

    fun build(forecast: MarineForecast, audience: UserAudience): String {
        val current = forecast.current
        val assessment = MarineConditionEvaluator.evaluate(current)
        val nextHours = forecast.hourly
            .take(HOURS_TO_DESCRIBE + 1)
            .filterIndexed { index, _ -> index % HOUR_STEP == 0 }
        val tides = TideExtremes.find(forecast.hourly.take(TIDE_HOURS))
        val reader = when (audience) {
            UserAudience.FISHER -> "un pescador artesanal que planifica una faena"
            UserAudience.BEACH_VISITOR -> "una persona que planifica una visita a la playa"
        }

        return buildString {
            appendLine("Eres un asistente que explica pronósticos marítimos del Perú en español sencillo.")
            appendLine("Explica estos datos reales de Open-Meteo para $reader en ${forecast.zone.name} (${forecast.zone.region}).")
            appendLine()
            appendLine("Condiciones actuales (${current.observedAt}):")
            appendLine(
                "- Oleaje: ${current.waveHeightMeters.oneDecimal()} m, período ${current.wavePeriodSeconds.oneDecimal()} s, " +
                    "desde el ${CompassDirection.fromDegrees(current.waveDirectionDegrees)} (${current.waveDirectionDegrees}°)",
            )
            appendLine(
                "- Viento: ${current.windSpeedKmh.oneDecimal()} km/h desde el " +
                    "${CompassDirection.fromDegrees(current.windDirectionDegrees)} (${current.windDirectionDegrees}°)",
            )
            appendLine("- Evaluación referencial de la app: ${assessment.level.title}")
            appendLine()
            appendLine("Próximas horas:")
            nextHours.forEach { point ->
                appendLine(
                    "- ${ForecastTime.hourMinute(point.time)}: viento ${point.windSpeedKmh.oneDecimal()} km/h " +
                        "(ráfagas ${point.windGustKmh.oneDecimal()}), ola ${point.waveHeightMeters.oneDecimal()} m, " +
                        "período ${point.wavePeriodSeconds.oneDecimal()} s",
                )
            }
            if (tides.isNotEmpty()) {
                appendLine()
                appendLine("Mareas estimadas por el modelo (referenciales):")
                tides.forEach { tide ->
                    appendLine(
                        "- ${tide.type.label} aprox. ${ForecastTime.hourMinute(tide.time)}: " +
                            "${String.format(Locale.US, "%+.2f", tide.heightMeters)} m",
                    )
                }
            }
            appendLine()
            appendLine("Instrucciones:")
            appendLine("- Responde en un máximo de 120 palabras, en texto simple sin Markdown.")
            appendLine("- Usa solo los datos anteriores; no inventes valores.")
            appendLine("- No afirmes que el mar es seguro o apto, ni recomiendes ir o no ir.")
            appendLine(ForbiddenPhrases.promptRule)
            appendLine(
                "- Termina recordando que la información es referencial y que se deben revisar los avisos " +
                    "oficiales de la Capitanía de Puerto (DICAPI) y de DIHIDRONAV.",
            )
        }
    }

    private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
}
