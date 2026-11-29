package com.example.mareaseguraperu.ui.marine

import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineForecast

data class MarineUiState(
    val selectedZone: CoastalZone = CoastalZones.mollendo,
    val favoriteZoneIds: Set<String> = emptySet(),
    val forecast: MarineForecast? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
