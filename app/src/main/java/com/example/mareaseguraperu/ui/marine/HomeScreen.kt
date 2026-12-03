package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.BeachGuide
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastShareText
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.domain.model.ZoneMapLink
import com.example.mareaseguraperu.ui.common.MarineIcons
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.asLiveStatus
import com.example.mareaseguraperu.ui.common.enterAnimation
import com.example.mareaseguraperu.ui.common.openMap
import com.example.mareaseguraperu.ui.common.paddedItem
import com.example.mareaseguraperu.ui.common.shareText
import com.example.mareaseguraperu.ui.theme.SeaIntensityHigh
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
    onOpenMap: () -> Unit = {},
) {
    RefreshableContent(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // El puerto elegido es el título; el corazón de favorito vive en el encabezado.
            // Pesca, Playa y Favoritos ya están en la barra inferior, así que no se repiten aquí.
            item {
                PhotoHeader(
                    photo = R.drawable.photo_header_ocean,
                    title = state.selectedZone.name,
                    subtitle = stringResource(R.string.home_header_subtitle, state.selectedZone.region),
                    eyebrow = stringResource(R.string.app_name),
                    action = { FavoriteHeartButton(state = state, onToggleFavorite = onToggleFavorite) },
                )
            }
            paddedItem {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ZoneSelector(selectedZone = state.selectedZone, onZoneSelected = onZoneSelected, showSearch = true)
                    TextButton(onClick = onOpenMap) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.home_open_port_map))
                    }
                }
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

/** Corazón sobre la foto: lleno si el puerto está en favoritos. */
@Composable
private fun FavoriteHeartButton(state: MarineUiState, onToggleFavorite: () -> Unit) {
    val isFavorite = state.selectedZone.id in state.favoriteZoneIds
    val favoriteState = stringResource(if (isFavorite) R.string.home_favorite_saved else R.string.home_favorite_not_saved)
    val label = stringResource(if (isFavorite) R.string.home_favorite_remove else R.string.home_favorite_add)
    // Pequeño latido al guardar o quitar el favorito.
    val beat = remember { Animatable(1f) }
    LaunchedEffect(isFavorite) {
        beat.snapTo(0.7f)
        beat.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    FilledTonalIconButton(
        onClick = onToggleFavorite,
        modifier = Modifier
            .graphicsLayer { scaleX = beat.value; scaleY = beat.value }
            .semantics { stateDescription = favoriteState },
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Color.Black.copy(alpha = 0.35f)),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = label,
            tint = if (isFavorite) SeaIntensityHigh else Color.White,
        )
    }
}

/** Estado de la sincronización con la nube, solo cuando hay algo que contar. */
@Composable
private fun CloudSyncLine(state: MarineUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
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

@OptIn(ExperimentalLayoutApi::class)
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
        AlertBanner(state = state, forecast = forecast)
        // Semáforo igual que en Pesca y Playa: estado en dos palabras y los motivos en una línea.
        val assessment = MarineConditionEvaluator.evaluate(conditions)
        val mood = BeachGuide.mood(conditions)
        SeaVerdictCard(mood.color(), mood.word(), mood.title, assessment.headline, modifier = Modifier.enterAnimation(0))
        // La ola es el dato protagonista: cifra grande; período y viento al lado. FlowRow baja la columna si la letra es grande.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            itemVerticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth().enterAnimation(1),
        ) {
            BigStat(
                value = UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit).substringBefore(" "),
                unit = stringResource(R.string.home_wave_big_unit, UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit).substringAfter(" ")),
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                SmallStat("${conditions.wavePeriodSeconds.oneDecimal()} s", stringResource(R.string.home_period))
                SmallStat(
                    UnitFormatter.windText(conditions.windSpeedKmh, settings.windUnit),
                    stringResource(R.string.home_wind_from, CompassDirection.fromDegrees(conditions.windDirectionDegrees)),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        // Dos botones del mismo ancho: no se salen de la pantalla con letra grande.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShareForecastButton(forecast = forecast, settings = settings, modifier = Modifier.weight(1f))
            MapButton(zone = forecast.zone, modifier = Modifier.weight(1f))
        }
        Text(
            stringResource(R.string.forecast_updated, ForecastTime.readable(conditions.observedAt)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CloudSyncLine(state)
    }
}

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)

/** Cifra protagonista: 72 sp en la fuente de títulos, con la unidad debajo. */
@Composable
private fun BigStat(value: String, unit: String) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(value, style = MaterialTheme.typography.displayLarge)
        Text(unit, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Dato secundario: cifra mediana y etiqueta pequeña. */
@Composable
private fun SmallStat(value: String, label: String) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Comparte el resumen del pronóstico como texto con otras apps. */
@Composable
internal fun ShareForecastButton(forecast: MarineForecast, settings: AppSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val title = stringResource(R.string.share_forecast_title, forecast.zone.name)
    Button(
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
private fun MapButton(zone: CoastalZone, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(onClick = { context.openMap(ZoneMapLink.geoUri(zone)) }, modifier = modifier) {
        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.open_map))
    }
}
