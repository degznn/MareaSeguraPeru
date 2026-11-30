package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience

interface MarineExplanationRepository {
    suspend fun explain(forecast: MarineForecast, audience: UserAudience): String
}
