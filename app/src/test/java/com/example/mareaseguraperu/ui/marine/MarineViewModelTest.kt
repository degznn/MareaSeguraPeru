package com.example.mareaseguraperu.ui.marine

import android.app.Application
import com.example.mareaseguraperu.data.remote.ForecastErrorMessage
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.UserAudience
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun `cambiar de puerto consulta el nuevo y limpia la explicacion`() {
        val viewModel = createViewModel()
        viewModel.explainConditions()

        viewModel.selectZone(CoastalZones.callao)

        val state = viewModel.uiState.value
        assertEquals(CoastalZones.callao.id, state.selectedZone.id)
        assertEquals(CoastalZones.callao.id, state.forecast?.zone?.id)
        assertEquals(AiExplanationState.Idle, state.aiExplanation)
        assertEquals(listOf("mollendo", "callao"), marineRepository.requestedZones)
    }

    @Test
    fun `cambiar de perfil reinicia la explicacion solo si cambia`() {
        val viewModel = createViewModel()
        viewModel.explainConditions()

        viewModel.selectAudience(UserAudience.FISHER)
        assertTrue(viewModel.uiState.value.aiExplanation is AiExplanationState.Success)

        viewModel.selectAudience(UserAudience.BEACH_VISITOR)
        assertEquals(UserAudience.BEACH_VISITOR, viewModel.uiState.value.audience)
        assertEquals(AiExplanationState.Idle, viewModel.uiState.value.aiExplanation)
    }

    @Test
    fun `la explicacion con IA usa el puerto y el perfil actuales`() {
        val viewModel = createViewModel()
        viewModel.selectAudience(UserAudience.BEACH_VISITOR)

        viewModel.explainConditions()

        val explanation = viewModel.uiState.value.aiExplanation
        assertTrue(explanation is AiExplanationState.Success)
        assertEquals(listOf("mollendo" to UserAudience.BEACH_VISITOR), explanationRepository.requests)
    }

    @Test
    fun `si la IA falla muestra un error y permite reintentar`() {
        val viewModel = createViewModel()
        explanationRepository.failing = true

        viewModel.explainConditions()
        assertTrue(viewModel.uiState.value.aiExplanation is AiExplanationState.Error)

        explanationRepository.failing = false
        viewModel.explainConditions()
        assertTrue(viewModel.uiState.value.aiExplanation is AiExplanationState.Success)
    }

    @Test
    fun `sin pronostico no se pide explicacion`() {
        marineRepository.failing = true
        val viewModel = createViewModel()

        viewModel.explainConditions()

        assertEquals(AiExplanationState.Idle, viewModel.uiState.value.aiExplanation)
        assertTrue(explanationRepository.requests.isEmpty())
    }

    @Test
    fun `al iniciar sincroniza favoritos y marca la nube como guardada`() {
        val viewModel = createViewModel()

        assertEquals(1, favoriteRepository.syncCount)
        assertEquals(CloudSyncStatus.SYNCED, viewModel.uiState.value.cloudSync)
    }

    @Test
    fun `guardar favorito actualiza la lista observada`() {
        val viewModel = createViewModel()

        viewModel.toggleSelectedFavorite()

        assertEquals(setOf("mollendo"), viewModel.uiState.value.favoriteZoneIds)
        assertEquals(CloudSyncStatus.SYNCED, viewModel.uiState.value.cloudSync)
    }

    @Test
    fun `si la nube falla el favorito local queda y se informa el error`() {
        favoriteRepository.cloudFailing = true
        val viewModel = createViewModel()

        viewModel.toggleSelectedFavorite()

        assertEquals(setOf("mollendo"), viewModel.uiState.value.favoriteZoneIds)
        assertEquals(CloudSyncStatus.ERROR, viewModel.uiState.value.cloudSync)

        favoriteRepository.cloudFailing = false
        viewModel.syncFavorites()
        assertEquals(CloudSyncStatus.SYNCED, viewModel.uiState.value.cloudSync)
    }

    @Test
    fun `actualizar sin red conserva el pronostico que ya se mostraba`() {
        val viewModel = createViewModel()
        marineRepository.failing = true

        viewModel.refresh()

        val state = viewModel.uiState.value
        assertEquals(CoastalZones.mollendo.id, state.forecast?.zone?.id)
        assertNull(state.errorMessage)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `actualizar con red vuelve a consultar el puerto`() {
        val viewModel = createViewModel()

        viewModel.refresh()

        assertEquals(listOf("mollendo", "mollendo"), marineRepository.requestedZones)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `las ventanas de salida se piden para el puerto actual`() {
        val viewModel = createViewModel()

        viewModel.suggestFishingWindows()

        val windows = viewModel.uiState.value.fishingWindows
        assertTrue(windows is AiExplanationState.Success)
        assertEquals("Ventanas sugeridas para Mollendo", (windows as AiExplanationState.Success).text)
    }

    @Test
    fun `cambiar de puerto limpia las ventanas de salida`() {
        val viewModel = createViewModel()
        viewModel.suggestFishingWindows()

        viewModel.selectZone(CoastalZones.ilo)

        assertEquals(AiExplanationState.Idle, viewModel.uiState.value.fishingWindows)
    }

    @Test
    fun `si la IA falla las ventanas muestran error`() {
        val viewModel = createViewModel()
        explanationRepository.failing = true

        viewModel.suggestFishingWindows()

        assertTrue(viewModel.uiState.value.fishingWindows is AiExplanationState.Error)
    }

    @Test
    fun `preguntar al puerto agrega pregunta y respuesta al historial`() {
        val viewModel = createViewModel()

        viewModel.askPort("  ¿Cómo estará el viento?  ")
        viewModel.askPort("¿Y mañana?")

        val chat = viewModel.uiState.value.portChat
        assertEquals(
            listOf(
                ChatMessage(ChatRole.USER, "¿Cómo estará el viento?"),
                ChatMessage(ChatRole.ASSISTANT, "Respuesta 1: ¿Cómo estará el viento?"),
                ChatMessage(ChatRole.USER, "¿Y mañana?"),
                ChatMessage(ChatRole.ASSISTANT, "Respuesta 2: ¿Y mañana?"),
            ),
            chat.messages,
        )
        assertFalse(chat.isWaiting)
    }

    @Test
    fun `una pregunta vacia no se envia`() {
        val viewModel = createViewModel()

        viewModel.askPort("   ")

        assertTrue(viewModel.uiState.value.portChat.messages.isEmpty())
        assertTrue(explanationRepository.requests.isEmpty())
    }

    @Test
    fun `si falla la respuesta queda la pregunta y un error`() {
        val viewModel = createViewModel()
        explanationRepository.failing = true

        viewModel.askPort("¿Habrá oleaje?")

        val chat = viewModel.uiState.value.portChat
        assertEquals(listOf(ChatMessage(ChatRole.USER, "¿Habrá oleaje?")), chat.messages)
        assertTrue(chat.errorMessage != null)
    }

    @Test
    fun `cambiar de puerto empieza una conversacion nueva`() {
        val viewModel = createViewModel()
        viewModel.askPort("¿Cómo está el mar?")

        viewModel.selectZone(CoastalZones.paita)

        assertTrue(viewModel.uiState.value.portChat.messages.isEmpty())
    }

    @Test
    fun `cambiar de perfil empieza una conversacion nueva`() {
        val viewModel = createViewModel()
        viewModel.askPort("¿Cómo está el mar?")

        viewModel.selectAudience(UserAudience.BEACH_VISITOR)

        assertTrue(viewModel.uiState.value.portChat.messages.isEmpty())
    }
}
