package com.example.mareaseguraperu.ui.marine

/**
 * Estado de la copia de favoritos en Firebase Firestore.
 */
enum class CloudSyncStatus(val message: String) {
    IDLE(""),
    SYNCING("Sincronizando favoritos con la nube..."),
    SYNCED("Favoritos guardados en la nube (Firebase)."),
    ERROR("No se pudo sincronizar con la nube. Tus favoritos siguen guardados en este equipo."),
}
