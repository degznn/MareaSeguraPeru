package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ForbiddenPhrasesTest {
    private val conditions = MarineConditions(
        zone = CoastalZones.mollendo,
        observedAt = "2026-12-02T10:00",
        waveHeightMeters = 1.8,
        waveDirectionDegrees = 200,
        wavePeriodSeconds = 13.0,
        windSpeedKmh = 18.0,
        windDirectionDegrees = 180,
    )
    private val forecast = MarineForecast(zone = CoastalZones.mollendo, current = conditions, hourly = emptyList())

    @Test
    fun `detecta las frases sin importar mayusculas`() {
        assertEquals(listOf("playa segura"), ForbiddenPhrases.findIn("Hoy es una Playa Segura"))
        assertTrue(ForbiddenPhrases.findIn("Revisa los avisos oficiales").isEmpty())
    }

    @Test
    fun `los textos de la app no usan frases prohibidas`() {
        // Las pruebas se ejecutan desde la carpeta del módulo app.
        val strings = File("src/main/res/values/strings.xml").readText()
        val texts = listOf(strings) +
            BeachAdvice.forConditions(conditions) +
            MarineConditionLevel.entries.flatMap { listOf(it.title, it.summary, it.shortSummary) }

        texts.forEach { text -> assertTrue(ForbiddenPhrases.findIn(text).toString(), ForbiddenPhrases.findIn(text).isEmpty()) }
    }

    @Test
    fun `todos los prompts de Gemini prohiben las frases`() {
        val prompts = UserAudience.entries.map { MarineExplanationPrompt.build(forecast, it) } +
            FishingWindowPrompt.build(forecast) +
            PortQuestionPrompt.build(forecast, UserAudience.BEACH_VISITOR, emptyList(), "¿Puedo ir hoy?")

        prompts.forEach { prompt -> assertTrue(prompt.contains(ForbiddenPhrases.promptRule)) }
    }
}
