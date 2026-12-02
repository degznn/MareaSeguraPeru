package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.MarineConditionAssessment
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineConditionLevel
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.OfflineNotice
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Muestra carga, error o el contenido del pronóstico según el estado, para reutilizarlo en cada pantalla.
 */
@Composable
internal fun ForecastStateContent(
    state: MarineUiState,
    onRetry: () -> Unit,
    content: @Composable (MarineForecast) -> Unit,
) {
    val phase = when {
        state.isLoading -> ForecastPhase.LOADING
        state.errorMessage != null -> ForecastPhase.ERROR
        state.forecast != null -> ForecastPhase.CONTENT
        else -> ForecastPhase.EMPTY
    }
    // Transición suave entre carga, error y pronóstico en lugar de un cambio brusco.
    AnimatedContent(targetState = phase, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "pronostico") { shown ->
        when (shown) {
            ForecastPhase.LOADING -> LoadingContent()
            ForecastPhase.ERROR -> state.errorMessage?.let { ErrorContent(it, onRetry) }
            ForecastPhase.CONTENT -> state.forecast?.let { forecast ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    forecast.cachedAt?.let { savedAt -> OfflineBanner(OfflineNotice.short(savedAt), OfflineNotice.message(savedAt)) }
                    content(forecast)
                }
            }
            ForecastPhase.EMPTY -> Unit
        }
    }
}

private enum class ForecastPhase { LOADING, ERROR, CONTENT, EMPTY }

/** Aviso de datos guardados: una línea con la hora y el detalle en "Ver más". */
@Composable
internal fun OfflineBanner(shortMessage: String, fullMessage: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                shortMessage,
                modifier = Modifier.weight(1f).asLiveStatus(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SeeMoreButton(sheetTitle = stringResource(R.string.offline_title)) {
                Text(fullMessage, style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.offline_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.forecast_loading))
    }
}

@Composable
internal fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(message, modifier = Modifier.asLiveStatus())
        Button(onClick = onRetry) { Text(stringResource(R.string.forecast_retry)) }
    }
}

/**
 * Resumen del nivel: ícono, título y una línea con el motivo. La explicación completa y el aviso
 * oficial están en "Ver más"; en la tarjeta queda el aviso referencial corto.
 */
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
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Ícono informativo para niveles bajos o moderados y de advertencia para el nivel exigente.
                Icon(
                    imageVector = if (assessment.level == MarineConditionLevel.HIGH) Icons.Default.Warning else Icons.Default.Info,
                    contentDescription = null,
                )
                Text(assessment.level.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(assessment.headline, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(modifier = Modifier.weight(1f))
                SeeMoreButton(sheetTitle = assessment.level.title) {
                    Text(assessment.level.summary, style = MaterialTheme.typography.bodyLarge)
                    assessment.reasons.forEach { reason -> Text("• $reason", style = MaterialTheme.typography.bodyMedium) }
                    Text(
                        stringResource(R.string.summary_how_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(
                            R.string.summary_how_body,
                            MarineConditionEvaluator.MODERATE_WAVE_HEIGHT.toString(),
                            MarineConditionEvaluator.MODERATE_WIND_SPEED.toInt().toString(),
                            MarineConditionEvaluator.HIGH_WAVE_HEIGHT.toString(),
                            MarineConditionEvaluator.HIGH_WIND_SPEED.toInt().toString(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(assessment.disclaimer, style = MaterialTheme.typography.bodyMedium)
                }
            }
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

/**
 * Permite actualizar el pronóstico deslizando hacia abajo, sin ocultar los datos que ya se muestran.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RefreshableContent(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        content()
    }
}
