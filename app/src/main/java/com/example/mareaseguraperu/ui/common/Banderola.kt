package com.example.mareaseguraperu.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Banderola: identidad de MareaSegura. Muestra el estado REFERENCIAL del mar que ya calcula la app
 * (tranquilo, picado o bravo) con un banderín de color. No es una bandera oficial ni autoriza entrar al mar,
 * por eso siempre va acompañada de texto: su propia etiqueta o el título que tiene al lado.
 */
@Composable
fun Banderola(
    color: Color,
    stateWord: String,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    width: Dp = 44.dp,
) {
    // Mástil gris que se ve tanto sobre papel como sobre tinta.
    val poleColor = MaterialTheme.colorScheme.outline
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = stateWord },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.size(width, width * (40f / 44f))) {
            val sx = size.width / 44f
            val sy = size.height / 40f
            drawRoundRect(
                color = poleColor,
                topLeft = Offset.Zero,
                size = Size(3f * sx, size.height),
                cornerRadius = CornerRadius(1.5f * sx),
            )
            val pennant = Path().apply {
                moveTo(3f * sx, 3f * sy)
                quadraticTo(24f * sx, 6f * sy, 42f * sx, 13f * sy)
                quadraticTo(44f * sx, 14f * sy, 42f * sx, 15f * sy)
                quadraticTo(24f * sx, 22f * sy, 3f * sx, 25f * sy)
                close()
            }
            drawPath(pennant, color)
        }
        if (showLabel) {
            Text(
                stateWord.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
            )
        }
    }
}
