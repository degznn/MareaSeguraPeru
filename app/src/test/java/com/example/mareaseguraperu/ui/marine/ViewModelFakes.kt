package com.example.mareaseguraperu.ui.marine

import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.PortNotice
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import com.example.mareaseguraperu.domain.repository.AuthException
import com.example.mareaseguraperu.domain.repository.AuthRepository
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import com.example.mareaseguraperu.domain.repository.MarineExplanationRepository
import com.example.mareaseguraperu.domain.repository.MarineRepository
import com.example.mareaseguraperu.domain.repository.PortAlertRepository
import com.example.mareaseguraperu.domain.repository.PortNoticeRepository
import com.example.mareaseguraperu.domain.repository.ProfileRepository
import com.example.mareaseguraperu.domain.repository.SettingsRepository
import com.example.mareaseguraperu.domain.repository.UserAccount
import com.example.mareaseguraperu.domain.repository.UserProfile
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

fun forecastFor(zone: CoastalZone, waveHeight: Double = 1.0) = MarineForecast(
    zone = zone,
    current = MarineConditions(
        zone = zone,
        observedAt = "2026-12-01T10:00",
        waveHeightMeters = waveHeight,
        waveDirectionDegrees = 200,
        wavePeriodSeconds = 10.0,
        windSpeedKmh = 12.0,
        windDirectionDegrees = 180,
    ),
    hourly = emptyList(),
)

class FakeMarineRepository : MarineRepository {
    var failing = false
    val requestedZones = mutableListOf<String>()

    override suspend fun getForecast(zone: CoastalZone): MarineForecast {
        requestedZones += zone.id
        if (failing) throw IOException("Sin red")
        return forecastFor(zone)
    }
}

class FakeFavoriteRepository : FavoriteZoneRepository {
    val ids = MutableStateFlow<Set<String>>(emptySet())
    var cloudFailing = false
    var syncCount = 0

    override fun observeFavoriteIds(): Flow<Set<String>> = ids

    override suspend fun add(zone: CoastalZone) {
        ids.value = ids.value + zone.id
        check(!cloudFailing) { "Nube no disponible" }
    }

    override suspend fun remove(zoneId: String) {
        ids.value = ids.value - zoneId
        check(!cloudFailing) { "Nube no disponible" }
    }

    override suspend fun toggle(zone: CoastalZone) {
        if (zone.id in ids.value) remove(zone.id) else add(zone)
    }

    override suspend fun syncWithCloud() {
        syncCount++
        check(!cloudFailing) { "Nube no disponible" }
    }
}

class FakeExplanationRepository : MarineExplanationRepository {
    var failing = false
    val requests = mutableListOf<Pair<String, UserAudience>>()

    override suspend fun explain(forecast: MarineForecast, audience: UserAudience): String {
        requests += forecast.zone.id to audience
        if (failing) throw IOException("Sin red")
        return "Explicación de ${forecast.zone.name} para ${audience.label}"
    }

    override suspend fun suggestFishingWindows(forecast: MarineForecast): String {
        requests += forecast.zone.id to UserAudience.FISHER
        if (failing) throw IOException("Sin red")
        return "Ventanas sugeridas para ${forecast.zone.name}"
    }

    override suspend fun answerQuestion(
        forecast: MarineForecast,
        audience: UserAudience,
        history: List<ChatMessage>,
        question: String,
    ): String {
        requests += forecast.zone.id to audience
        if (failing) throw IOException("Sin red")
        return "Respuesta ${history.size / 2 + 1}: $question"
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)
    override val settings: Flow<AppSettings> = state

    override suspend fun setWindUnit(unit: WindUnit) {
        state.value = state.value.copy(windUnit = unit)
    }

    override suspend fun setWaveUnit(unit: WaveUnit) {
        state.value = state.value.copy(waveUnit = unit)
    }

    override suspend fun setDefaultZone(zoneId: String) {
        state.value = state.value.copy(defaultZoneId = zoneId)
    }

    override suspend fun setDefaultAudience(audience: UserAudience) {
        state.value = state.value.copy(defaultAudience = audience)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = state.value.copy(themeMode = mode)
    }

    override suspend fun markAccountPromptSeen() {
        state.value = state.value.copy(accountPromptSeen = true)
    }
}

class FakeAlertRepository : PortAlertRepository {
    val stored = mutableMapOf<String, PortAlert>()
    var failing = false

    override suspend fun fetchAll(): List<PortAlert> {
        check(!failing) { "Nube no disponible" }
        return stored.values.toList()
    }

    override suspend fun save(alert: PortAlert) {
        check(!failing) { "Nube no disponible" }
        stored[alert.zoneId] = alert
    }

    override suspend fun delete(zoneId: String) {
        check(!failing) { "Nube no disponible" }
        stored -= zoneId
    }
}

class FakeAuthRepository : AuthRepository {
    override val account = MutableStateFlow<UserAccount?>(null)
    var failure: String? = null
    val resetEmails = mutableListOf<String>()
    val googleTokens = mutableListOf<String>()

    override suspend fun signIn(email: String, password: String) {
        failure?.let { throw AuthException(it) }
        account.value = UserAccount(uid = "uid-$email", email = email, displayName = null)
    }

    override suspend fun signUp(name: String, email: String, password: String) {
        failure?.let { throw AuthException(it) }
        account.value = UserAccount(uid = "uid-$email", email = email, displayName = name)
    }

    override suspend fun signInWithGoogle(idToken: String) {
        failure?.let { throw AuthException(it) }
        googleTokens += idToken
        account.value = UserAccount(uid = "google-$idToken", email = "rosa@gmail.com", displayName = "Rosa")
    }

    override suspend fun sendPasswordReset(email: String) {
        failure?.let { throw AuthException(it) }
        resetEmails += email
    }

    override fun signOut() {
        account.value = null
    }
}

class FakeProfileRepository : ProfileRepository {
    val profiles = mutableMapOf<String, UserProfile>()

    override suspend fun fetch(uid: String): UserProfile? = profiles[uid]

    override suspend fun saveName(uid: String, name: String) {
        profiles[uid] = (profiles[uid] ?: UserProfile()).copy(name = name)
    }

    override suspend fun savePreferences(uid: String, audience: UserAudience, homeZoneId: String) {
        profiles[uid] = (profiles[uid] ?: UserProfile()).copy(audience = audience, homeZoneId = homeZoneId)
    }
}

class FakeNoticeRepository : PortNoticeRepository {
    val stored = mutableListOf<PortNotice>()
    var failing = false

    override suspend fun fetch(zoneId: String): List<PortNotice> {
        check(!failing) { "Nube no disponible" }
        return PortNotice.newestFirst(stored.filter { it.zoneId == zoneId })
    }

    override suspend fun seed(notices: List<PortNotice>) {
        check(!failing) { "Nube no disponible" }
        stored.removeAll { notice -> notices.any { it.id == notice.id } }
        stored += notices
    }
}
