package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.paddedItem

/**
 * Pestaña Playa: resumen sencillo y recomendaciones preventivas para visitantes del puerto elegido.
 */
@Composable
internal fun BeachScreen(
    state: MarineUiState,
    onZoneSelected: (CoastalZone) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onExplainWithAi: () -> Unit,
    onAskPort: (String) -> Unit,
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
                    photo = R.drawable.photo_beach_aerial,
                    title = stringResource(R.string.beach_title),
                    subtitle = UserAudience.BEACH_VISITOR.description,
                    eyebrow = state.selectedZone.name,
                )
            }
            paddedItem {
                ZoneSelector(selectedZone = state.selectedZone, onZoneSelected = onZoneSelected)
            }
            if (state.forecast != null && !state.isLoading && state.errorMessage == null) {
                paddedItem { AiExplanationCard(state = state.aiExplanation, onExplain = onExplainWithAi) }
            }
            paddedItem {
                ForecastStateContent(state = state, onRetry = onRetry) { forecast ->
                    BeachForecastContent(forecast, state.settings)
                }
            }
            if (state.forecast != null && !state.isLoading && state.errorMessage == null) {
                paddedItem { PortChatCard(state = state.portChat, onAsk = onAskPort) }
            }
        }
    }
}
