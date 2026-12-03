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

    val zorritos = CoastalZone(
        id = "zorritos",
        name = "Zorritos",
        region = "Tumbes",
        latitude = -3.6800,
        longitude = -80.6780,
    )

    val mancora = CoastalZone(
        id = "mancora",
        name = "Máncora",
        region = "Piura",
        latitude = -4.1050,
        longitude = -81.0530,
    )

    val talara = CoastalZone(
        id = "talara",
        name = "Talara",
        region = "Piura",
        latitude = -4.5800,
        longitude = -81.2720,
    )

    val pimentel = CoastalZone(
        id = "pimentel",
        name = "Pimentel",
        region = "Lambayeque",
        latitude = -6.8370,
        longitude = -79.9400,
    )

    val pacasmayo = CoastalZone(
        id = "pacasmayo",
        name = "Pacasmayo",
        region = "La Libertad",
        latitude = -7.4030,
        longitude = -79.5720,
    )

    val huarmey = CoastalZone(
        id = "huarmey",
        name = "Huarmey",
        region = "Áncash",
        latitude = -10.0700,
        longitude = -78.1600,
    )

    val huacho = CoastalZone(
        id = "huacho",
        name = "Huacho",
        region = "Lima",
        latitude = -11.1100,
        longitude = -77.6100,
    )

    val ancon = CoastalZone(
        id = "ancon",
        name = "Ancón",
        region = "Lima",
        latitude = -11.7730,
        longitude = -77.1770,
    )

    val pucusana = CoastalZone(
        id = "pucusana",
        name = "Pucusana",
        region = "Lima",
        latitude = -12.4800,
        longitude = -76.7980,
    )

    val cerroazul = CoastalZone(
        id = "cerroazul",
        name = "Cerro Azul",
        region = "Lima",
        latitude = -13.0280,
        longitude = -76.4820,
    )

    val marcona = CoastalZone(
        id = "marcona",
        name = "San Juan de Marcona",
        region = "Ica",
        latitude = -15.3600,
        longitude = -75.1650,
    )

    val chala = CoastalZone(
        id = "chala",
        name = "Chala",
        region = "Arequipa",
        latitude = -15.8570,
        longitude = -74.2470,
    )

    val atico = CoastalZone(
        id = "atico",
        name = "Atico",
        region = "Arequipa",
        latitude = -16.2100,
        longitude = -73.6150,
    )

    val camana = CoastalZone(
        id = "camana",
        name = "Camaná",
        region = "Arequipa",
        latitude = -16.6250,
        longitude = -72.7100,
    )

    val quilca = CoastalZone(
        id = "quilca",
        name = "Quilca",
        region = "Arequipa",
        latitude = -16.7170,
        longitude = -72.4280,
    )

    /** Ciudad de Arequipa: la app nació para el sur, así que sus puertos aparecen primero. */
    const val ORIGIN_LATITUDE = -16.3989
    const val ORIGIN_LONGITUDE = -71.5350

    /** Puertos ordenados del más cercano al más lejano de Arequipa (Mollendo y Matarani primero, Zorritos al final). */
    val available: List<CoastalZone> = listOf(
        paita,
        salaverry,
        chimbote,
        callao,
        pisco,
        mollendo,
        matarani,
        ilo,
        zorritos,
        mancora,
        talara,
        pimentel,
        pacasmayo,
        huarmey,
        huacho,
        ancon,
        pucusana,
        cerroazul,
        marcona,
        chala,
        atico,
        camana,
        quilca,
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
