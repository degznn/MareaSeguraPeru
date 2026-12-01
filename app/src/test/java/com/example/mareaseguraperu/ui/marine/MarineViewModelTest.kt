package com.example.mareaseguraperu.ui.marine

import android.app.Application
import com.example.mareaseguraperu.data.remote.ForecastErrorMessage
import com.example.mareaseguraperu.domain.model.CoastalZones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MarineViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val marineRepository = FakeMarineRepository()
    private val favoriteRepository = FakeFavoriteRepository()
    private val explanationRepository = FakeExplanationRepository()

    private fun createViewModel() = MarineViewModel(
        Application(),
        marineRepository,
        favoriteRepository,
        explanationRepository,
    )

    @Test
    fun `al iniciar carga el pronostico del puerto por defecto`() {
        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertEquals(CoastalZones.mollendo.id, state.forecast?.zone?.id)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `si falla la red muestra un error claro sin pronostico`() {
        marineRepository.failing = true

        val state = createViewModel().uiState.value

        assertNull(state.forecast)
        assertEquals(ForecastErrorMessage.NO_CONNECTION, state.errorMessage)
    }

    @Test
    fun `reintentar despues del error carga el pronostico`() {
        marineRepository.failing = true
        val viewModel = createViewModel()

        marineRepository.failing = false
        viewModel.retry()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(CoastalZones.mollendo.id, viewModel.uiState.value.forecast?.zone?.id)
    }
}
