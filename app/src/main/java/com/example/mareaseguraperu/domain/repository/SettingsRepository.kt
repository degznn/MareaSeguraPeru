package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setWindUnit(unit: WindUnit)

    suspend fun setWaveUnit(unit: WaveUnit)

    suspend fun setDefaultZone(zoneId: String)

    suspend fun setDefaultAudience(audience: UserAudience)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun markAccountPromptSeen()
}
