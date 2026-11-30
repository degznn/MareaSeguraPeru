package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditionAssessment
import com.example.mareaseguraperu.domain.model.MarineConditionLevel
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience

@Composable
fun MarineDashboardScreen(viewModel: MarineViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    MarineDashboardContent(
        state = state,
        onZoneSelected = viewModel::selectZone,
        onAudienceSelected = viewModel::selectAudience,
        onToggleFavorite = viewModel::toggleSelectedFavorite,
        onRetry = viewModel::retry,
        onExplainWithAi = viewModel::explainConditions,
        onRetryCloudSync = viewModel::syncFavorites,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarineDashboardContent(
    state: MarineUiState,
    onZoneSelected: (com.example.mareaseguraperu.domain.model.CoastalZone) -> Unit,
    onAudienceSelected: (UserAudience) -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    onExplainWithAi: () -> Unit,
    onRetryCloudSync: () -> Unit,
) {
    var showFavorites by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (showFavorites) "Puertos favoritos" else "MareaSegura Perú",
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    TextButton(onClick = { showFavorites = !showFavorites }) {
                        Text(if (showFavorites) "Volver" else "Favoritos (${state.favoriteZoneIds.size})")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (showFavorites) {
            FavoritePortsContent(
                modifier = Modifier.padding(innerPadding),
                favoriteZoneIds = state.favoriteZoneIds,
                onZoneSelected = {
                    onZoneSelected(it)
                    showFavorites = false
                },
                cloudSync = state.cloudSync,
                onRetryCloudSync = onRetryCloudSync,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            if (state.audience == UserAudience.FISHER) "Planifica tu faena" else "Planifica tu visita a la playa",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(state.audience.description)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(UserAudience.entries) { audience ->
                            FilterChip(
                                selected = state.audience == audience,
                                onClick = { onAudienceSelected(audience) },
                                label = { Text(audience.label) },
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CoastalZones.available, key = { it.id }) { zone ->
                            FilterChip(
                                selected = state.selectedZone.id == zone.id,
                                onClick = { onZoneSelected(zone) },
                                label = { Text(zone.name) },
                            )
                        }
                    }
                }
                item {
                    val isFavorite = state.selectedZone.id in state.favoriteZoneIds
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            OutlinedButton(onClick = onToggleFavorite) {
                                Text(if (isFavorite) "Quitar de favoritos" else "Guardar como favorito")
                            }
                        }
                        if (state.cloudSync != CloudSyncStatus.IDLE) {
                            Text(
                                state.cloudSync.message,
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
                if (state.forecast != null && !state.isLoading && state.errorMessage == null) {
                    item { AiExplanationCard(state = state.aiExplanation, onExplain = onExplainWithAi) }
                }
                when {
                    state.isLoading -> item { LoadingContent() }
                    state.errorMessage != null -> item { ErrorContent(state.errorMessage, onRetry) }
                    state.forecast != null -> item { ForecastContent(state.forecast, state.audience) }
                }
            }
        }
    }
}

@Composable
private fun FavoritePortsContent(
    modifier: Modifier = Modifier,
    favoriteZoneIds: Set<String>,
    onZoneSelected: (com.example.mareaseguraperu.domain.model.CoastalZone) -> Unit,
    cloudSync: CloudSyncStatus,
    onRetryCloudSync: () -> Unit,
) {
    val favorites = CoastalZones.available.filter { it.id in favoriteZoneIds }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Accesos rápidos a tus puertos guardados.",
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        if (cloudSync != CloudSyncStatus.IDLE) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        cloudSync.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (cloudSync == CloudSyncStatus.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                    if (cloudSync == CloudSyncStatus.ERROR) {
                        TextButton(onClick = onRetryCloudSync) { Text("Reintentar sincronización") }
                    }
                }
            }
        }
        if (favorites.isEmpty()) {
            item {
                Text(
                    "Aún no guardaste puertos favoritos. Selecciona un puerto y pulsa “Guardar como favorito”.",
                    modifier = Modifier.padding(top = 36.dp),
                )
            }
        } else {
            items(favorites, key = { it.id }) { zone ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(zone.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(zone.region, style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = { onZoneSelected(zone) }) {
                            Text("Ver")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Consultando oleaje y viento...")
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(message)
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}

@Composable
private fun ForecastContent(forecast: MarineForecast, audience: UserAudience) {
    when (audience) {
        UserAudience.FISHER -> FishingForecastContent(forecast)
        UserAudience.BEACH_VISITOR -> BeachForecastContent(forecast)
    }
}

@Composable
private fun FishingForecastContent(forecast: MarineForecast) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${forecast.zone.name}, ${forecast.zone.region}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        FishingHourlyTable(forecast.hourly)
        FishingTidesCard(forecast.hourly)
        OfficialTidesCard()
        Text("Actualizado: ${conditions.observedAt}", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun MarineConditionSummaryCard(assessment: MarineConditionAssessment) {
    val containerColor = when (assessment.level) {
        MarineConditionLevel.LOW -> MaterialTheme.colorScheme.secondaryContainer
        MarineConditionLevel.MODERATE -> MaterialTheme.colorScheme.tertiaryContainer
        MarineConditionLevel.HIGH -> MaterialTheme.colorScheme.errorContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(assessment.level.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(assessment.level.summary, style = MaterialTheme.typography.bodyMedium)
            if (assessment.reasons.isNotEmpty()) {
                Text(
                    assessment.reasons.joinToString(separator = " · "),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                )
            }
            Text(assessment.disclaimer, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun DataCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
