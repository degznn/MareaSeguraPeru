package com.example.mareaseguraperu.domain.model

/**
 * Orden de la lista de favoritos: del mar más calmado al más bravo, siguiendo la costa de norte a sur o por nombre.
 */
enum class FavoriteOrder(val label: String) {
    CALMEST("Más calmado"),
    NORTH_TO_SOUTH("Norte a sur"),
    ALPHABETICAL("A–Z"),
    ;

    /** [conditions] solo se usa en [CALMEST]; los puertos aún sin datos quedan al final. */
    fun sort(zones: List<CoastalZone>, conditions: Map<String, MarineConditions> = emptyMap()): List<CoastalZone> = when (this) {
        CALMEST -> zones.sortedWith(
            compareBy<CoastalZone> { zone ->
                conditions[zone.id]?.let { MarineConditionEvaluator.evaluate(it).level.ordinal } ?: Int.MAX_VALUE
            }
                .thenBy { conditions[it.id]?.waveHeightMeters ?: Double.MAX_VALUE }
                .thenBy { conditions[it.id]?.windSpeedKmh ?: Double.MAX_VALUE },
        )
        // La latitud es negativa en el Perú: más cerca de cero es más al norte.
        NORTH_TO_SOUTH -> zones.sortedByDescending { it.latitude }
        ALPHABETICAL -> zones.sortedBy { it.name.lowercase() }
    }
}
