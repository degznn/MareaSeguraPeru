package com.example.mareaseguraperu.domain.model

/**
 * Condiciones marinas y de viento actuales de una zona costera, según Open-Meteo (Marine y Forecast).
 * Unidades internas: metros, segundos, km/h y grados de donde viene el viento o la ola.
 */
data class MarineConditions(
    val zone: CoastalZone,
    val observedAt: String,
    val waveHeightMeters: Double,
    val waveDirectionDegrees: Int,
    val wavePeriodSeconds: Double,
    val windSpeedKmh: Double,
    val windDirectionDegrees: Int,
)

/**
 * Punto de pronóstico resumido para una hora determinada.
 */
data class MarineForecastPoint(
    val time: String,
    val waveHeightMeters: Double,
    val waveDirectionDegrees: Int,
    val wavePeriodSeconds: Double,
    val windSpeedKmh: Double,
    val windGustKmh: Double,
    val windDirectionDegrees: Int,
    /** Nivel del mar del modelo respecto al nivel medio (incluye marea); null si no hay dato. */
    val seaLevelMeters: Double?,
)

data class MarineForecast(
    val zone: CoastalZone,
    val current: MarineConditions,
    val hourly: List<MarineForecastPoint>,
    /** Momento (epoch ms) en que se guardó, cuando se muestra desde la caché sin conexión; null si es reciente. */
    val cachedAt: Long? = null,
)
