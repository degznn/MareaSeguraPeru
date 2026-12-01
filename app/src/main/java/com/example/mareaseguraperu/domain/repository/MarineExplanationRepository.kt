package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience

interface MarineExplanationRepository {
    suspend fun explain(forecast: MarineForecast, audience: UserAudience): String

    /** Compara los próximos días y señala franjas con menos viento y oleaje (siempre referencial). */
    suspend fun suggestFishingWindows(forecast: MarineForecast): String
}
