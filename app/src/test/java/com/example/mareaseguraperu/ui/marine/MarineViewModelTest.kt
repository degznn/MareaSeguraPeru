package com.example.mareaseguraperu.ui.marine

import android.app.Application
import com.example.mareaseguraperu.data.remote.ForecastErrorMessage
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.TestPortNotices
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import com.example.mareaseguraperu.domain.repository.UserAccount
import com.example.mareaseguraperu.domain.repository.UserProfile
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

    private var settingsRepository = FakeSettingsRepository()
    private val alertRepository = FakeAlertRepository()
    private val authRepository = FakeAuthRepository()
    private val profileRepository = FakeProfileRepository()
    private val noticeRepository = FakeNoticeRepository()

    private fun createViewModel() = MarineViewModel(
        Application(),
        marineRepository,
        favoriteRepository,
        explanationRepository,
        settingsRepository,
        alertRepository,
        authRepository,
        profileRepository,
        noticeRepository,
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

    @Test
    fun `al abrir usa el puerto y perfil por defecto de los ajustes`() {
        settingsRepository = FakeSettingsRepository(
            AppSettings(defaultZoneId = CoastalZones.ilo.id, defaultAudience = UserAudience.BEACH_VISITOR),
        )

        val state = createViewModel().uiState.value

        assertEquals(CoastalZones.ilo.id, state.forecast?.zone?.id)
        assertEquals(UserAudience.BEACH_VISITOR, state.audience)
        assertEquals(listOf("ilo"), marineRepository.requestedZones)
    }

    @Test
    fun `cambiar unidades se refleja en el estado sin volver a consultar`() {
        val viewModel = createViewModel()

        viewModel.setWindUnit(WindUnit.KNOTS)
        viewModel.setWaveUnit(WaveUnit.FEET)

        val settings = viewModel.uiState.value.settings
        assertEquals(WindUnit.KNOTS, settings.windUnit)
        assertEquals(WaveUnit.FEET, settings.waveUnit)
        assertEquals(listOf("mollendo"), marineRepository.requestedZones)
    }

    @Test
    fun `al abrir carga los umbrales guardados en la nube`() {
        alertRepository.stored["ilo"] = PortAlert("ilo", maxWaveMeters = 2.0)

        val state = createViewModel().uiState.value

        assertEquals(2.0, state.alerts["ilo"]?.maxWaveMeters!!, 0.001)
    }

    @Test
    fun `guardar un umbral lo aplica al puerto actual y lo sube a la nube`() {
        val viewModel = createViewModel()

        viewModel.saveAlert(maxWaveMeters = 1.5, maxWindKmh = 20.0)

        assertEquals(PortAlert("mollendo", 1.5, 20.0), viewModel.uiState.value.alerts["mollendo"])
        assertEquals(PortAlert("mollendo", 1.5, 20.0), alertRepository.stored["mollendo"])
    }

    @Test
    fun `quitar el umbral lo borra en el equipo y en la nube`() {
        val viewModel = createViewModel()
        viewModel.saveAlert(maxWaveMeters = 1.5, maxWindKmh = null)

        viewModel.saveAlert(maxWaveMeters = null, maxWindKmh = null)

        assertTrue(viewModel.uiState.value.alerts.isEmpty())
        assertTrue(alertRepository.stored.isEmpty())
    }

    @Test
    fun `si la nube falla el umbral se usa igual y se avisa`() {
        val viewModel = createViewModel()
        alertRepository.failing = true

        viewModel.saveAlert(maxWaveMeters = 1.0, maxWindKmh = null)

        assertEquals(1.0, viewModel.uiState.value.alerts["mollendo"]?.maxWaveMeters!!, 0.001)
        assertTrue(viewModel.uiState.value.alertError != null)
    }

    @Test
    fun `cambiar de puerto limpia el error del umbral`() {
        val viewModel = createViewModel()
        alertRepository.failing = true
        viewModel.saveAlert(maxWaveMeters = 1.0, maxWindKmh = null)

        viewModel.selectZone(CoastalZones.paita)

        assertNull(viewModel.uiState.value.alertError)
    }

    @Test
    fun `reintentar la nube vuelve a leer los umbrales`() {
        alertRepository.failing = true
        val viewModel = createViewModel()
        alertRepository.failing = false
        alertRepository.stored["paita"] = PortAlert("paita", maxWindKmh = 30.0)

        viewModel.retryCloud()

        assertEquals(30.0, viewModel.uiState.value.alerts["paita"]?.maxWindKmh!!, 0.001)
    }

    @Test
    fun `quitar un favorito desde la lista no cambia el puerto seleccionado`() {
        favoriteRepository.ids.value = setOf("ilo", "paita")
        val viewModel = createViewModel()

        viewModel.removeFavorite("ilo")

        assertEquals(setOf("paita"), viewModel.uiState.value.favoriteZoneIds)
        assertEquals(CoastalZones.mollendo.id, viewModel.uiState.value.selectedZone.id)
    }

    @Test
    fun `cambiar el tema se guarda en los ajustes`() {
        val viewModel = createViewModel()

        viewModel.setThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.settings.themeMode)
    }

    @Test
    fun `al iniciar sesion sincroniza favoritos y muestra la cuenta`() {
        val viewModel = createViewModel()
        val syncsBefore = favoriteRepository.syncCount

        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", "Rosa")

        assertEquals(syncsBefore + 1, favoriteRepository.syncCount)
        assertEquals("Rosa", viewModel.uiState.value.account?.displayName)
    }

    @Test
    fun `al iniciar sesion copia a la cuenta los umbrales que tenia sin cuenta`() {
        alertRepository.stored["mollendo"] = PortAlert("mollendo", maxWaveMeters = 1.5)
        val viewModel = createViewModel()
        // La cuenta nueva empieza sin umbrales en la nube, salvo uno propio para Ilo.
        alertRepository.stored.clear()
        alertRepository.stored["ilo"] = PortAlert("ilo", maxWindKmh = 25.0)

        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", null)

        assertEquals(setOf("mollendo", "ilo"), viewModel.uiState.value.alerts.keys)
        assertEquals(setOf("mollendo", "ilo"), alertRepository.stored.keys)
    }

    @Test
    fun `al cerrar sesion vuelve a los umbrales del equipo sin copiar los de la cuenta`() {
        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", null)
        alertRepository.stored["ilo"] = PortAlert("ilo", maxWindKmh = 25.0)
        val viewModel = createViewModel()
        alertRepository.stored.clear()

        authRepository.signOut()

        assertTrue(viewModel.uiState.value.alerts.isEmpty())
        assertTrue(alertRepository.stored.isEmpty())
        assertNull(viewModel.uiState.value.account)
    }

    @Test
    fun `al iniciar sesion aplica las preferencias guardadas en el perfil`() {
        profileRepository.profiles["u1"] = UserProfile(name = "Rosa", audience = UserAudience.BEACH_VISITOR, homeZoneId = "ilo")
        val viewModel = createViewModel()

        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", "Rosa")

        assertEquals(UserAudience.BEACH_VISITOR, viewModel.uiState.value.settings.defaultAudience)
        assertEquals("ilo", viewModel.uiState.value.settings.defaultZoneId)
    }

    @Test
    fun `una cuenta nueva guarda en su perfil el nombre y las preferencias del equipo`() {
        settingsRepository = FakeSettingsRepository(AppSettings(defaultZoneId = "paita"))
        createViewModel()

        authRepository.account.value = UserAccount("u2", "luis@mar.pe", "Luis")

        assertEquals(UserProfile(name = "Luis", audience = UserAudience.FISHER, homeZoneId = "paita"), profileRepository.profiles["u2"])
    }

    @Test
    fun `con sesion iniciada el puerto por defecto tambien se guarda en el perfil`() {
        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", null)
        val viewModel = createViewModel()

        viewModel.setDefaultZone(CoastalZones.callao)

        assertEquals("callao", profileRepository.profiles["u1"]?.homeZoneId)
    }

    @Test
    fun `sin sesion los ajustes no tocan ningun perfil`() {
        val viewModel = createViewModel()

        viewModel.setDefaultAudience(UserAudience.BEACH_VISITOR)

        assertTrue(profileRepository.profiles.isEmpty())
    }

    @Test
    fun `la invitacion a crear cuenta se marca como vista`() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.settingsLoaded)
        assertFalse(viewModel.uiState.value.settings.accountPromptSeen)

        viewModel.markAccountPromptSeen()

        assertTrue(viewModel.uiState.value.settings.accountPromptSeen)
    }

    @Test
    fun `cerrar sesion desde ajustes deja la app sin cuenta`() {
        authRepository.account.value = UserAccount("u1", "rosa@mar.pe", "Rosa")
        val viewModel = createViewModel()

        viewModel.signOut()

        assertNull(authRepository.account.value)
        assertNull(viewModel.uiState.value.account)
    }

    @Test
    fun `sin avisos para el puerto muestra el estado vacio`() {
        val viewModel = createViewModel()

        assertEquals(PortNoticesState.Empty, viewModel.uiState.value.notices)
    }

    @Test
    fun `muestra solo los avisos del puerto seleccionado`() {
        noticeRepository.stored += TestPortNotices.all(nowMillis = 1_000_000L)
        val viewModel = createViewModel()

        val notices = (viewModel.uiState.value.notices as PortNoticesState.Loaded).notices
        assertEquals(listOf("mollendo"), notices.map { it.zoneId }.distinct())

        viewModel.selectZone(CoastalZones.callao)
        val callao = (viewModel.uiState.value.notices as PortNoticesState.Loaded).notices
        assertEquals(listOf("callao"), callao.map { it.zoneId })
    }

    @Test
    fun `si la nube falla los avisos muestran error y se pueden reintentar`() {
        noticeRepository.failing = true
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.notices is PortNoticesState.Error)

        noticeRepository.failing = false
        viewModel.retryNotices()

        assertEquals(PortNoticesState.Empty, viewModel.uiState.value.notices)
    }

    @Test
    fun `cargar los avisos de prueba los muestra marcados como prueba`() {
        val viewModel = createViewModel()

        viewModel.seedTestNotices()

        val notices = (viewModel.uiState.value.notices as PortNoticesState.Loaded).notices
        assertTrue(notices.all { it.isTest && it.title.startsWith("Aviso de prueba") })
    }
}
