package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.AlertEvaluator
import com.example.mareaseguraperu.domain.model.AlertMessage
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Aviso visible cuando el pronóstico del puerto supera el umbral personal guardado.
 * Usa el color de error del tema para que se distinga de inmediato del resto de tarjetas.
 */
@Composable
internal fun AlertBanner(state: MarineUiState, forecast: MarineForecast, modifier: Modifier = Modifier) {
    val alert = state.alerts[forecast.zone.id] ?: return
    val hits = AlertEvaluator.check(alert, forecast)
    val message = AlertMessage.summary(hits, state.settings.windUnit, state.settings.waveUnit) ?: return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Default.Notifications, contentDescription = null)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.asLiveStatus(),
            )
        }
    }
}
