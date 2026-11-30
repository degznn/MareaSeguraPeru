package com.example.mareaseguraperu.data.remote

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
)

data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null,
)

data class GeminiPart(
    val text: String?,
)

data class GeminiGenerationConfig(
    val temperature: Double,
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?,
)

data class GeminiCandidate(
    val content: GeminiContent?,
)
