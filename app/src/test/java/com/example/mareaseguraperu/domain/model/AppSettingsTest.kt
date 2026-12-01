package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSettingsTest {
    @Test
    fun `los valores por defecto son km por hora metros Mollendo y Pesca`() {
        val settings = AppSettings()

        assertEquals(WindUnit.KMH, settings.windUnit)
        assertEquals(WaveUnit.METERS, settings.waveUnit)
        assertEquals(CoastalZones.mollendo, settings.defaultZone)
        assertEquals(UserAudience.FISHER, settings.defaultAudience)
    }

    @Test
    fun `un puerto guardado que ya no existe vuelve a Mollendo`() {
        assertEquals(CoastalZones.mollendo, AppSettings(defaultZoneId = "puerto-viejo").defaultZone)
        assertEquals(CoastalZones.ilo, AppSettings(defaultZoneId = "ilo").defaultZone)
    }
}
