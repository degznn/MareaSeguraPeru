package com.example.mareaseguraperu.domain.model

import java.util.Locale

/**
 * Prompt del chat "Pregúntale al puerto": el pronóstico real como contexto, el historial y la pregunta nueva.
 */
object PortQuestionPrompt {
    private const val HOUR_STEP = 3
    private const val HOURS_OF_CONTEXT = 48
    private const val MAX_HISTORY = 6

    fun build(forecast: MarineForecast, audience: UserAudience, history: List<ChatMessage>, question: String): String {
        val current = forecast.current
        val rows = forecast.hourly
            .take(HOURS_OF_CONTEXT)
            .filter { ForecastTime.hour(it.time) % HOUR_STEP == 0 }
        val tides = TideExtremes.find(forecast.hourly.take(HOURS_OF_CONTEXT))
        val reader = when (audience) {
            UserAudience.FISHER -> "un pescador artesanal"
            UserAudience.BEACH_VISITOR -> "una persona que visitará la playa"
        }

        return buildString {
            appendLine("Eres el asistente del puerto de ${forecast.zone.name} (${forecast.zone.region}) y conversas con $reader.")
            appendLine("Datos reales de Open-Meteo:")
            appendLine(
                "Ahora (${current.observedAt}): ola ${current.waveHeightMeters.oneDecimal()} m, período " +
                    "${current.wavePeriodSeconds.oneDecimal()} s, viento ${current.windSpeedKmh.oneDecimal()} km/h " +
                    "del ${CompassDirection.fromDegrees(current.windDirectionDegrees)}.",
            )
            rows.forEach { point ->
                appendLine(
                    "${ForecastTime.dayLabel(point.time)} ${ForecastTime.hourMinute(point.time)}: viento " +
                        "${point.windSpeedKmh.oneDecimal()} km/h (ráfagas ${point.windGustKmh.oneDecimal()}), ola " +
                        "${point.waveHeightMeters.oneDecimal()} m",
                )
            }
            tides.forEach { tide ->
                appendLine(
                    "${tide.type.label} aprox. ${ForecastTime.dayLabel(tide.time)} ${ForecastTime.hourMinute(tide.time)}: " +
                        "${String.format(Locale.US, "%+.2f", tide.heightMeters)} m (estimada)",
                )
            }
            val recent = history.takeLast(MAX_HISTORY)
            if (recent.isNotEmpty()) {
                appendLine()
                appendLine("Conversación previa:")
                recent.forEach { message ->
                    val speaker = if (message.role == ChatRole.USER) "Usuario" else "Asistente"
                    appendLine("$speaker: ${message.text}")
                }
            }
            appendLine()
            appendLine("Pregunta nueva: $question")
            appendLine()
            appendLine("Instrucciones:")
            appendLine("- Responde en español sencillo, máximo 80 palabras, texto simple sin Markdown.")
            appendLine("- Usa solo los datos anteriores. Si la pregunta no trata de este pronóstico, dilo con amabilidad.")
            appendLine("- No afirmes que el mar es seguro o apto, ni recomiendes ir o no ir.")
            appendLine(ForbiddenPhrases.promptRule)
            appendLine("- Si hablas de salir al mar o bañarse, recuerda revisar los avisos oficiales de DICAPI y DIHIDRONAV.")
        }
    }

    private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
}
