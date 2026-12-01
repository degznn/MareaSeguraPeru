package com.example.mareaseguraperu.ui.marine

import com.example.mareaseguraperu.domain.model.ChatMessage

/**
 * Conversación "Pregúntale al puerto": historial, si se espera respuesta y el último error.
 */
data class PortChatState(
    val messages: List<ChatMessage> = emptyList(),
    val isWaiting: Boolean = false,
    val errorMessage: String? = null,
)
