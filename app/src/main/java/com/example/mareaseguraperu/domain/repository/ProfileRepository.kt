package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.UserAudience

/**
 * Perfil guardado en la nube para cada cuenta. Los campos pueden faltar si se crearon en otra versión de la app.
 */
data class UserProfile(
    val name: String? = null,
    val audience: UserAudience? = null,
    val homeZoneId: String? = null,
) {
    val hasPreferences: Boolean
        get() = audience != null || homeZoneId != null
}

/**
 * Lee y actualiza el perfil de una cuenta. Cada guardado solo cambia los campos indicados.
 */
interface ProfileRepository {
    suspend fun fetch(uid: String): UserProfile?

    suspend fun saveName(uid: String, name: String)

    suspend fun savePreferences(uid: String, audience: UserAudience, homeZoneId: String)
}
