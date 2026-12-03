package com.example.mareaseguraperu.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Encabezado con foto a todo el ancho, degradado oscuro para que el texto blanco cumpla contraste AA
 * y borde inferior ondulado. La foto es decorativa: TalkBack lee solo el título y el subtítulo.
 */
@Composable
fun PhotoHeader(
    @DrawableRes photo: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    height: Dp = 240.dp,
    photoAlignment: Alignment = Alignment.Center,
    /** Acción opcional arriba a la derecha, como el corazón de favorito en Inicio. */
    action: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(WaveBottomShape()),
    ) {
        Image(
            painter = painterResource(photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = photoAlignment,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        // Capa más oscura en la zona del texto: también fotos con cielo claro cumplen contraste AA.
                        0f to Color.Black.copy(alpha = 0.5f),
                        0.4f to Color.Black.copy(alpha = 0.4f),
                        1f to Color.Black.copy(alpha = 0.8f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 36.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    eyebrow.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.weight(1f),
                )
                action?.invoke()
            }
            Box(modifier = Modifier.weight(1f))
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.asHeading(),
            )
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White)
        }
    }
}

/**
 * Ítem de lista con el margen lateral habitual; el encabezado con foto usa `item` normal para ocupar todo el ancho.
 */
fun LazyListScope.paddedItem(key: Any? = null, content: @Composable LazyItemScope.() -> Unit) {
    item(key = key) {
        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.TopStart) {
            content()
        }
    }
}
