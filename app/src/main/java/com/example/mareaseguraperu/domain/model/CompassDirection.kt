package com.example.mareaseguraperu.domain.model

/**
 * Convierte grados meteorológicos (de dónde viene el viento o la ola) en rumbos cardinales.
 */
object CompassDirection {
    private val points = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
    private val names = listOf("norte", "noreste", "este", "sureste", "sur", "suroeste", "oeste", "noroeste")

    fun fromDegrees(degrees: Int): String = points[sectorIndex(degrees)]

    /** Nombre completo del rumbo, para lectores de pantalla (por ejemplo "suroeste"). */
    fun fullName(degrees: Int): String = names[sectorIndex(degrees)]

    private fun sectorIndex(degrees: Int): Int {
        val normalized = ((degrees % FULL_CIRCLE) + FULL_CIRCLE) % FULL_CIRCLE
        return ((normalized + SECTOR / 2) / SECTOR).toInt() % points.size
    }

    private const val FULL_CIRCLE = 360
    private const val SECTOR = 45.0
}
