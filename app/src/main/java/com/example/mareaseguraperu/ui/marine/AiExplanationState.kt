package com.example.mareaseguraperu.ui.marine

/**
 * Estados de la explicación generada con IA: sin pedir, cargando, éxito o error.
 */
sealed interface AiExplanationState {
    data object Idle : AiExplanationState
    data object Loading : AiExplanationState
    data class Success(val text: String) : AiExplanationState
    data class Error(val message: String) : AiExplanationState
}
