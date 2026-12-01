package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus
import java.util.Locale

/**
 * Pestaña Inicio: elección del puerto, favorito y resumen de las condiciones actuales.
 */
@Composable
internal fun HomeScreen(
    state: MarineUiState,
    onZoneSelected: (CoastalZone) -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onOpenFishing: () -> Unit,
    onOpenBeach: () -> Unit,
    onSaveAlert: (maxWaveMeters: Double?, maxWindKmh: Double?) -> Unit,
    onRemoveAlert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefreshableContent(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Condiciones del mar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
                    Text("Elige un puerto para ver oleaje, viento y mareas referenciales.")
                }
            }
            item {
                ZoneSelector(selectedZone = state.selectedZone, onZoneSelected = onZoneSelected)
            }
            item {
                FavoriteToggle(state = state, onToggleFavorite = onToggleFavorite)
            }
            item {
                AlertEditorCard(
                    zoneId = state.selectedZone.id,
                    zoneName = state.selectedZone.name,
                    alert = state.alerts[state.selectedZone.id],
                    settings = state.settings,
                    errorMessage = state.alertError,
                    onSave = onSaveAlert,
                    onRemove = onRemoveAlert,
                )
            }
            item {
                ForecastStateContent(state = state, onRetry = onRetry) { forecast ->
                    HomeSummary(
                        state = state,
                        forecast = forecast,
                        settings = state.settings,
                        onOpenFishing = onOpenFishing,
                        onOpenBeach = onOpenBeach,
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteToggle(state: MarineUiState, onToggleFavorite: () -> Unit) {
    val isFavorite = state.selectedZone.id in state.favoriteZoneIds
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        OutlinedButton(
            onClick = onToggleFavorite,
            modifier = Modifier.semantics {
                stateDescription = if (isFavorite) "Guardado en favoritos" else "No guardado en favoritos"
            },
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isFavorite) "Quitar de favoritos" else "Guardar como favorito")
        }
        if (state.cloudSync != CloudSyncStatus.IDLE) {
            Text(
                state.cloudSync.message,
                modifier = Modifier.asLiveStatus(),
                style = MaterialTheme.typography.bodySmall,
                color = if (state.cloudSync == CloudSyncStatus.ERROR) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
        }
    }
}

@Composable
private fun HomeSummary(
    state: MarineUiState,
    forecast: MarineForecast,
    settings: AppSettings,
    onOpenFishing: () -> Unit,
    onOpenBeach: () -> Unit,
) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${forecast.zone.name}, ${forecast.zone.region}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        AlertBanner(state = state, forecast = forecast)
        MarineConditionSummaryCard(MarineConditionEvaluator.evaluate(conditions))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DataCard(
                label = "Oleaje",
                value = UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit),
                modifier = Modifier.weight(1f),
            )
            DataCard(
                label = "Período",
                value = "${conditions.wavePeriodSeconds.oneDecimal()} s",
                modifier = Modifier.weight(1f),
            )
        }
        DataCard(
            label = "Viento del ${CompassDirection.fromDegrees(conditions.windDirectionDegrees)}",
            value = UnitFormatter.windText(conditions.windSpeedKmh, settings.windUnit),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onOpenFishing, modifier = Modifier.weight(1f)) { Text("Ver Pesca") }
            OutlinedButton(onClick = onOpenBeach, modifier = Modifier.weight(1f)) { Text("Ver Playa") }
        }
        Text("Actualizado: ${ForecastTime.readable(conditions.observedAt)}", style = MaterialTheme.typography.bodySmall)
    }
}

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
