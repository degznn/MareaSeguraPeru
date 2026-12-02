package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.ProfileRepository
import com.example.mareaseguraperu.domain.repository.UserProfile
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/**
 * Perfil en Firestore: usuarios/{uid} con nombre, público (Pesca o Playa) y puerto habitual.
 * Los favoritos y alertas de la cuenta cuelgan del mismo documento.
 */
class FirestoreProfileRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : ProfileRepository {

    private fun profile(uid: String) = firestore.collection(CloudOwnerPath.USERS).document(uid)

    override suspend fun fetch(uid: String): UserProfile? {
        val document = profile(uid).get().awaitResult()
        return document.data?.let(::fromFields)
    }

    override suspend fun saveName(uid: String, name: String) {
        merge(uid, mapOf(NAME to name.trim()))
    }

    override suspend fun savePreferences(uid: String, audience: UserAudience, homeZoneId: String) {
        merge(uid, mapOf(AUDIENCE to audience.name, HOME_ZONE to homeZoneId))
    }

    private suspend fun merge(uid: String, fields: Map<String, Any>) {
        profile(uid).set(fields + (UPDATED_AT to FieldValue.serverTimestamp()), SetOptions.merge()).awaitResult()
    }

    companion object {
        const val NAME = "nombre"
        const val AUDIENCE = "publico"
        const val HOME_ZONE = "puertoHabitual"
        private const val UPDATED_AT = "actualizadoEn"

        /** Convierte el documento en perfil; un público desconocido se ignora en lugar de fallar. */
        fun fromFields(fields: Map<String, Any?>): UserProfile = UserProfile(
            name = (fields[NAME] as? String)?.takeIf { it.isNotBlank() },
            audience = UserAudience.entries.firstOrNull { it.name == fields[AUDIENCE] },
            homeZoneId = (fields[HOME_ZONE] as? String)?.takeIf { it.isNotBlank() },
        )
    }
}
