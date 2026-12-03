package com.example.mareaseguraperu.domain.model

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.hypot

/**
 * Punto geográfico simple (grados decimales).
 */
data class GeoPoint(val latitude: Double, val longitude: Double)

/**
 * Punto proyectado en el lienzo del mapa (píxeles).
 */
data class MapPoint(val x: Float, val y: Float)

/**
 * Mapa vectorial esquemático del litoral peruano para ubicar los puertos sin depender de servicios externos.
 * La costa es una línea simplificada de referencia (no apta para navegación).
 */
object CoastMap {
    const val NORTH = -3.2
    // Margen al sur para que los marcadores separados del extremo sur (Mollendo, Ilo) no salgan del mapa.
    const val SOUTH = -19.8
    const val WEST = -81.8
    const val EAST = -69.8

    /** Línea de costa de norte a sur, aproximada con puntos conocidos del litoral. */
    val coastline: List<GeoPoint> = listOf(
        GeoPoint(-3.40, -80.30), // Tumbes
        GeoPoint(-4.10, -81.05), // Máncora
        GeoPoint(-4.58, -81.27), // Talara
        GeoPoint(-5.08, -81.11), // Paita
        GeoPoint(-5.55, -80.85), // bahía de Sechura
        GeoPoint(-5.90, -81.15), // Punta Aguja
        GeoPoint(-6.84, -79.94), // Pimentel
        GeoPoint(-7.40, -79.57), // Pacasmayo
        GeoPoint(-8.22, -78.98), // Salaverry
        GeoPoint(-9.08, -78.59), // Chimbote
        GeoPoint(-10.07, -78.16), // Huarmey
        GeoPoint(-11.11, -77.61), // Huacho
        GeoPoint(-12.05, -77.15), // Callao
        GeoPoint(-13.03, -76.48), // Cerro Azul
        GeoPoint(-13.71, -76.20), // Pisco
        GeoPoint(-13.90, -76.33), // Paracas
        GeoPoint(-15.36, -75.17), // San Juan de Marcona
        GeoPoint(-15.86, -74.25), // Chala
        GeoPoint(-16.62, -72.71), // Camaná
        GeoPoint(-17.02, -72.02), // Mollendo
        GeoPoint(-17.64, -71.34), // Ilo
        GeoPoint(-18.35, -70.38), // límite con Chile
        GeoPoint(-19.80, -70.20), // costa de Chile hasta el borde del mapa
    )

    /** Ancho / alto del mapa, corrigiendo la longitud por la latitud media para no deformarlo. */
    val aspectRatio: Float
        get() {
            val midLatitude = Math.toRadians((NORTH + SOUTH) / 2)
            return ((EAST - WEST) * cos(midLatitude) / (NORTH - SOUTH)).toFloat()
        }

    fun project(point: GeoPoint, width: Float, height: Float): MapPoint = MapPoint(
        x = ((point.longitude - WEST) / (EAST - WEST) * width).toFloat(),
        y = ((NORTH - point.latitude) / (NORTH - SOUTH) * height).toFloat(),
    )

    fun project(zone: CoastalZone, width: Float, height: Float): MapPoint =
        project(GeoPoint(zone.latitude, zone.longitude), width, height)

    /**
     * Posición de cada marcador. Si un puerto queda muy cerca de otro, su marcador se aparta hacia el mar
     * (oeste, suroeste o noroeste) al menos [minGap] píxeles, para que todos se puedan ver y tocar por separado.
     */
    fun markerPositions(
        width: Float,
        height: Float,
        minGap: Float,
        zones: List<CoastalZone> = CoastalZones.available,
    ): Map<CoastalZone, MapPoint> {
        val placed = linkedMapOf<CoastalZone, MapPoint>()
        val margin = minGap / 2
        fun fits(p: MapPoint) = p.x in margin..(width - margin) && p.y in margin..(height - margin) &&
            placed.values.none { hypot(it.x - p.x, it.y - p.y) < minGap }
        zones.map { it to project(it, width, height) }
            .sortedBy { (_, point) -> point.y }
            .forEach { (zone, point) ->
                val candidates = sequenceOf(point) + (1..12).asSequence().flatMap { ring ->
                    SEA_ANGLES.asSequence().map { degrees ->
                        val radians = Math.toRadians(degrees)
                        MapPoint(
                            x = point.x + (cos(radians) * minGap * ring).toFloat(),
                            y = point.y + (sin(radians) * minGap * ring).toFloat(),
                        )
                    }
                }
                placed[zone] = candidates.firstOrNull { fits(it) } ?: point
            }
        return placed
    }

    /** Direcciones hacia el mar, en grados de pantalla (180 = oeste, y crece hacia abajo). */
    private val SEA_ANGLES = listOf(180.0, 150.0, 210.0, 120.0, 240.0, 90.0, 270.0)

    /** Puerto cuyo marcador está más cerca del toque, si está dentro de [maxDistance] píxeles. */
    fun zoneAt(
        tap: MapPoint,
        width: Float,
        height: Float,
        maxDistance: Float,
        minGap: Float = maxDistance,
        zones: List<CoastalZone> = CoastalZones.available,
    ): CoastalZone? = markerPositions(width, height, minGap, zones)
        .map { (zone, point) -> zone to hypot(point.x - tap.x, point.y - tap.y) }
        .filter { (_, distance) -> distance <= maxDistance }
        .minByOrNull { (_, distance) -> distance }
        ?.first
}
