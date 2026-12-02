package com.example.mareaseguraperu.domain.model

import java.text.Normalizer

/**
 * Filtra puertos por nombre o región, sin importar mayúsculas ni tildes ("matarani" encuentra "Matarani").
 */
object ZoneSearch {
    fun filter(query: String, zones: List<CoastalZone> = CoastalZones.available): List<CoastalZone> {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return zones
        return zones.filter { zone ->
            normalize(zone.name).contains(normalizedQuery) || normalize(zone.region).contains(normalizedQuery)
        }
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
}
