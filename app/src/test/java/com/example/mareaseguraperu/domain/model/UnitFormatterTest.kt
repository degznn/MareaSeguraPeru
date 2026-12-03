package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitFormatterTest {
    @Test
    fun `convierte kilometros por hora a nudos`() {
        assertEquals(10.0, UnitFormatter.wind(18.52, WindUnit.KNOTS), 0.001)
        assertEquals(18.52, UnitFormatter.wind(18.52, WindUnit.KMH), 0.001)
    }

    @Test
    fun `convierte metros a pies`() {
        assertEquals(1.0, UnitFormatter.wave(0.3048, WaveUnit.FEET), 0.001)
        assertEquals(2.0, UnitFormatter.wave(2.0, WaveUnit.METERS), 0.001)
    }

    @Test
    fun `formatea con un decimal y el simbolo de la unidad`() {
        assertEquals("8.1 kn", UnitFormatter.windText(15.0, WindUnit.KNOTS))
        assertEquals("15.0 km/h", UnitFormatter.windText(15.0, WindUnit.KMH))
        assertEquals("4.9 ft", UnitFormatter.waveText(1.5, WaveUnit.FEET))
        assertEquals("1.5 m", UnitFormatter.waveText(1.5, WaveUnit.METERS))
    }

    @Test
    fun `formatos cortos para la tabla`() {
        assertEquals("13", UnitFormatter.windShort(25.0, WindUnit.KNOTS))
        assertEquals("6.6", UnitFormatter.waveShort(2.0, WaveUnit.FEET))
    }

    @Test
    fun `la ola no se redondea hasta cruzar un umbral`() {
        // 1.96 m es oleaje moderado: mostrar "2.0" haría pensar que ya es alto.
        assertEquals("1.96 m", UnitFormatter.waveText(1.96, WaveUnit.METERS))
        assertEquals("0.97", UnitFormatter.waveShort(0.97, WaveUnit.METERS))
        // Lejos de los umbrales sigue con un decimal.
        assertEquals("1.7 m", UnitFormatter.waveText(1.74, WaveUnit.METERS))
        assertEquals("2.0 m", UnitFormatter.waveText(2.0, WaveUnit.METERS))
        assertEquals("2.1 m", UnitFormatter.waveText(2.06, WaveUnit.METERS))
    }
}
