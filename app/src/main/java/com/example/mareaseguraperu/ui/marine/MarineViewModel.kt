package com.example.mareaseguraperu.ui.marine

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mareaseguraperu.MareaSeguraApplication
import com.example.mareaseguraperu.data.remote.AiErrorMessage
import com.example.mareaseguraperu.data.remote.ForecastErrorMessage
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.TestPortNotices
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import com.example.mareaseguraperu.domain.repository.AuthRepository
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import com.example.mareaseguraperu.domain.repository.MarineExplanationRepository
import com.example.mareaseguraperu.domain.repository.MarineRepository
import com.example.mareaseguraperu.domain.repository.PortAlertRepository
import com.example.mareaseguraperu.domain.repository.PortNoticeRepository
import com.example.mareaseguraperu.domain.repository.ProfileRepository
import com.example.mareaseguraperu.domain.repository.SettingsRepository
import com.example.mareaseguraperu.domain.repository.UserAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MarineViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: MarineRepository = containerOf(application).marineRepository,
    private val favoriteRepository: FavoriteZoneRepository = containerOf(application).favoriteRepository,
    private val explanationRepository: MarineExplanationRepository = containerOf(application).explanationRepository,
    private val settingsRepository: SettingsRepository = containerOf(application).settingsRepository,
    private val alertRepository: PortAlertRepository = containerOf(application).alertRepository,
    private val authRepository: AuthRepository = containerOf(application).authRepository,
    private val profileRepository: ProfileRepository = containerOf(application).profileRepository,
    private val noticeRepository: PortNoticeRepository = containerOf(application).noticeRepository,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(MarineUiState())
    val uiState: StateFlow<MarineUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
        syncFavorites()
        observeSettings()
        loadAlerts()
        observeAccount()
    }

    /** Guarda el umbral personal del puerto actual; null en ambos valores lo desactiva. */
    fun saveAlert(maxWaveMeters: Double?, maxWindKmh: Double?) {
        val alert = PortAlert(_uiState.value.selectedZone.id, maxWaveMeters, maxWindKmh)
        if (!alert.isActive) {
            removeAlert()
            return
        }
        _uiState.update { it.copy(alerts = it.alerts + (alert.zoneId to alert), alertError = null) }
        runAlertOperation { alertRepository.save(alert) }
    }

    fun removeAlert() {
        val zoneId = _uiState.value.selectedZone.id
        _uiState.update { it.copy(alerts = it.alerts - zoneId, alertError = null) }
        runAlertOperation { alertRepository.delete(zoneId) }
    }

    private fun loadAlerts() {
        viewModelScope.launch {
            runCatching { withTimeout(CLOUD_TIMEOUT_MS) { alertRepository.fetchAll() } }
                .onSuccess { alerts -> _uiState.update { state -> state.copy(alerts = alerts.associateBy { it.zoneId }) } }
                .onFailure { Log.e("MarineViewModel", "No se pudieron leer los umbrales de Firestore", it) }
        }
    }

    /** Al entrar o salir de una cuenta, favoritos y umbrales pasan a leerse del nuevo dueño en la nube. */
    private fun observeAccount() {
        viewModelScope.launch {
            var previousUid = authRepository.account.value?.uid
            authRepository.account.collect { account ->
                _uiState.update { it.copy(account = account) }
                if (account?.uid != previousUid) {
                    previousUid = account?.uid
                    onAccountChanged(account)
                }
            }
        }
    }

    /**
     * Los favoritos del equipo se suben a la cuenta al sincronizar. Los umbrales que el usuario tenía sin cuenta
     * se copian a su perfil si allí no existe uno para ese puerto, para no perder nada al iniciar sesión.
     */
    private fun onAccountChanged(account: UserAccount?) {
        val signedIn = account != null
        val previousAlerts = _uiState.value.alerts.values.toList()
        syncFavorites()
        account?.let(::loadProfile)
        viewModelScope.launch {
            runCatching {
                withTimeout(CLOUD_TIMEOUT_MS) {
                    val remote = alertRepository.fetchAll().associateBy { it.zoneId }
                    val missing = if (signedIn) previousAlerts.filter { it.zoneId !in remote } else emptyList()
                    missing.forEach { alertRepository.save(it) }
                    remote + missing.associateBy { it.zoneId }
                }
            }
                .onSuccess { alerts -> _uiState.update { it.copy(alerts = alerts) } }
                .onFailure { Log.e("MarineViewModel", "No se pudieron leer los umbrales de la cuenta", it) }
        }
    }

    /**
     * Si la cuenta ya tiene preferencias (por ejemplo, de otro teléfono), se aplican en este equipo.
     * Si es nueva, se guardan en su perfil las que el usuario ya tenía elegidas.
     */
    private fun loadProfile(account: UserAccount) {
        viewModelScope.launch {
            runCatching {
                withTimeout(CLOUD_TIMEOUT_MS) {
                    val profile = profileRepository.fetch(account.uid)
                    if (profile != null && profile.hasPreferences) {
                        profile.audience?.let { settingsRepository.setDefaultAudience(it) }
                        profile.homeZoneId?.let { settingsRepository.setDefaultZone(it) }
                    } else {
                        val settings = _uiState.value.settings
                        profileRepository.savePreferences(account.uid, settings.defaultAudience, settings.defaultZoneId)
                    }
                    val name = account.displayName
                    if (profile?.name == null && !name.isNullOrBlank()) profileRepository.saveName(account.uid, name)
                }
            }.onFailure { Log.e("MarineViewModel", "No se pudo leer el perfil de la cuenta", it) }
        }
    }

    /** Con sesión iniciada, el público y el puerto por defecto también se guardan en el perfil. */
    private fun saveProfilePreferences() {
        val uid = authRepository.account.value?.uid ?: return
        viewModelScope.launch {
            runCatching {
                withTimeout(CLOUD_TIMEOUT_MS) {
                    val settings = settingsRepository.settings.first()
                    profileRepository.savePreferences(uid, settings.defaultAudience, settings.defaultZoneId)
                }
            }.onFailure { Log.e("MarineViewModel", "No se pudo guardar el perfil", it) }
        }
    }

    private fun runAlertOperation(operation: suspend () -> Unit) {
        viewModelScope.launch {
            val result = runCatching { withTimeout(CLOUD_TIMEOUT_MS) { operation() } }
            result.exceptionOrNull()?.let { error ->
                Log.e("MarineViewModel", "No se pudo guardar el umbral en Firestore", error)
                _uiState.update {
                    it.copy(alertError = "No se pudo guardar en la nube. El umbral se usa en este equipo mientras la app esté abierta.")
                }
            }
        }
    }

    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch { settingsRepository.setWindUnit(unit) }
    }

    fun setWaveUnit(unit: WaveUnit) {
        viewModelScope.launch { settingsRepository.setWaveUnit(unit) }
    }

    fun setDefaultZone(zone: CoastalZone) {
        viewModelScope.launch {
            settingsRepository.setDefaultZone(zone.id)
            saveProfilePreferences()
        }
    }

    fun setDefaultAudience(audience: UserAudience) {
        viewModelScope.launch {
            settingsRepository.setDefaultAudience(audience)
            saveProfilePreferences()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    /** Cierra la sesión; los datos quedan en la cuenta y el equipo vuelve a sus propios favoritos y umbrales. */
    fun signOut() {
        authRepository.signOut()
    }

    fun markAccountPromptSeen() {
        viewModelScope.launch { settingsRepository.markAccountPromptSeen() }
    }

    /** Aplica el puerto y perfil por defecto al abrir la app y mantiene las unidades al día. */
    private fun observeSettings() {
        viewModelScope.launch {
            var firstValue = true
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings, settingsLoaded = true) }
                if (firstValue) {
                    firstValue = false
                    _uiState.update { it.copy(selectedZone = settings.defaultZone, audience = settings.defaultAudience) }
                    loadForecast()
                }
            }
        }
    }

    fun selectZone(zone: CoastalZone) {
        _uiState.update {
            it.copy(
                selectedZone = zone,
                forecast = null,
                aiExplanation = AiExplanationState.Idle,
                fishingWindows = AiExplanationState.Idle,
                portChat = PortChatState(),
                alertError = null,
            )
        }
        loadForecast()
    }

    fun selectAudience(audience: UserAudience) {
        if (_uiState.value.audience == audience) return
        _uiState.update { it.copy(audience = audience, aiExplanation = AiExplanationState.Idle, portChat = PortChatState()) }
    }

    fun retry() {
        loadForecast()
    }

    /** Vuelve a consultar el pronóstico sin ocultar el que ya se muestra (deslizar hacia abajo). */
    fun refresh() {
        if (_uiState.value.isLoading || _uiState.value.isRefreshing) return
        loadForecast(refreshing = true)
    }

    fun explainConditions() {
        val state = _uiState.value
        val forecast = state.forecast ?: return
        val audience = state.audience
        viewModelScope.launch {
            _uiState.update { it.copy(aiExplanation = AiExplanationState.Loading) }
            val result = runCatching { explanationRepository.explain(forecast, audience) }
            result.exceptionOrNull()?.let { Log.e("MarineViewModel", "No se pudo generar la explicación con IA", it) }
            _uiState.update { current ->
                if (current.forecast?.zone?.id != forecast.zone.id || current.audience != audience) {
                    current
                } else {
                    current.copy(
                        aiExplanation = result.fold(
                            onSuccess = { AiExplanationState.Success(it) },
                            onFailure = { AiExplanationState.Error(AiErrorMessage.from(it)) },
                        ),
                    )
                }
            }
        }
    }

    /** Pide a la IA franjas de los próximos días con menos viento y oleaje para el puerto actual. */
    fun suggestFishingWindows() {
        val forecast = _uiState.value.forecast ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(fishingWindows = AiExplanationState.Loading) }
            val result = runCatching { explanationRepository.suggestFishingWindows(forecast) }
            result.exceptionOrNull()?.let { Log.e("MarineViewModel", "No se pudieron sugerir ventanas de salida", it) }
            _uiState.update { current ->
                if (current.forecast?.zone?.id != forecast.zone.id) {
                    current
                } else {
                    current.copy(
                        fishingWindows = result.fold(
                            onSuccess = { AiExplanationState.Success(it) },
                            onFailure = { AiExplanationState.Error(AiErrorMessage.from(it)) },
                        ),
                    )
                }
            }
        }
    }

    /** Envía una pregunta sobre el pronóstico del puerto actual y agrega la respuesta al historial. */
    fun askPort(question: String) {
        val text = question.trim()
        val state = _uiState.value
        val forecast = state.forecast ?: return
        if (text.isEmpty() || state.portChat.isWaiting) return
        val history = state.portChat.messages
        _uiState.update {
            it.copy(
                portChat = it.portChat.copy(
                    messages = history + ChatMessage(ChatRole.USER, text),
                    isWaiting = true,
                    errorMessage = null,
                ),
            )
        }
        viewModelScope.launch {
            val result = runCatching { explanationRepository.answerQuestion(forecast, state.audience, history, text) }
            result.exceptionOrNull()?.let { Log.e("MarineViewModel", "No se pudo responder la pregunta con IA", it) }
            _uiState.update { current ->
                if (current.forecast?.zone?.id != forecast.zone.id) {
                    current
                } else {
                    current.copy(
                        portChat = result.fold(
                            onSuccess = { answer ->
                                current.portChat.copy(
                                    messages = current.portChat.messages + ChatMessage(ChatRole.ASSISTANT, answer),
                                    isWaiting = false,
                                )
                            },
                            onFailure = { error ->
                                current.portChat.copy(
                                    isWaiting = false,
                                    errorMessage = AiErrorMessage.from(error),
                                )
                            },
                        ),
                    )
                }
            }
        }
    }

    fun toggleSelectedFavorite() {
        val zone = _uiState.value.selectedZone
        runCloudOperation { favoriteRepository.toggle(zone) }
    }

    /** Quita un favorito desde la lista (por ejemplo, al deslizarlo), sin cambiar el puerto seleccionado. */
    fun removeFavorite(zoneId: String) {
        runCloudOperation { favoriteRepository.remove(zoneId) }
    }

    fun syncFavorites() {
        runCloudOperation { favoriteRepository.syncWithCloud() }
    }

    /** Reintenta favoritos y umbrales juntos, por ejemplo después de recuperar la conexión. */
    fun retryCloud() {
        syncFavorites()
        loadAlerts()
    }

    private fun runCloudOperation(operation: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(cloudSync = CloudSyncStatus.SYNCING) }
            val result = runCatching { withTimeout(CLOUD_TIMEOUT_MS) { operation() } }
            result.exceptionOrNull()?.let { Log.e("MarineViewModel", "Error al sincronizar favoritos con Firestore", it) }
            _uiState.update {
                it.copy(cloudSync = if (result.isSuccess) CloudSyncStatus.SYNCED else CloudSyncStatus.ERROR)
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.observeFavoriteIds().collect { favoriteIds ->
                _uiState.update { it.copy(favoriteZoneIds = favoriteIds) }
                loadFavoriteConditions(favoriteIds)
            }
        }
    }

    /** Consulta el estado de los favoritos que aún no lo tienen; el repositorio con caché evita llamadas repetidas. */
    private fun loadFavoriteConditions(favoriteIds: Set<String>) {
        val missing = CoastalZones.available.filter { it.id in favoriteIds && it.id !in _uiState.value.favoriteConditions }
        missing.forEach { zone ->
            viewModelScope.launch {
                runCatching { repository.getForecast(zone) }
                    .onSuccess { forecast ->
                        _uiState.update { it.copy(favoriteConditions = it.favoriteConditions + (zone.id to forecast.current)) }
                    }
                    .onFailure { Log.e("MarineViewModel", "No se pudo leer el estado de ${zone.name} para Favoritos", it) }
            }
        }
    }

    /** Lee los avisos del puerto actual; si el usuario cambia de puerto antes de la respuesta, se descarta. */
    private fun loadNotices() {
        val zoneId = _uiState.value.selectedZone.id
        _uiState.update { it.copy(notices = PortNoticesState.Loading) }
        viewModelScope.launch {
            val result = runCatching { withTimeout(CLOUD_TIMEOUT_MS) { noticeRepository.fetch(zoneId) } }
            result.exceptionOrNull()?.let { Log.e("MarineViewModel", "No se pudieron leer los avisos de Firestore", it) }
            if (_uiState.value.selectedZone.id != zoneId) return@launch
            _uiState.update {
                it.copy(
                    notices = result.fold(
                        onSuccess = { notices -> if (notices.isEmpty()) PortNoticesState.Empty else PortNoticesState.Loaded(notices) },
                        onFailure = { PortNoticesState.Error(NOTICES_ERROR) },
                    ),
                )
            }
        }
    }

    fun retryNotices() {
        loadNotices()
    }

    /** Solo para la demostración: guarda en Firestore los avisos marcados como "Aviso de prueba". */
    fun seedTestNotices() {
        viewModelScope.launch {
            runCatching { withTimeout(CLOUD_TIMEOUT_MS) { noticeRepository.seed(TestPortNotices.all(System.currentTimeMillis())) } }
                .onSuccess { loadNotices() }
                .onFailure { error ->
                    Log.e("MarineViewModel", "No se pudieron cargar los avisos de prueba", error)
                    _uiState.update { it.copy(notices = PortNoticesState.Error(SEED_ERROR)) }
                }
        }
    }

    private fun loadForecast(refreshing: Boolean = false) {
        val zone = _uiState.value.selectedZone
        loadNotices()
        viewModelScope.launch {
            _uiState.update {
                if (refreshing) it.copy(isRefreshing = true) else it.copy(isLoading = true, errorMessage = null)
            }
            val result = runCatching { repository.getForecast(zone) }
            // Si el usuario cambió de puerto mientras se consultaba, este resultado ya no aplica.
            if (_uiState.value.selectedZone.id != zone.id) return@launch
            result
                .onSuccess { forecast ->
                    _uiState.update {
                        it.copy(
                            forecast = forecast,
                            // Favoritos muestra el mismo dato que Inicio.
                            favoriteConditions = it.favoriteConditions + (zone.id to forecast.current),
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    Log.e("MarineViewModel", "No se pudo cargar el pronóstico de ${zone.name}", error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = if (it.forecast != null && refreshing) null else ForecastErrorMessage.from(error),
                        )
                    }
                }
        }
    }

    private companion object {
        const val CLOUD_TIMEOUT_MS = 10_000L
        const val NOTICES_ERROR = "No se pudieron cargar los avisos. Revisa tu conexión."
        const val SEED_ERROR = "No se pudieron guardar los avisos de prueba. Inicia sesión y publica las reglas de firestore.rules."
    }
}

/** Repositorios reales compartidos por la app (ver AppContainer). */
private fun containerOf(application: Application) = (application as MareaSeguraApplication).container
