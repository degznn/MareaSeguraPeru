package com.example.mareaseguraperu.domain.model

/**
 * Clasificación visual referencial creada para resumir los datos de oleaje y viento.
 * No reemplaza los avisos de la autoridad marítima ni determina la seguridad de navegación o baño.
 */
enum class MarineConditionLevel(
    val title: String,
    val summary: String,
    /** Frase de pocas palabras para la tarjeta; [summary] queda en el detalle. */
    val shortSummary: String,
) {
    LOW(
        title = "Condiciones bajas",
        summary = "El oleaje y el viento registrados se encuentran en rangos bajos.",
        shortSummary = "Oleaje y viento en rangos bajos",
    ),
    MODERATE(
        title = "Requiere precaución",
        summary = "El oleaje o el viento presentan valores que requieren una revisión adicional.",
        shortSummary = "Revisa el oleaje y el viento",
    ),
    HIGH(
        title = "Condiciones exigentes",
        summary = "El oleaje o el viento presentan valores elevados en este pronóstico.",
        shortSummary = "Oleaje o viento elevados",
    ),
}

data class MarineConditionAssessment(
    val level: MarineConditionLevel,
    val reasons: List<String>,
    val disclaimer: String = "Información referencial. Consulta siempre los avisos oficiales antes de navegar o ingresar al mar.",
) {
    /** Línea principal de la tarjeta: los motivos concretos o, si no hay, la frase corta del nivel. */
    val headline: String
        get() = reasons.joinToString(separator = " · ").ifEmpty { level.shortSummary }
}

object MarineConditionEvaluator {
    fun evaluate(conditions: MarineConditions): MarineConditionAssessment {
        val reasons = buildList {
            when {
                conditions.waveHeightMeters >= HIGH_WAVE_HEIGHT -> add("Oleaje de ${conditions.waveHeightMeters} m")
                conditions.waveHeightMeters >= MODERATE_WAVE_HEIGHT -> add("Oleaje moderado de ${conditions.waveHeightMeters} m")
            }
            when {
                conditions.windSpeedKmh >= HIGH_WIND_SPEED -> add("Viento de ${conditions.windSpeedKmh} km/h")
                conditions.windSpeedKmh >= MODERATE_WIND_SPEED -> add("Viento moderado de ${conditions.windSpeedKmh} km/h")
            }
        }

        val level = when {
            conditions.waveHeightMeters >= HIGH_WAVE_HEIGHT || conditions.windSpeedKmh >= HIGH_WIND_SPEED -> MarineConditionLevel.HIGH
            conditions.waveHeightMeters >= MODERATE_WAVE_HEIGHT || conditions.windSpeedKmh >= MODERATE_WIND_SPEED -> MarineConditionLevel.MODERATE
            else -> MarineConditionLevel.LOW
        }

        return MarineConditionAssessment(level = level, reasons = reasons)
    }

    const val MODERATE_WAVE_HEIGHT = 1.0
    const val HIGH_WAVE_HEIGHT = 2.0
    const val MODERATE_WIND_SPEED = 15.0
    const val HIGH_WIND_SPEED = 25.0
}
