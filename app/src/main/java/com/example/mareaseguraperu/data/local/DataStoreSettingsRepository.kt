package com.example.mareaseguraperu.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import com.example.mareaseguraperu.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "marea_segura_settings")

/**
 * Guarda los ajustes en Preferences DataStore. Valores desconocidos (de versiones futuras) vuelven al valor por defecto.
 */
class DataStoreSettingsRepository(context: Context) : SettingsRepository {
    private val dataStore = context.applicationContext.settingsDataStore
    private val defaults = AppSettings()

    override val settings: Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            windUnit = enumOrDefault(preferences[WIND_UNIT], defaults.windUnit),
            waveUnit = enumOrDefault(preferences[WAVE_UNIT], defaults.waveUnit),
            defaultZoneId = preferences[DEFAULT_ZONE] ?: defaults.defaultZoneId,
            defaultAudience = enumOrDefault(preferences[DEFAULT_AUDIENCE], defaults.defaultAudience),
            themeMode = enumOrDefault(preferences[THEME_MODE], defaults.themeMode),
            accountPromptSeen = preferences[ACCOUNT_PROMPT_SEEN] ?: defaults.accountPromptSeen,
        )
    }

    override suspend fun setWindUnit(unit: WindUnit) {
        dataStore.edit { it[WIND_UNIT] = unit.name }
    }

    override suspend fun setWaveUnit(unit: WaveUnit) {
        dataStore.edit { it[WAVE_UNIT] = unit.name }
    }

    override suspend fun setDefaultZone(zoneId: String) {
        dataStore.edit { it[DEFAULT_ZONE] = zoneId }
    }

    override suspend fun setDefaultAudience(audience: UserAudience) {
        dataStore.edit { it[DEFAULT_AUDIENCE] = audience.name }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun markAccountPromptSeen() {
        dataStore.edit { it[ACCOUNT_PROMPT_SEEN] = true }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default

    private companion object {
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val WAVE_UNIT = stringPreferencesKey("wave_unit")
        val DEFAULT_ZONE = stringPreferencesKey("default_zone")
        val DEFAULT_AUDIENCE = stringPreferencesKey("default_audience")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCOUNT_PROMPT_SEEN = booleanPreferencesKey("account_prompt_seen")
    }
}
