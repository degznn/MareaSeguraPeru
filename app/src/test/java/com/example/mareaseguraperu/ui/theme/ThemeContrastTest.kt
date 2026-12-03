package com.example.mareaseguraperu.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica que los pares de texto y fondo del tema cumplan el contraste mínimo WCAG AA (4.5:1) para texto normal.
 */
class ThemeContrastTest {
    @Test
    fun `el tema claro cumple el contraste minimo`() {
        assertContrast(LightColorScheme, "claro")
    }

    @Test
    fun `el tema oscuro cumple el contraste minimo`() {
        assertContrast(DarkColorScheme, "oscuro")
    }

    @Test
    fun `los contenedores no toman el tono lila de Material y mantienen el contraste`() {
        listOf(LightColorScheme to "claro", DarkColorScheme to "oscuro").forEach { (scheme, name) ->
            listOf(
                scheme.surfaceContainerLow,
                scheme.surfaceContainer,
                scheme.surfaceContainerHigh,
                scheme.surfaceContainerHighest,
            ).forEach { container ->
                // Sin tinte lila (rojo y azul por encima del verde): papel cálido en claro, noche azulada en oscuro.
                val lilac = container.red > container.green && container.blue > container.green
                assertTrue("Tema $name: contenedor $container con tono lila", !lilac)
                assertTrue("Tema $name: texto sobre $container", contrast(scheme.onSurface, container) >= MIN_CONTRAST)
            }
        }
    }

    private fun assertContrast(scheme: ColorScheme, name: String) {
        val pairs = mapOf(
            "primary" to (scheme.onPrimary to scheme.primary),
            "primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
            "surface" to (scheme.onSurface to scheme.surface),
            "surfaceVariant" to (scheme.onSurfaceVariant to scheme.surfaceVariant),
            "primary sobre fondo" to (scheme.primary to scheme.background),
        )
        pairs.forEach { (label, colors) ->
            val ratio = contrast(colors.first, colors.second)
            assertTrue("Tema $name, $label: contraste ${"%.2f".format(ratio)}", ratio >= MIN_CONTRAST)
        }
    }

    private fun contrast(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()) + 0.05
        val darker = minOf(a.luminance(), b.luminance()) + 0.05
        return (lighter / darker).toDouble()
    }

    private companion object {
        const val MIN_CONTRAST = 4.5
    }
}
