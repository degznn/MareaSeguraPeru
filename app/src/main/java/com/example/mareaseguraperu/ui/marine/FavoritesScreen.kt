package com.example.mareaseguraperu.ui.marine

import androidx.compose.material3.CardDefaults
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.BeachGuide
import com.example.mareaseguraperu.domain.model.FavoriteOrder
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.ui.common.Banderola
import com.example.mareaseguraperu.ui.theme.SeaIntensityLow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.asLiveStatus
import com.example.mareaseguraperu.ui.common.paddedItem

/**
 * Lista de puertos guardados como favoritos, con el estado de su copia en la nube.
 */
@Composable
internal fun FavoritesScreen(
    favoriteZoneIds: Set<String>,
    cloudSync: CloudSyncStatus,
    signedIn: Boolean = false,
    alertZoneIds: Set<String> = emptySet(),
    conditions: Map<String, MarineConditions> = emptyMap(),
    waveUnit: WaveUnit = WaveUnit.METERS,
    onZoneSelected: (CoastalZone) -> Unit,
    onRetryCloudSync: () -> Unit,
    onRemoveFavorite: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var order by rememberSaveable { mutableStateOf(FavoriteOrder.CALMEST) }
    val favorites = order.sort(CoastalZones.available.filter { it.id in favoriteZoneIds }, conditions)
    // "Mejor hoy" solo tiene sentido al comparar varios puertos ya cargados.
    val bestId = favorites.firstOrNull()?.id?.takeIf { order == FavoriteOrder.CALMEST && favorites.count { it.id in conditions } > 1 && it in conditions }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PhotoHeader(
                photo = R.drawable.photo_lifeguard_tower,
                title = stringResource(R.string.nav_favorites),
                subtitle = stringResource(R.string.favorites_intro),
                height = 200.dp,
            )
        }
        if (cloudSync != CloudSyncStatus.IDLE) {
            paddedItem {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        cloudSync.messageFor(signedIn),
                        modifier = Modifier.asLiveStatus(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (cloudSync == CloudSyncStatus.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                    if (cloudSync == CloudSyncStatus.ERROR) {
                        TextButton(onClick = onRetryCloudSync) { Text(stringResource(R.string.favorites_retry_sync)) }
                    }
                }
            }
        }
        if (favorites.isEmpty()) {
            item { EmptyFavorites() }
        } else {
            if (favorites.size > 1) {
                paddedItem {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FavoriteOrder.entries.forEach { option ->
                            FilterChip(
                                selected = order == option,
                                onClick = { order = option },
                                label = { Text(option.label) },
                            )
                        }
                    }
                }
            }
            items(favorites, key = { it.id }) { zone ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                val openDescription = stringResource(R.string.favorites_open_description, zone.name)
                val removeLabel = stringResource(R.string.favorites_remove)
                val dismissState = rememberSwipeToDismissBoxState()
                // Deslizar quita el favorito; TalkBack ofrece la misma acción en su menú de acciones.
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        // Solo al deslizar: así el rojo no asoma por los bordes de la tarjeta en reposo.
                        if (dismissState.dismissDirection != SwipeToDismissBoxValue.Settled) RemoveBackground()
                    },
                    onDismiss = { onRemoveFavorite(zone.id) },
                    modifier = Modifier.semantics {
                        customActions = listOf(
                            CustomAccessibilityAction(removeLabel) {
                                onRemoveFavorite(zone.id)
                                true
                            },
                        )
                    },
                ) {
                    // Toda la tarjeta abre el puerto; la flecha indica que se puede tocar.
                    Card(
                        onClick = { onZoneSelected(zone) },
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = openDescription },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val current = conditions[zone.id]
                            val mood = current?.let { BeachGuide.mood(it) }
                            if (mood != null) {
                                Banderola(color = mood.color(), stateWord = mood.word(), showLabel = false, width = 30.dp)
                                Spacer(Modifier.width(14.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                if (zone.id == bestId) {
                                    Text(
                                        stringResource(R.string.favorites_best_today).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SeaIntensityLow,
                                        letterSpacing = 0.9.sp,
                                    )
                                }
                                Text(zone.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(zone.region, style = MaterialTheme.typography.bodyMedium)
                                if (zone.id in alertZoneIds) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Notifications,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            stringResource(R.string.favorites_with_alert),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                            if (current != null && mood != null) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        UnitFormatter.waveText(current.waveHeightMeters, waveUnit),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(mood.word(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                Text("…", style = MaterialTheme.typography.titleLarge)
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(R.string.favorites_empty_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.favorites_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RemoveBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.large)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
    }
}
