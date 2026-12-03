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

    /** Sol sobre el horizonte del mar: distingue Playa del ícono de ubicación del mapa. */
    val Beach: ImageVector by lazy {
        icon("Playa") {
            moveTo(7f, 14f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 17f, y1 = 14f)
            moveTo(12f, 3f)
            lineTo(12f, 5f)
            moveTo(4.5f, 6.5f)
            lineTo(6f, 8f)
            moveTo(19.5f, 6.5f)
            lineTo(18f, 8f)
            moveTo(2f, 14f)
            lineTo(22f, 14f)
            moveTo(3f, 18f)
            curveTo(5f, 18f, 5f, 16.5f, 7.5f, 16.5f)
            curveTo(10f, 16.5f, 10f, 18f, 12f, 18f)
            curveTo(14f, 18f, 14f, 16.5f, 16.5f, 16.5f)
            curveTo(19f, 16.5f, 19f, 18f, 21f, 18f)
        }
    }

    /** Bote con vela sobre el agua: identifica Pesca mejor que una lista genérica. */
    val Boat: ImageVector by lazy {
        icon("Pesca") {
            // Casco
            moveTo(3f, 15f)
            lineTo(21f, 15f)
            lineTo(18f, 19f)
            lineTo(6f, 19f)
            close()
            // Mástil y vela
            moveTo(12f, 15f)
            lineTo(12f, 3f)
            lineTo(18f, 12f)
            lineTo(12f, 12f)
            // Agua
            moveTo(2f, 22f)
            curveTo(4f, 22f, 4f, 21f, 6f, 21f)
            curveTo(8f, 21f, 8f, 22f, 10f, 22f)
            curveTo(12f, 22f, 12f, 21f, 14f, 21f)
            curveTo(16f, 21f, 16f, 22f, 18f, 22f)
            curveTo(20f, 22f, 20f, 21f, 22f, 21f)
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
