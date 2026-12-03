package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.BeachGuide
import com.example.mareaseguraperu.domain.model.FishingGuide
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.enterAnimation
import com.example.mareaseguraperu.ui.common.paddedItem

/**
 * Pestaña Pesca: tabla por días, mareas estimadas y enlace a las mareas oficiales del puerto elegido.
 */
@Composable
internal fun FishingScreen(
    state: MarineUiState,
    onZoneSelected: (CoastalZone) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onExplainWithAi: () -> Unit,
    onAskPort: (String) -> Unit,
    onSuggestWindows: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefreshableContent(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                PhotoHeader(
                    photo = R.drawable.photo_fishing_boat,
                    photoAlignment = Alignment.BottomCenter,
                    title = stringResource(R.string.fishing_title),
                    subtitle = stringResource(R.string.fishing_subtitle),
                    eyebrow = state.selectedZone.name,
                )
            }
            paddedItem {
                ZoneSelector(selectedZone = state.selectedZone, onZoneSelected = onZoneSelected)
            }
            paddedItem {
                ForecastStateContent(state = state, onRetry = onRetry) { forecast ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AlertBanner(state = state, forecast = forecast)
                        FishingForecastContent(forecast, state.settings)
                    }
                }
            }
            if (state.forecast != null && !state.isLoading && state.errorMessage == null) {
                paddedItem { AiExplanationCard(state = state.aiExplanation, onExplain = onExplainWithAi, offline = state.forecast?.cachedAt != null) }
                paddedItem {
                    AiExplanationCard(
                        state = state.fishingWindows,
                        onExplain = onSuggestWindows,
                        title = stringResource(R.string.fishing_windows_title),
                        description = stringResource(R.string.fishing_windows_description),
                        actionLabel = stringResource(R.string.fishing_windows_action),
                        loadingText = stringResource(R.string.fishing_windows_loading),
                        offline = state.forecast?.cachedAt != null,
                    )
                }
                paddedItem { PortChatCard(state = state.portChat, onAsk = onAskPort) }
            }
        }
    }
}

@Composable
internal fun FishingForecastContent(forecast: MarineForecast, settings: AppSettings = AppSettings()) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${forecast.zone.name}, ${forecast.zone.region}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            ShareForecastButton(forecast = forecast, settings = settings)
        }
        // Respuesta directa primero; la tabla y las mareas quedan como detalle.
        FishingGuide.verdict(conditions).let { verdict ->
            val mood = when (verdict) {
                FishingGuide.Verdict.GO -> BeachGuide.Mood.CALM
                FishingGuide.Verdict.CAREFUL -> BeachGuide.Mood.ROUGH
                FishingGuide.Verdict.STAY -> BeachGuide.Mood.WILD
            }
            SeaVerdictCard(mood.color(), mood.word(), verdict.title, verdict.line, modifier = Modifier.enterAnimation(0))
        }
        FishingHourlyTable(forecast.hourly, settings = settings)
        FishingTidesCard(forecast.hourly)
        OfficialTidesCard()
        Text(stringResource(R.string.forecast_updated, ForecastTime.readable(conditions.observedAt)), style = MaterialTheme.typography.bodySmall)
    }
}
