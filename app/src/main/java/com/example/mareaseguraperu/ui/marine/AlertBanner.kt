package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AlertEvaluator
import com.example.mareaseguraperu.domain.model.AlertMessage
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Aviso visible cuando el pronóstico del puerto supera el umbral personal guardado.
 */
@Composable
internal fun AlertBanner(state: MarineUiState, forecast: MarineForecast, modifier: Modifier = Modifier) {
    val alert = state.alerts[forecast.zone.id] ?: return
    val hits = AlertEvaluator.check(alert, forecast)
    val message = AlertMessage.summary(hits, state.settings.windUnit, state.settings.waveUnit) ?: return

    // Foto de una ola con capa oscura: el texto blanco mantiene contraste AA sobre cualquier zona de la imagen.
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Box(modifier = Modifier.height(IntrinsicSize.Min)) {
            Image(
                painter = painterResource(R.drawable.photo_big_wave),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.65f)))
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.asLiveStatus(),
                )
            }
        }
    }
}
