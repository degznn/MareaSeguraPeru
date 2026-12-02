package com.example.mareaseguraperu.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Íconos propios de 24 dp (trazo de 2 dp) para ola, período y viento, que no vienen en material-icons-core.
 */
object MarineIcons {
    val Wave: ImageVector by lazy {
        icon("Ola") {
            moveTo(2f, 15f)
            curveTo(5f, 15f, 5f, 11f, 8f, 11f)
            curveTo(11f, 11f, 11f, 15f, 14f, 15f)
            curveTo(17f, 15f, 17f, 11f, 20f, 11f)
            lineTo(22f, 11f)
            moveTo(2f, 20f)
            curveTo(5f, 20f, 5f, 16f, 8f, 16f)
            curveTo(11f, 16f, 11f, 20f, 14f, 20f)
            curveTo(17f, 20f, 17f, 16f, 20f, 16f)
            lineTo(22f, 16f)
            moveTo(6f, 8f)
            curveTo(8f, 4f, 13f, 3f, 16f, 6f)
        }
    }

    val Period: ImageVector by lazy {
        icon("Período") {
            // Reloj: círculo y agujas.
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 11.99f, y1 = 3f)
            moveTo(12f, 7f)
            lineTo(12f, 12f)
            lineTo(15.5f, 14f)
        }
    }

    val Wind: ImageVector by lazy {
        icon("Viento") {
            moveTo(3f, 9f)
            lineTo(14f, 9f)
            curveTo(16.5f, 9f, 17f, 5f, 14.5f, 5f)
            moveTo(3f, 13f)
            lineTo(18f, 13f)
            curveTo(21f, 13f, 21.5f, 17.5f, 18.5f, 17.5f)
            moveTo(3f, 17f)
            lineTo(10f, 17f)
        }
    }

    private fun icon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        ).build()
}
