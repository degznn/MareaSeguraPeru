package com.example.mareaseguraperu.ui.common

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Rectángulo cuyo borde inferior es una ola suave: da a los encabezados con foto un corte marino.
 *
 * @param waveHeight alto de la ola en el borde inferior.
 * @param waves cantidad de crestas a lo ancho.
 */
class WaveBottomShape(
    private val waveHeight: Dp = 24.dp,
    private val waves: Int = 2,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val amplitude = with(density) { waveHeight.toPx() }.coerceAtMost(size.height / 2f)
        val baseline = size.height - amplitude
        val segment = size.width / (waves * 2)
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, baseline)
            var x = size.width
            repeat(waves * 2) { index ->
                // Alterna crestas y valles con curvas suaves de derecha a izquierda.
                val controlY = if (index % 2 == 0) size.height else baseline - amplitude / 2f
                quadraticTo(x - segment / 2f, controlY, x - segment, baseline)
                x -= segment
            }
            lineTo(0f, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}
