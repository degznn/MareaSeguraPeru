package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ZoneMapLinkTest {
    @Test
    fun `arma un enlace geo con coordenadas y nombre del puerto`() {
        val zone = CoastalZones.mollendo
        val lat = String.format(Locale.US, "%.4f", zone.latitude)
        val lon = String.format(Locale.US, "%.4f", zone.longitude)

        assertEquals("geo:$lat,$lon?q=$lat,$lon(Mollendo%2C%20Arequipa)", ZoneMapLink.geoUri(zone))
    }

    @Test
    fun `los acentos del nombre se codifican`() {
        val zone = CoastalZones.mollendo.copy(name = "Puerto Tambó", region = "Arequipa")

        assertEquals(true, ZoneMapLink.geoUri(zone).endsWith("(Puerto%20Tamb%C3%B3%2C%20Arequipa)"))
    }
}
