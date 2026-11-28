package com.example.mareaseguraperu.ui.marine

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mareaseguraperu.data.repository.OpenMeteoMarineRepository
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.repository.MarineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MarineViewModel(
    private val repository: MarineRepository = OpenMeteoMarineRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(MarineUiState())
    val uiState: StateFlow<MarineUiState> = _uiState.asStateFlow()

    init {
        loadForecast()
    }

    fun selectZone(zone: CoastalZone) {
        _uiState.update { it.copy(selectedZone = zone, forecast = null) }
        loadForecast()
    }

    fun retry() {
        loadForecast()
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
