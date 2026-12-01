package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.repository.CloudFavoritesDataSource
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class SyncedFavoriteZoneRepositoryTest {
    private val local = FakeLocalRepository()
    private val cloud = FakeCloud()
    private val repository = SyncedFavoriteZoneRepository(local, cloud)

    @Test
    fun `toggle guarda y luego quita el favorito en local y en la nube`() = runBlocking {
        repository.toggle(CoastalZones.ilo)
        assertEquals(setOf("ilo"), local.ids.value)
        assertEquals(setOf("ilo"), cloud.ids)

        repository.toggle(CoastalZones.ilo)
        assertEquals(emptySet<String>(), local.ids.value)
        assertEquals(emptySet<String>(), cloud.ids)
    }

    @Test
    fun `si la nube falla el favorito local se conserva`() = runBlocking {
        cloud.failing = true

        try {
            repository.add(CoastalZones.paita)
            fail("Se esperaba un error de la nube")
        } catch (error: IllegalStateException) {
            assertEquals(setOf("paita"), local.ids.value)
        }
    }

    @Test
    fun `sincronizar trae los de la nube y sube los locales`() = runBlocking {
        cloud.ids += "callao"
        local.ids.value = setOf("pisco")

        repository.syncWithCloud()

        assertEquals(setOf("pisco", "callao"), local.ids.value)
        assertEquals(setOf("pisco", "callao"), cloud.ids)
    }

    private class FakeLocalRepository : FavoriteZoneRepository {
        val ids = MutableStateFlow<Set<String>>(emptySet())

        override fun observeFavoriteIds(): Flow<Set<String>> = ids

        override suspend fun add(zone: CoastalZone) {
            ids.value = ids.value + zone.id
        }

        override suspend fun remove(zoneId: String) {
            ids.value = ids.value - zoneId
        }

        override suspend fun toggle(zone: CoastalZone) {
            if (zone.id in ids.value) remove(zone.id) else add(zone)
        }
    }

    private class FakeCloud : CloudFavoritesDataSource {
        val ids = mutableSetOf<String>()
        var failing = false

        override suspend fun save(zone: CoastalZone) {
            check(!failing) { "Sin conexión" }
            ids += zone.id
        }

        override suspend fun delete(zoneId: String) {
            check(!failing) { "Sin conexión" }
            ids -= zoneId
        }

        override suspend fun fetchIds(): Set<String> {
            check(!failing) { "Sin conexión" }
            return ids.toSet()
        }
    }

    @Test
    fun `si la nube falla al quitar el favorito igual se quita en el equipo`() = runBlocking {
        repository.add(CoastalZones.ilo)
        cloud.failing = true

        try {
            repository.remove("ilo")
            fail("Se esperaba un error de la nube")
        } catch (error: IllegalStateException) {
            assertEquals(emptySet<String>(), local.ids.value)
        }
    }

    @Test
    fun `sincronizar ignora ids de la nube que no son puertos conocidos`() = runBlocking {
        cloud.ids += "puerto-inexistente"

        repository.syncWithCloud()

        assertEquals(emptySet<String>(), local.ids.value)
    }
}
