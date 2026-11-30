package com.example.mareaseguraperu.ui.marine

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mareaseguraperu.data.local.MareaSeguraDatabaseProvider
import com.example.mareaseguraperu.data.repository.OpenMeteoMarineRepository
import com.example.mareaseguraperu.data.repository.RoomFavoriteZoneRepository
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import com.example.mareaseguraperu.domain.repository.MarineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MarineViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: MarineRepository = OpenMeteoMarineRepository(),
    private val favoriteRepository: FavoriteZoneRepository = RoomFavoriteZoneRepository(
        MareaSeguraDatabaseProvider.get(application).favoriteZoneDao(),
    ),
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(MarineUiState())
    val uiState: StateFlow<MarineUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
        loadForecast()
    }

    fun selectZone(zone: CoastalZone) {
        _uiState.update { it.copy(selectedZone = zone, forecast = null) }
        loadForecast()
    }

    fun selectAudience(audience: UserAudience) {
        _uiState.update { it.copy(audience = audience) }
    }

    fun retry() {
        loadForecast()
    }

    fun toggleSelectedFavorite() {
        val zone = _uiState.value.selectedZone
        viewModelScope.launch {
            favoriteRepository.toggle(zone)
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.observeFavoriteIds().collect { favoriteIds ->
                _uiState.update { it.copy(favoriteZoneIds = favoriteIds) }
            }
        }
    }

    private fun loadForecast() {
        val zone = _uiState.value.selectedZone
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.getForecast(zone) }
                .onSuccess { forecast ->
                    _uiState.update {
                        it.copy(
                            forecast = forecast,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure {
                    Log.e("MarineViewModel", "No se pudo cargar el pronóstico de ${zone.name}", it)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudieron consultar las condiciones marítimas. Verifica tu conexión e inténtalo nuevamente.",
                        )
                    }
                }
        }
    }
}
