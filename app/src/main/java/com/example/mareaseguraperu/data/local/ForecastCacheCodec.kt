package com.example.mareaseguraperu.data.local

import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.google.gson.Gson

/**
 * Convierte un pronóstico a JSON y de vuelta para guardarlo en Room.
 * Al leer, vuelve a usar el puerto del catálogo para no depender de datos viejos de la zona.
 */
object ForecastCacheCodec {
    private val gson = Gson()

    fun encode(forecast: MarineForecast): String = gson.toJson(forecast)

    fun decode(json: String): MarineForecast? = runCatching {
        val stored = gson.fromJson(json, MarineForecast::class.java)
        val zone = CoastalZones.available.firstOrNull { it.id == stored.zone.id } ?: stored.zone
        stored.copy(zone = zone, current = stored.current.copy(zone = zone))
    }.getOrNull()
}
