package com.example.mareaseguraperu.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Íconos propios de la barra inferior. Cada sección tiene dos versiones de la misma familia:
 * contorno (inactiva) y rellena (activa), con trazo de 1.75 dp y puntas redondeadas.
 * Inicio lleva un pequeño banderín en el techo: la banderola de la app también vive en la barra.
 */
object NavIcons {

    // ---------- Inicio ----------
    private fun PathBuilder.houseBody() {
        moveTo(5f, 10.2f)
        lineTo(12f, 4.5f)
        lineTo(19f, 10.2f)
        lineTo(19f, 20f)
        lineTo(5f, 20f)
        close()
    }

    private fun PathBuilder.houseDoor() {
        moveTo(10f, 20f)
        lineTo(10f, 15f)
        lineTo(14f, 15f)
        lineTo(14f, 20f)
    }

    private fun PathBuilder.roofFlag() {
        moveTo(16.5f, 7.4f)
        lineTo(16.5f, 1.8f)
        lineTo(20.5f, 3.2f)
        lineTo(16.5f, 4.6f)
    }

    val Home: ImageVector by lazy {
        build("Inicio") {
            stroke { houseBody(); houseDoor(); roofFlag() }
        }
    }

    /** Casa sin el banderín, para animar el banderín por separado. */
    val HomeBase: ImageVector by lazy { build("Inicio") { stroke { houseBody(); houseDoor() } } }

    val HomeBaseFilled: ImageVector by lazy {
        build("Inicio activo") {
            fill(evenOdd = true) {
                houseBody()
                moveTo(10f, 20f); lineTo(10f, 15f); lineTo(14f, 15f); lineTo(14f, 20f); close()
            }
            stroke { houseBody() }
        }
    }

    /** Banderín del techo. Gira desde la base del mástil: (16.5, 7.4) en la cuadrícula de 24. */
    val RoofFlag: ImageVector by lazy { build("Banderín") { stroke { roofFlag() } } }

    val RoofFlagFilled: ImageVector by lazy {
        build("Banderín activo") {
            stroke { moveTo(16.5f, 7.4f); lineTo(16.5f, 1.8f) }
            fill { moveTo(16.5f, 1.8f); lineTo(20.5f, 3.2f); lineTo(16.5f, 4.6f); close() }
        }
    }

    val HomeFilled: ImageVector by lazy {
        build("Inicio activo") {
            // La puerta queda hueca gracias a EvenOdd.
            fill(evenOdd = true) {
                houseBody()
                moveTo(10f, 20f); lineTo(10f, 15f); lineTo(14f, 15f); lineTo(14f, 20f); close()
            }
            stroke { houseBody() }
            stroke { moveTo(16.5f, 7.4f); lineTo(16.5f, 1.8f) }
            fill { moveTo(16.5f, 1.8f); lineTo(20.5f, 3.2f); lineTo(16.5f, 4.6f); close() }
        }
    }

    // ---------- Pesca ----------
    private fun PathBuilder.hull() {
        moveTo(3.5f, 14.5f); lineTo(20.5f, 14.5f); lineTo(18f, 18.5f); lineTo(6f, 18.5f); close()
    }

    private fun PathBuilder.sail() {
        moveTo(12.5f, 12f); lineTo(12.5f, 4f); lineTo(18f, 12f); close()
    }

    private fun PathBuilder.mastAndWater() {
        moveTo(11f, 14.5f); lineTo(11f, 3f)
        moveTo(2.5f, 21.5f); curveTo(5f, 20.5f, 7f, 22.5f, 9.5f, 21.5f)
        curveTo(12f, 20.5f, 14f, 22.5f, 16.5f, 21.5f)
        curveTo(19f, 20.5f, 20.5f, 22f, 21.5f, 21.5f)
    }

    val Boat: ImageVector by lazy {
        build("Pesca") { stroke { hull(); sail(); mastAndWater() } }
    }

    val BoatFilled: ImageVector by lazy {
        build("Pesca activo") {
            fill { hull(); sail() }
            stroke { hull(); sail(); mastAndWater() }
        }
    }

    // ---------- Playa ----------
    private fun PathBuilder.canopy() {
        moveTo(3f, 11f)
        curveTo(3f, 6.2f, 7f, 3f, 12f, 3f)
        curveTo(17f, 3f, 21f, 6.2f, 21f, 11f)
        close()
    }

    private fun PathBuilder.poleAndSand() {
        moveTo(12f, 11f); lineTo(12f, 19.5f)
        moveTo(4f, 21f); curveTo(9f, 19.3f, 15f, 19.3f, 20f, 21f)
    }

    val Umbrella: ImageVector by lazy {
        build("Playa") { stroke { canopy(); moveTo(12f, 3f); curveTo(9.5f, 5f, 9f, 8f, 9.5f, 11f); poleAndSand() } }
    }

    val UmbrellaFilled: ImageVector by lazy {
        build("Playa activo") {
            fill { canopy() }
            stroke { canopy(); poleAndSand() }
        }
    }

    // ---------- Favoritos ----------
    private fun PathBuilder.heart() {
        moveTo(12f, 20f)
        curveTo(5f, 15.5f, 3f, 12f, 3f, 8.8f)
        curveTo(3f, 6.2f, 5f, 4.5f, 7.4f, 4.5f)
        curveTo(9.4f, 4.5f, 11f, 5.6f, 12f, 7.2f)
        curveTo(13f, 5.6f, 14.6f, 4.5f, 16.6f, 4.5f)
        curveTo(19f, 4.5f, 21f, 6.2f, 21f, 8.8f)
        curveTo(21f, 12f, 19f, 15.5f, 12f, 20f)
        close()
    }

    val Heart: ImageVector by lazy { build("Favoritos") { stroke { heart() } } }

    val HeartFilled: ImageVector by lazy {
        build("Favoritos activo") {
            fill { heart() }
            stroke { heart() }
        }
    }

    // ---------- Ajustes ----------
    private fun PathBuilder.sliderLines() {
        moveTo(4f, 7f); lineTo(7f, 7f)
        moveTo(11f, 7f); lineTo(20f, 7f)
        moveTo(4f, 17f); lineTo(13f, 17f)
        moveTo(17f, 17f); lineTo(20f, 17f)
    }

    private fun PathBuilder.knob(cx: Float, cy: Float) {
        moveTo(cx + 2f, cy)
        arcTo(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx - 2f, y1 = cy)
        arcTo(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx + 2f, y1 = cy)
        close()
    }

    val Sliders: ImageVector by lazy {
        build("Ajustes") { stroke { sliderLines(); knob(9f, 7f); knob(15f, 17f) } }
    }

    val SlidersFilled: ImageVector by lazy {
        build("Ajustes activo") {
            fill { knob(9f, 7f); knob(15f, 17f) }
            stroke { sliderLines(); knob(9f, 7f); knob(15f, 17f) }
        }
    }

    /** Solo las líneas de los deslizadores, para mover las perillas aparte. */
    val SliderLines: ImageVector by lazy {
        build("Ajustes") { stroke { moveTo(4f, 7f); lineTo(20f, 7f); moveTo(4f, 17f); lineTo(20f, 17f) } }
    }

    val KnobTop: ImageVector by lazy { build("Perilla") { stroke { knob(9f, 7f) } } }
    val KnobTopFilled: ImageVector by lazy { build("Perilla") { fill { knob(9f, 7f) }; stroke { knob(9f, 7f) } } }
    val KnobBottom: ImageVector by lazy { build("Perilla") { stroke { knob(15f, 17f) } } }
    val KnobBottomFilled: ImageVector by lazy { build("Perilla") { fill { knob(15f, 17f) }; stroke { knob(15f, 17f) } } }

    // ---------- Construcción ----------
    private class Layers(val builder: ImageVector.Builder) {
        fun stroke(block: PathBuilder.() -> Unit) {
            builder.path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }

        fun fill(evenOdd: Boolean = false, block: PathBuilder.() -> Unit) {
            builder.path(
                fill = SolidColor(Color.Black),
                pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
                pathBuilder = block,
            )
        }
    }

    private fun build(name: String, block: Layers.() -> Unit): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        Layers(builder).block()
        return builder.build()
    }
}
