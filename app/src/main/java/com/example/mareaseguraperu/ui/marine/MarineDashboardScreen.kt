package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import java.util.Locale

@Composable
fun MarineDashboardScreen(viewModel: MarineViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    MarineDashboardContent(
        state = state,
        onZoneSelected = viewModel::selectZone,
        onRetry = viewModel::retry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarineDashboardContent(
    state: MarineUiState,
    onZoneSelected: (com.example.mareaseguraperu.domain.model.CoastalZone) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("MareaSegura Perú", fontWeight = FontWeight.Bold) }) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Condiciones marítimas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Consulta referencial para puertos del litoral peruano.")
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
            when {
                state.isLoading -> item { LoadingContent() }
                state.errorMessage != null -> item { ErrorContent(state.errorMessage, onRetry) }
                state.forecast != null -> item { ForecastContent(state.forecast) }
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
private fun ForecastContent(forecast: MarineForecast) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${forecast.zone.name}, ${forecast.zone.region}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        DataCard("Altura de ola", "${conditions.waveHeightMeters.oneDecimal()} m")
        DataCard("Período de ola", "${conditions.wavePeriodSeconds.oneDecimal()} s")
        DataCard("Dirección del oleaje", "${conditions.waveDirectionDegrees}°")
        DataCard("Velocidad del viento", "${conditions.windSpeedKmh.oneDecimal()} km/h")
        DataCard("Dirección del viento", "${conditions.windDirectionDegrees}°")
        Text("Actualizado: ${conditions.observedAt}", style = MaterialTheme.typography.bodySmall)
        Text("Pronóstico de las próximas ${forecast.hourly.size} horas disponible.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DataCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
