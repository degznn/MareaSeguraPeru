package com.example.mareaseguraperu.data.cloud

/**
 * Documento de Firestore dueño de los favoritos y alertas: el perfil de la cuenta o, sin sesión, la instalación.
 */
object CloudOwnerPath {
    const val USERS = "usuarios"
    const val INSTALLATIONS = "instalaciones"

    fun of(uid: String?, installationId: String): String =
        if (uid != null) "$USERS/$uid" else "$INSTALLATIONS/$installationId"
}
