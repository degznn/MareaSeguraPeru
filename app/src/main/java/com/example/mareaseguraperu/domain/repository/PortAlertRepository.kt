package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.PortAlert

/**
 * Umbrales personales por puerto, guardados en la nube para no perderlos al cambiar de equipo.
 */
interface PortAlertRepository {
    suspend fun fetchAll(): List<PortAlert>

    suspend fun save(alert: PortAlert)

    suspend fun delete(zoneId: String)
}
