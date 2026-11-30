package com.example.mareaseguraperu.domain.model

import java.util.Locale

/**
 * Mensajes preventivos para visitantes de playa. Nunca afirma que el mar sea seguro:
 * solo describe los valores del pronóstico y recuerda consultar las fuentes oficiales.
 */
object BeachAdvice {
    const val LONG_WAVE_PERIOD_SECONDS = 12.0

    fun forConditions(conditions: MarineConditions): List<String> = buildList {
        if (conditions.waveHeightMeters >= MarineConditionEvaluator.MODERATE_WAVE_HEIGHT) {
            add("Oleaje de ${conditions.waveHeightMeters.oneDecimal()} m: evita ingresar más allá de la zona donde rompen las olas.")
        }
        if (conditions.wavePeriodSeconds >= LONG_WAVE_PERIOD_SECONDS) {
            add("Período de ola de ${conditions.wavePeriodSeconds.oneDecimal()} s: pueden llegar series de olas más grandes sin aviso.")
        }
        if (conditions.windSpeedKmh >= MarineConditionEvaluator.MODERATE_WIND_SPEED) {
            add("Viento de ${conditions.windSpeedKmh.oneDecimal()} km/h: evita flotadores e inflables, el viento puede alejarlos de la orilla.")
        }
        add("Báñate en zonas con salvavidas y respeta las banderas y la señalización de la playa.")
        add("Revisa los avisos oficiales de la Capitanía de Puerto y DIHIDRONAV antes de tu visita.")
    }

    private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
}
