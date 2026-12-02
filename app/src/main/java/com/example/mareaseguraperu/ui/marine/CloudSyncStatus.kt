package com.example.mareaseguraperu.ui.marine

/**
 * Estado de la copia de favoritos en Firebase Firestore.
 */
enum class CloudSyncStatus(val message: String) {
    IDLE(""),
    SYNCING("Sincronizando…"),
    SYNCED("Guardados en la nube"),
    ERROR("Sin sincronizar · siguen guardados en este teléfono"),
    ;

    /**
     * "Guardados en la nube" solo con sesión iniciada (copia verificada en la cuenta);
     * sin cuenta se dice simplemente que los puertos quedaron guardados.
     */
    fun messageFor(signedIn: Boolean): String =
        if (this == SYNCED && !signedIn) SAVED_WITHOUT_ACCOUNT else message

    companion object {
        const val SAVED_WITHOUT_ACCOUNT = "Puertos guardados"
    }
}
