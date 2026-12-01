package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortQuestionPromptTest {
    private val forecast = MarineForecast(
        zone = CoastalZones.pisco,
        current = MarineConditions(
            zone = CoastalZones.pisco,
            observedAt = "2026-12-01T09:00",
            waveHeightMeters = 0.8,
            waveDirectionDegrees = 200,
            wavePeriodSeconds = 9.0,
            windSpeedKmh = 10.0,
            windDirectionDegrees = 180,
        ),
        hourly = emptyList(),
    )

    @Test
    fun `incluye datos del puerto la pregunta y las reglas`() {
        val prompt = PortQuestionPrompt.build(forecast, UserAudience.FISHER, emptyList(), "¿Habrá viento a las 15?")

        assertTrue(prompt.contains("Pisco"))
        assertTrue(prompt.contains("ola 0.8 m"))
        assertTrue(prompt.contains("Pregunta nueva: ¿Habrá viento a las 15?"))
        assertTrue(prompt.contains("No afirmes que el mar es seguro"))
        assertFalse(prompt.contains("Conversación previa"))
    }

    @Test
    fun `incluye solo los ultimos mensajes del historial`() {
        val history = (1..8).map { ChatMessage(if (it % 2 == 1) ChatRole.USER else ChatRole.ASSISTANT, "mensaje $it") }

        val prompt = PortQuestionPrompt.build(forecast, UserAudience.BEACH_VISITOR, history, "¿Y mañana?")

        assertTrue(prompt.contains("Asistente: mensaje 8"))
        assertTrue(prompt.contains("Usuario: mensaje 3"))
        assertFalse(prompt.contains("mensaje 2\n"))
        assertTrue(prompt.contains("visitará la playa"))
    }
}
