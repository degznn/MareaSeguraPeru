package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.TestPortNotices
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Date

class FirestorePortNoticeRepositoryTest {
    @Test
    fun `guardar y leer un aviso conserva todos sus datos`() {
        val notice = TestPortNotices.all(nowMillis = 1_796_139_000_000L).first()

        val fields = FirestorePortNoticeRepository.toFields(notice)

        assertEquals(notice, FirestorePortNoticeRepository.fromFields(notice.id, fields))
    }

    @Test
    fun `lee la fecha como Timestamp de Firestore`() {
        val fields = mapOf("puerto" to "ilo", "titulo" to "Aviso", "fecha" to Timestamp(Date(1_000L)))

        assertEquals(1_000L, FirestorePortNoticeRepository.fromFields("a1", fields).publishedAtMillis)
    }

    @Test
    fun `campos faltantes usan valores claros y no se marca como prueba`() {
        val notice = FirestorePortNoticeRepository.fromFields("a2", mapOf("puerto" to "ilo"))

        assertEquals("Aviso", notice.title)
        assertEquals("Fuente no indicada", notice.source)
        assertNull(notice.publishedAtMillis)
        assertFalse(notice.isTest)
    }
}
