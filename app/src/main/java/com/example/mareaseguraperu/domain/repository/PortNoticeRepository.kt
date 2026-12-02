package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.PortNotice

/**
 * Avisos por puerto guardados en la nube.
 */
interface PortNoticeRepository {
    suspend fun fetch(zoneId: String): List<PortNotice>

    /** Carga los avisos de prueba marcados como tales (solo para la demostración). */
    suspend fun seed(notices: List<PortNotice>)
}
