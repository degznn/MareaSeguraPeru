package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.repository.CloudFavoritesDataSource
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

/**
 * Guarda los favoritos en Firestore: {dueño}/favoritos/{puerto}, donde el dueño es usuarios/{uid} o instalaciones/{id}.
 */
class FirestoreFavoritesDataSource(
    private val ownerPath: () -> String,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : CloudFavoritesDataSource {

    private val favorites
        get() = firestore.document(ownerPath()).collection(FAVORITES)

    override suspend fun save(zone: CoastalZone) {
        val data = mapOf(
            "zoneId" to zone.id,
            "name" to zone.name,
            "region" to zone.region,
            "savedAt" to FieldValue.serverTimestamp(),
        )
        favorites.document(zone.id).set(data).awaitResult()
    }

    override suspend fun delete(zoneId: String) {
        favorites.document(zoneId).delete().awaitResult()
    }

    override suspend fun fetchIds(): Set<String> =
        favorites.get(Source.SERVER).awaitResult().documents.map { it.id }.toSet()

    private companion object {
        const val FAVORITES = "favoritos"
    }
}
