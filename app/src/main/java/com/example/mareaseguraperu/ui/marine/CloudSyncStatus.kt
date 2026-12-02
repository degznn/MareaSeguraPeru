package com.example.mareaseguraperu.ui.marine

/**
 * Estado de la copia de favoritos en Firebase Firestore.
 */
enum class CloudSyncStatus(val message: String) {
    IDLE(""),
    SYNCING("Sincronizando…"),
    SYNCED("Guardados en la nube"),
    ERROR("Sin sincronizar · siguen guardados en este teléfono"),
}
