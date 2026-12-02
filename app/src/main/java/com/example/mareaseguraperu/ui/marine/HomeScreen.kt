package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastShareText
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.domain.model.ZoneMapLink
import com.example.mareaseguraperu.ui.common.ExploreAction
import com.example.mareaseguraperu.ui.common.ExploreRow
import com.example.mareaseguraperu.ui.common.ImageCard
import com.example.mareaseguraperu.ui.common.MarineIcons
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.StatTile
import com.example.mareaseguraperu.ui.common.asLiveStatus
import com.example.mareaseguraperu.ui.common.openMap
import com.example.mareaseguraperu.ui.common.paddedItem
import com.example.mareaseguraperu.ui.common.shareText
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
    onOpenFavorites: () -> Unit = {},
    onSaveAlert: (maxWaveMeters: Double?, maxWindKmh: Double?) -> Unit,
    onRemoveAlert: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryNotices: () -> Unit = {},
) {
    RefreshableContent(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                PhotoHeader(
                    photo = R.drawable.photo_header_ocean,
                    title = stringResource(R.string.home_title),
                    subtitle = stringResource(R.string.home_subtitle),
                    eyebrow = stringResource(R.string.app_name),
                )
            }
            paddedItem {
                val context = LocalContext.current
                ExploreRow(
                    actions = listOf(
                        ExploreAction(Icons.AutoMirrored.Filled.List, stringResource(R.string.nav_fishing), onOpenFishing),
                        ExploreAction(MarineIcons.Beach, stringResource(R.string.nav_beach), onOpenBeach),
                        ExploreAction(Icons.Default.Favorite, stringResource(R.string.nav_favorites), onOpenFavorites),
                        ExploreAction(Icons.Default.LocationOn, stringResource(R.string.open_map_short)) {
                            context.openMap(ZoneMapLink.geoUri(state.selectedZone))
                        },
                    ),
                )
            }
            paddedItem {
                ZoneSelector(selectedZone = state.selectedZone, onZoneSelected = onZoneSelected, showSearch = true)
            }
            paddedItem {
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
            paddedItem {
                PortNoticesCard(zoneName = state.selectedZone.name, state = state.notices, onRetry = onRetryNotices)
            }
            paddedItem {
                FavoriteToggle(state = state, onToggleFavorite = onToggleFavorite)
            }
            paddedItem {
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
        }
    }
}

@Composable
private fun FavoriteToggle(state: MarineUiState, onToggleFavorite: () -> Unit) {
    val isFavorite = state.selectedZone.id in state.favoriteZoneIds
    val favoriteState = stringResource(if (isFavorite) R.string.home_favorite_saved else R.string.home_favorite_not_saved)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        OutlinedButton(
            onClick = onToggleFavorite,
            modifier = Modifier.semantics {
                stateDescription = favoriteState
            },
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(if (isFavorite) R.string.home_favorite_remove else R.string.home_favorite_add))
        }
        if (state.cloudSync != CloudSyncStatus.IDLE) {
            Text(
                state.cloudSync.messageFor(signedIn = state.account != null),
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                icon = MarineIcons.Wave,
                value = UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit),
                label = stringResource(R.string.home_wave),
                modifier = Modifier.weight(1f),
            )
            StatTile(
                icon = MarineIcons.Period,
                value = "${conditions.wavePeriodSeconds.oneDecimal()} s",
                label = stringResource(R.string.home_period),
                modifier = Modifier.weight(1f),
            )
            StatTile(
                icon = MarineIcons.Wind,
                value = UnitFormatter.windText(conditions.windSpeedKmh, settings.windUnit),
                label = stringResource(R.string.home_wind_from, CompassDirection.fromDegrees(conditions.windDirectionDegrees)),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShareForecastButton(forecast = forecast, settings = settings)
            MapButton(zone = forecast.zone)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ImageCard(
                photo = R.drawable.photo_fishing_boat,
                photoAlignment = Alignment.BottomCenter,
                title = stringResource(R.string.home_open_fishing),
                subtitle = stringResource(R.string.home_open_fishing_hint),
                onClick = onOpenFishing,
                modifier = Modifier.weight(1f),
            )
            ImageCard(
                photo = R.drawable.photo_beach_aerial,
                title = stringResource(R.string.home_open_beach),
                subtitle = stringResource(R.string.home_open_beach_hint),
                onClick = onOpenBeach,
                modifier = Modifier.weight(1f),
            )
        }
        Text(stringResource(R.string.forecast_updated, ForecastTime.readable(conditions.observedAt)), style = MaterialTheme.typography.bodySmall)
    }
}

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)

/** Comparte el resumen del pronóstico como texto con otras apps. */
@Composable
internal fun ShareForecastButton(forecast: MarineForecast, settings: AppSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val title = stringResource(R.string.share_forecast_title, forecast.zone.name)
    OutlinedButton(
        onClick = { context.shareText(ForecastShareText.build(forecast, settings), title) },
        modifier = modifier,
    ) {
        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.share_forecast))
    }
}

/** Abre el puerto en la app de mapas para ubicar la zona del pronóstico. */
@Composable
private fun MapButton(zone: CoastalZone) {
    val context = LocalContext.current
    OutlinedButton(onClick = { context.openMap(ZoneMapLink.geoUri(zone)) }) {
        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.open_map))
    }
}
