package com.example.mareaseguraperu.ui.navigation

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.ui.common.NavIcons
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ícono de la barra con movimiento al seleccionarlo: un pequeño "pop" y un gesto propio de cada sección
 * (el banderín ondea, el bote se mece, la sombrilla se abre, el corazón late, las perillas se deslizan).
 * Solo se mueve al tocar; el único bucle es una brisa muy leve en el banderín de Inicio cada pocos segundos.
 * Si el teléfono tiene las animaciones desactivadas, el ícono queda quieto.
 */
@Composable
internal fun AnimatedNavIcon(destination: AppDestination, selected: Boolean, contentDescription: String?) {
    val motionEnabled = rememberMotionEnabled()
    val pop = remember { Animatable(1f) }
    val gesture = remember { Animatable(0f) }

    LaunchedEffect(selected) {
        if (!selected || !motionEnabled) {
            gesture.snapTo(0f)
            return@LaunchedEffect
        }
        launch {
            pop.snapTo(0.55f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow))
        }
        // Gesto: va de 1 a 0 con rebote; cada ícono lo traduce a su propio movimiento.
        gesture.snapTo(1f)
        gesture.animateTo(0f, spring(dampingRatio = 0.18f, stiffness = Spring.StiffnessLow))
        // Brisa en el banderín de Inicio mientras esté activo: casi imperceptible y espaciada.
        if (destination == AppDestination.HOME) {
            while (true) {
                delay(BREEZE_PAUSE_MS)
                gesture.animateTo(0.5f, tween(240))
                gesture.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessVeryLow))
            }
        }
    }

    val g = gesture.value
    val scale = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }
    val bottomPivot = TransformOrigin(0.5f, 0.9f)

    when (destination) {
        AppDestination.HOME -> Box(modifier = scale.size(24.dp)) {
            Icon(if (selected) NavIcons.HomeBaseFilled else NavIcons.HomeBase, contentDescription = contentDescription)
            Icon(
                if (selected) NavIcons.RoofFlagFilled else NavIcons.RoofFlag,
                contentDescription = null,
                // Gira desde la base del mástil, como una bandera con viento.
                modifier = Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(16.5f / 24f, 7.4f / 24f)
                    rotationZ = -38f * g
                    scaleX = 1f - 0.4f * g
                },
            )
        }
        AppDestination.FISHING -> NavGlyph(
            icon = if (selected) destination.selectedIcon else destination.icon,
            contentDescription = contentDescription,
            modifier = scale.graphicsLayer { transformOrigin = bottomPivot; rotationZ = 28f * g },
        )
        AppDestination.BEACH -> NavGlyph(
            icon = if (selected) destination.selectedIcon else destination.icon,
            contentDescription = contentDescription,
            modifier = scale.graphicsLayer { transformOrigin = bottomPivot; rotationZ = -45f * g },
        )
        AppDestination.FAVORITES -> NavGlyph(
            icon = if (selected) destination.selectedIcon else destination.icon,
            contentDescription = contentDescription,
            modifier = scale.graphicsLayer { scaleX = 1f + 0.55f * g; scaleY = 1f + 0.55f * g },
        )
        AppDestination.SETTINGS -> Box(modifier = scale.size(24.dp)) {
            Icon(NavIcons.SliderLines, contentDescription = contentDescription)
            Icon(
                if (selected) NavIcons.KnobTopFilled else NavIcons.KnobTop,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { translationX = 10.dp.toPx() * g },
            )
            Icon(
                if (selected) NavIcons.KnobBottomFilled else NavIcons.KnobBottom,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { translationX = -10.dp.toPx() * g },
            )
        }
    }
}

@Composable
private fun NavGlyph(icon: ImageVector, contentDescription: String?, modifier: Modifier) {
    Icon(icon, contentDescription = contentDescription, modifier = modifier)
}

/** Respeta "Quitar animaciones" de Android: con la escala en 0 no se mueve nada. */
@Composable
private fun rememberMotionEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}

private const val BREEZE_PAUSE_MS = 4500L
