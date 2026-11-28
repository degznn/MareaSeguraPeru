package com.example.mareaseguraperu.domain.model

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

    val available: List<CoastalZone> = listOf(mollendo, matarani)
}
