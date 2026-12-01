package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.remote.GeminiCandidate
import com.example.mareaseguraperu.data.remote.GeminiContent
import com.example.mareaseguraperu.data.remote.GeminiPart
import com.example.mareaseguraperu.data.remote.GeminiRequest
import com.example.mareaseguraperu.data.remote.GeminiResponse
import com.example.mareaseguraperu.data.remote.GeminiService
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.UserAudience
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GeminiExplanationRepositoryTest {
    @Test
    fun `une el texto devuelto por Gemini`() = runBlocking {
        val service = FakeGeminiService(listOf("Oleaje moderado. ", "Revisa los avisos oficiales."))
        val repository = GeminiExplanationRepository(service = service, apiKey = "clave-de-prueba", model = "modelo")

        val text = repository.explain(forecast(), UserAudience.FISHER)

        assertEquals("Oleaje moderado. Revisa los avisos oficiales.", text)
        assertEquals("modelo", service.lastModel)
        assertTrue(service.lastPrompt.contains("Mollendo"))
    }

    @Test
    fun `falla con mensaje claro si no hay clave`() = runBlocking {
        val repository = GeminiExplanationRepository(service = FakeGeminiService(listOf("x")), apiKey = "")

        try {
            repository.explain(forecast(), UserAudience.BEACH_VISITOR)
            fail("Se esperaba un error por falta de clave")
        } catch (error: IllegalStateException) {
            assertTrue(error.message.orEmpty().contains("GEMINI_API_KEY"))
        }
    }

    private class FakeGeminiService(private val parts: List<String>) : GeminiService {
        var lastModel = ""
        var lastPrompt = ""

        override suspend fun generateContent(model: String, apiKey: String, request: GeminiRequest): GeminiResponse {
            lastModel = model
            lastPrompt = request.contents.first().parts.first().text.orEmpty()
            return GeminiResponse(
                candidates = listOf(GeminiCandidate(GeminiContent(parts = parts.map { GeminiPart(it) }))),
            )
        }
    }

    private fun forecast() = MarineForecast(
        zone = CoastalZones.mollendo,
        current = MarineConditions(
            zone = CoastalZones.mollendo,
            observedAt = "2026-11-30T10:00",
            waveHeightMeters = 1.5,
            waveDirectionDegrees = 200,
            wavePeriodSeconds = 10.0,
            windSpeedKmh = 12.0,
            windDirectionDegrees = 180,
        ),
        hourly = emptyList(),
    )

    @Test
    fun `una respuesta vacia de Gemini se trata como error`() = runBlocking {
        val repository = GeminiExplanationRepository(
            service = FakeGeminiService(listOf("   ")),
            apiKey = "clave-de-prueba",
            model = "modelo",
        )

        try {
            repository.explain(forecast(), UserAudience.FISHER)
            fail("Se esperaba un error por respuesta vacía")
        } catch (error: IllegalStateException) {
            assertTrue(error.message.orEmpty().contains("no devolvió"))
        }
    }

    @Test
    fun `el prompt enviado depende del perfil`() = runBlocking {
        val service = FakeGeminiService(listOf("ok"))
        val repository = GeminiExplanationRepository(service = service, apiKey = "clave-de-prueba", model = "modelo")

        repository.explain(forecast(), UserAudience.BEACH_VISITOR)

        assertTrue(service.lastPrompt.contains("playa"))
    }

    @Test
    fun `las ventanas de salida usan su propio prompt`() = runBlocking {
        val service = FakeGeminiService(listOf("Franja sugerida"))
        val repository = GeminiExplanationRepository(service = service, apiKey = "clave-de-prueba", model = "modelo")

        val text = repository.suggestFishingWindows(forecast())

        assertEquals("Franja sugerida", text)
        assertTrue(service.lastPrompt.contains("franjas horarias"))
    }

    @Test
    fun `las preguntas incluyen el historial en el prompt`() = runBlocking {
        val service = FakeGeminiService(listOf("Respuesta"))
        val repository = GeminiExplanationRepository(service = service, apiKey = "clave-de-prueba", model = "modelo")
        val history = listOf(ChatMessage(ChatRole.USER, "¿Cómo está el viento?"), ChatMessage(ChatRole.ASSISTANT, "Suave."))

        val text = repository.answerQuestion(forecast(), UserAudience.FISHER, history, "¿Y a las 15?")

        assertEquals("Respuesta", text)
        assertTrue(service.lastPrompt.contains("Usuario: ¿Cómo está el viento?"))
        assertTrue(service.lastPrompt.contains("Pregunta nueva: ¿Y a las 15?"))
    }
}
