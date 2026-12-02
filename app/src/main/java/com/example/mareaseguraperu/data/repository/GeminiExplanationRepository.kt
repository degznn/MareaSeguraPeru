package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.BuildConfig
import com.example.mareaseguraperu.data.remote.AiNotConfiguredException
import com.example.mareaseguraperu.data.remote.GeminiClient
import com.example.mareaseguraperu.data.remote.GeminiContent
import com.example.mareaseguraperu.data.remote.GeminiGenerationConfig
import com.example.mareaseguraperu.data.remote.GeminiPart
import com.example.mareaseguraperu.data.remote.GeminiRequest
import com.example.mareaseguraperu.data.remote.GeminiService
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.FishingWindowPrompt
import com.example.mareaseguraperu.domain.model.MarineExplanationPrompt
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.PortQuestionPrompt
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.MarineExplanationRepository

class GeminiExplanationRepository(
    private val service: GeminiService = GeminiClient.service,
    private val apiKey: String = BuildConfig.GEMINI_API_KEY,
    private val model: String = DEFAULT_MODEL,
) : MarineExplanationRepository {

    override suspend fun explain(forecast: MarineForecast, audience: UserAudience): String =
        generate(MarineExplanationPrompt.build(forecast, audience))

    override suspend fun suggestFishingWindows(forecast: MarineForecast): String =
        generate(FishingWindowPrompt.build(forecast))

    override suspend fun answerQuestion(
        forecast: MarineForecast,
        audience: UserAudience,
        history: List<ChatMessage>,
        question: String,
    ): String = generate(PortQuestionPrompt.build(forecast, audience, history, question))

    private suspend fun generate(prompt: String): String {
        if (apiKey.isBlank()) throw AiNotConfiguredException()

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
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
