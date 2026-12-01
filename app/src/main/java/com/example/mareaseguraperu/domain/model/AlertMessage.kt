package com.example.mareaseguraperu.domain.model

/**
 * Resume en una frase cuándo el pronóstico supera el umbral personal. Es un aviso referencial, no oficial.
 */
object AlertMessage {
    fun summary(hits: List<AlertHit>, windUnit: WindUnit = WindUnit.KMH, waveUnit: WaveUnit = WaveUnit.METERS): String? {
        if (hits.isEmpty()) return null
        val first = hits.first()
        val maxWave = hits.mapNotNull { it.waveMeters }.maxOrNull()
        val maxWind = hits.mapNotNull { it.windKmh }.maxOrNull()
        val details = buildList {
            maxWave?.let { add("ola de hasta ${UnitFormatter.waveText(it, waveUnit)}") }
            maxWind?.let { add("viento de hasta ${UnitFormatter.windText(it, windUnit)}") }
        }.joinToString(" y ")
        val hours = if (hits.size == 1) "1 hora" else "${hits.size} horas"
        return "Tu umbral se supera desde las ${ForecastTime.hourMinute(first.time)} " +
            "(${ForecastTime.dayLabel(first.time)}) durante $hours: $details. " +
            "Aviso personal y referencial: revisa los avisos oficiales de DICAPI."
    }
}
