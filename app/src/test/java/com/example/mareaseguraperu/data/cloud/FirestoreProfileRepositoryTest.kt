package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.repository.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FirestoreProfileRepositoryTest {
    @Test
    fun `lee nombre, publico y puerto habitual`() {
        val profile = FirestoreProfileRepository.fromFields(
            mapOf("nombre" to "Rosa", "publico" to "BEACH_VISITOR", "puertoHabitual" to "ilo"),
        )

        assertEquals(UserProfile(name = "Rosa", audience = UserAudience.BEACH_VISITOR, homeZoneId = "ilo"), profile)
    }

    @Test
    fun `ignora campos vacios o desconocidos`() {
        val profile = FirestoreProfileRepository.fromFields(mapOf("nombre" to " ", "publico" to "SURFER", "puertoHabitual" to 3))

        assertEquals(UserProfile(), profile)
        assertFalse(profile.hasPreferences)
    }
}
