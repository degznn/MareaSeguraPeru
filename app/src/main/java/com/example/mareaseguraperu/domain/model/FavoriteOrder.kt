package com.example.mareaseguraperu.domain.model

/**
 * Orden de la lista de favoritos: siguiendo la costa de norte a sur o por nombre.
 */
enum class FavoriteOrder(val label: String) {
    NORTH_TO_SOUTH("Norte a sur"),
    ALPHABETICAL("A–Z"),
    ;

    fun sort(zones: List<CoastalZone>): List<CoastalZone> = when (this) {
        // La latitud es negativa en el Perú: más cerca de cero es más al norte.
        NORTH_TO_SOUTH -> zones.sortedByDescending { it.latitude }
        ALPHABETICAL -> zones.sortedBy { it.name.lowercase() }
    }
}
