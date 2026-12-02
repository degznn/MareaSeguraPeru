package com.example.mareaseguraperu.domain.model

import java.util.Locale

/**
 * Pide a la IA que compare los próximos días cada 3 horas y señale franjas con menos viento y oleaje.
 * Nunca debe afirmar que una franja es segura: solo compara valores del pronóstico.
 */
object FishingWindowPrompt {
    private const val HOUR_STEP = 3

    fun build(forecast: MarineForecast): String {
        val rows = forecast.hourly.filter { ForecastTime.hour(it.time) % HOUR_STEP == 0 }

        return buildString {
            appendLine("Eres un asistente que ayuda a pescadores artesanales del Perú a leer pronósticos.")
            appendLine("Puerto: ${forecast.zone.name} (${forecast.zone.region}). Datos de Open-Meteo cada 3 horas:")
            appendLine("día | hora | viento km/h | ráfaga km/h | ola m | período s")
            rows.forEach { point ->
                appendLine(
                    "${ForecastTime.dayLabel(point.time)} | ${ForecastTime.hourMinute(point.time)} | " +
                        "${point.windSpeedKmh.oneDecimal()} | ${point.windGustKmh.oneDecimal()} | " +
                        "${point.waveHeightMeters.oneDecimal()} | ${point.wavePeriodSeconds.oneDecimal()}",
                )
            }
            appendLine()
            appendLine("Instrucciones:")
            appendLine("- Señala hasta 3 franjas horarias con los valores más bajos de viento, ráfaga y oleaje.")
            appendLine("- Para cada franja indica día, horas y los valores del pronóstico que la respaldan.")
            appendLine("- Usa solo los datos anteriores; no inventes valores. Texto simple sin Markdown, máximo 120 palabras.")
            appendLine("- No afirmes que alguna franja es segura o apta, ni recomiendes zarpar o no zarpar.")
            appendLine(ForbiddenPhrases.promptRule)
            appendLine(
                "- Termina recordando que es una comparación referencial y que se deben revisar los avisos " +
                    "oficiales de la Capitanía de Puerto (DICAPI) y de DIHIDRONAV antes de salir.",
            )
        }
    }

    private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
}
