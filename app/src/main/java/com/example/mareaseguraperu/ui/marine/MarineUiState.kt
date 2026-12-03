package com.example.mareaseguraperu.ui.marine

import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.UserAccount

data class MarineUiState(
    val audience: UserAudience = UserAudience.FISHER,
    val selectedZone: CoastalZone = CoastalZones.mollendo,
    val favoriteZoneIds: Set<String> = emptySet(),
    /** Estado actual de cada puerto favorito, para compararlos en la pestaña Favoritos. */
    val favoriteConditions: Map<String, MarineConditions> = emptyMap(),
    val forecast: MarineForecast? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val aiExplanation: AiExplanationState = AiExplanationState.Idle,
    val fishingWindows: AiExplanationState = AiExplanationState.Idle,
    val portChat: PortChatState = PortChatState(),
    val settings: AppSettings = AppSettings(),
    /** false hasta leer los ajustes guardados; evita decidir con los valores por defecto. */
    val settingsLoaded: Boolean = false,
    val alerts: Map<String, PortAlert> = emptyMap(),
    val alertError: String? = null,
    val cloudSync: CloudSyncStatus = CloudSyncStatus.IDLE,
    /** Avisos del puerto seleccionado leídos de Firestore. */
    val notices: PortNoticesState = PortNoticesState.Loading,
    /** Cuenta con sesión iniciada; null si se usa la app sin cuenta. */
    val account: UserAccount? = null,
)
