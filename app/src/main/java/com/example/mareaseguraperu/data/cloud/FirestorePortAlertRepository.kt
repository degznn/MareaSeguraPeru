package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.repository.PortAlertRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Guarda los umbrales en Firestore: instalaciones/{id}/alertas/{puerto}.
 */
class FirestorePortAlertRepository(
    private val installationId: String,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : PortAlertRepository {

    private val alerts
        get() = firestore.collection(INSTALLATIONS).document(installationId).collection(ALERTS)

    override suspend fun fetchAll(): List<PortAlert> =
        alerts.get().awaitResult().documents.map { document ->
            PortAlert(
                zoneId = document.id,
                maxWaveMeters = document.getDouble(MAX_WAVE),
                maxWindKmh = document.getDouble(MAX_WIND),
            )
        }

    override suspend fun save(alert: PortAlert) {
        val data = mapOf(
            MAX_WAVE to alert.maxWaveMeters,
            MAX_WIND to alert.maxWindKmh,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        alerts.document(alert.zoneId).set(data).awaitResult()
    }

    override suspend fun delete(zoneId: String) {
        alerts.document(zoneId).delete().awaitResult()
    }

    private companion object {
        const val INSTALLATIONS = "instalaciones"
        const val ALERTS = "alertas"
        const val MAX_WAVE = "maxOlaMetros"
        const val MAX_WIND = "maxVientoKmh"
    }
}
