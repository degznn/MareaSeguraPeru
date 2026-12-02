package com.example.mareaseguraperu.ui.marine

import com.example.mareaseguraperu.domain.model.PortNotice

/**
 * Estados de los avisos del puerto: cargando, sin avisos, error o lista.
 */
sealed interface PortNoticesState {
    data object Loading : PortNoticesState
    data object Empty : PortNoticesState
    data class Error(val message: String) : PortNoticesState
    data class Loaded(val notices: List<PortNotice>) : PortNoticesState
}
