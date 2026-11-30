package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.BuildConfig
import com.example.mareaseguraperu.data.remote.GeminiClient
import com.example.mareaseguraperu.data.remote.GeminiContent
import com.example.mareaseguraperu.data.remote.GeminiGenerationConfig
import com.example.mareaseguraperu.data.remote.GeminiPart
import com.example.mareaseguraperu.data.remote.GeminiRequest
import com.example.mareaseguraperu.data.remote.GeminiService
import com.example.mareaseguraperu.domain.model.MarineExplanationPrompt
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.MarineExplanationRepository

class GeminiExplanationRepository(
    private val service: GeminiService = GeminiClient.service,
    private val apiKey: String = BuildConfig.GEMINI_API_KEY,
    private val model: String = DEFAULT_MODEL,
) : MarineExplanationRepository {

    override suspend fun explain(forecast: MarineForecast, audience: UserAudience): String {
        check(apiKey.isNotBlank()) { "Falta GEMINI_API_KEY en local.properties." }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(MarineExplanationPrompt.build(forecast, audience)))),
            ),
            generationConfig = GeminiGenerationConfig(temperature = TEMPERATURE),
        )
        val response = service.generateContent(model, apiKey, request)
        val text = response.candidates.orEmpty()
            .firstOrNull()
            ?.content
            ?.parts
            .orEmpty()
            .mapNotNull { it.text }
            .joinToString(separator = "")
            .trim()

        check(text.isNotBlank()) { "Gemini no devolvió una explicación." }
        return text
    }

    private companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val TEMPERATURE = 0.4
    }
}
