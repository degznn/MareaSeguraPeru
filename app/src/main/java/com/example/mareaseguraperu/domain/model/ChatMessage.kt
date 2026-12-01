package com.example.mareaseguraperu.domain.model

enum class ChatRole { USER, ASSISTANT }

/**
 * Mensaje de la conversación "Pregúntale al puerto".
 */
data class ChatMessage(
    val role: ChatRole,
    val text: String,
)
