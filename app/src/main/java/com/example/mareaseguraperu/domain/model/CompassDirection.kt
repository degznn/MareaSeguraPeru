package com.example.mareaseguraperu.domain.model

/**
 * Convierte grados meteorológicos (de dónde viene el viento o la ola) en rumbos cardinales.
 */
object CompassDirection {
    private val points = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")

    fun fromDegrees(degrees: Int): String {
        val normalized = ((degrees % FULL_CIRCLE) + FULL_CIRCLE) % FULL_CIRCLE
        val index = ((normalized + SECTOR / 2) / SECTOR).toInt() % points.size
        return points[index]
    }

    private const val FULL_CIRCLE = 360
    private const val SECTOR = 45.0
}
