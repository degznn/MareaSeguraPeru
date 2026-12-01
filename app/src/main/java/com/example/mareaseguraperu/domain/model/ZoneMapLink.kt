package com.example.mareaseguraperu.domain.model

import java.net.URLEncoder
import java.util.Locale

/**
 * Enlace geo: para abrir el puerto en la app de mapas, centrado en sus coordenadas y con su nombre como etiqueta.
 */
object ZoneMapLink {
    fun geoUri(zone: CoastalZone): String {
        val latitude = String.format(Locale.US, "%.4f", zone.latitude)
        val longitude = String.format(Locale.US, "%.4f", zone.longitude)
        val label = URLEncoder.encode("${zone.name}, ${zone.region}", "UTF-8").replace("+", "%20")
        return "geo:$latitude,$longitude?q=$latitude,$longitude($label)"
    }
}
