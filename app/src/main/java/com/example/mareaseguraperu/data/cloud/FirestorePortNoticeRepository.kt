package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.PortNotice
import com.example.mareaseguraperu.domain.repository.PortNoticeRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.Date

/**
 * Avisos por puerto en Firestore: avisos/{id} con puerto, titulo, detalle, fuente, fecha y prueba.
 */
class FirestorePortNoticeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : PortNoticeRepository {

    private val notices get() = firestore.collection(COLLECTION)

    override suspend fun fetch(zoneId: String): List<PortNotice> {
        // Filtro simple por puerto (sin índice compuesto); el orden por fecha se hace en el dominio.
        val documents = notices.whereEqualTo(PORT, zoneId).get(Source.SERVER).awaitResult().documents
        return PortNotice.newestFirst(documents.map { fromFields(it.id, it.data.orEmpty()) })
    }

    override suspend fun seed(notices: List<PortNotice>) {
        notices.forEach { notice -> this.notices.document(notice.id).set(toFields(notice)).awaitResult() }
    }

    companion object {
        const val COLLECTION = "avisos"
        const val PORT = "puerto"
        const val TITLE = "titulo"
        const val BODY = "detalle"
        const val SOURCE = "fuente"
        const val DATE = "fecha"
        const val TEST = "prueba"

        fun fromFields(id: String, fields: Map<String, Any?>): PortNotice = PortNotice(
            id = id,
            zoneId = fields[PORT] as? String ?: "",
            title = (fields[TITLE] as? String)?.takeIf { it.isNotBlank() } ?: "Aviso",
            body = fields[BODY] as? String ?: "",
            source = (fields[SOURCE] as? String)?.takeIf { it.isNotBlank() } ?: "Fuente no indicada",
            publishedAtMillis = when (val date = fields[DATE]) {
                is Timestamp -> date.toDate().time
                is Date -> date.time
                is Number -> date.toLong()
                else -> null
            },
            isTest = fields[TEST] as? Boolean ?: false,
        )

        fun toFields(notice: PortNotice): Map<String, Any?> = mapOf(
            PORT to notice.zoneId,
            TITLE to notice.title,
            BODY to notice.body,
            SOURCE to notice.source,
            DATE to notice.publishedAtMillis?.let { Timestamp(Date(it)) },
            TEST to notice.isTest,
        )
    }
}
