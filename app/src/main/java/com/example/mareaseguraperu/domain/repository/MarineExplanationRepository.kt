package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience

interface MarineExplanationRepository {
    suspend fun explain(forecast: MarineForecast, audience: UserAudience): String

    /** Compara los próximos días y señala franjas con menos viento y oleaje (siempre referencial). */
    suspend fun suggestFishingWindows(forecast: MarineForecast): String

    /** Responde una pregunta sobre el pronóstico del puerto, considerando la conversación previa. */
    suspend fun answerQuestion(
        forecast: MarineForecast,
        audience: UserAudience,
        history: List<ChatMessage>,
        question: String,
    ): String
}
