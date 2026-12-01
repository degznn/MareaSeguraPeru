package com.example.mareaseguraperu.ui.marine

import android.app.Application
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
}
