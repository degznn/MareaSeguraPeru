package com.example.mareaseguraperu.domain.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Zona marítima disponible para consultar oleaje y viento.
 */
data class CoastalZone(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
)

object CoastalZones {
    val paita = CoastalZone(
        id = "paita",
        name = "Paita",
        region = "Piura",
        latitude = -5.0892,
        longitude = -81.1140,
    )

    val salaverry = CoastalZone(
        id = "salaverry",
        name = "Salaverry",
        region = "La Libertad",
        latitude = -8.2236,
        longitude = -78.9760,
    )

    val chimbote = CoastalZone(
        id = "chimbote",
        name = "Chimbote",
        region = "Áncash",
        latitude = -9.0853,
        longitude = -78.5939,
    )

    val callao = CoastalZone(
        id = "callao",
        name = "Callao",
        region = "Callao",
        latitude = -12.0520,
        longitude = -77.1510,
    )

    val pisco = CoastalZone(
        id = "pisco",
        name = "Pisco",
        region = "Ica",
        latitude = -13.7130,
        longitude = -76.2030,
    )

    val mollendo = CoastalZone(
        id = "mollendo",
        name = "Mollendo",
        region = "Arequipa",
        latitude = -17.0236,
        longitude = -72.0151,
    )

    val matarani = CoastalZone(
        id = "matarani",
        name = "Matarani",
        region = "Arequipa",
        latitude = -17.0005,
        longitude = -72.1091,
    )

    val ilo = CoastalZone(
        id = "ilo",
        name = "Ilo",
        region = "Moquegua",
        latitude = -17.6390,
        longitude = -71.3430,
    )

    /** Ciudad de Arequipa: la app nació para el sur, así que sus puertos aparecen primero. */
    const val ORIGIN_LATITUDE = -16.3989
    const val ORIGIN_LONGITUDE = -71.5350

    /** Puertos ordenados del más cercano al más lejano de Arequipa (Mollendo y Matarani primero, Paita al final). */
    val available: List<CoastalZone> = listOf(
        paita,
        salaverry,
        chimbote,
        callao,
        pisco,
        mollendo,
        matarani,
        ilo,
    ).sortedBy { distanceKm(ORIGIN_LATITUDE, ORIGIN_LONGITUDE, it.latitude, it.longitude) }

    /** Distancia en línea recta sobre la Tierra (fórmula del haversine). */
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return EARTH_RADIUS_KM * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    private const val EARTH_RADIUS_KM = 6371.0
}
