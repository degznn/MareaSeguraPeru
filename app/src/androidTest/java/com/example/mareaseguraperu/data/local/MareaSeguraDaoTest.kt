package com.example.mareaseguraperu.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MareaSeguraDaoTest {
    private lateinit var database: MareaSeguraDatabase

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, MareaSeguraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun favoritosSeGuardanYSeBorran() = runBlocking {
        val dao = database.favoriteZoneDao()

        dao.insert(FavoriteZoneEntity("ilo", addedAt = 1L))
        dao.insert(FavoriteZoneEntity("callao", addedAt = 2L))
        dao.deleteById("ilo")

        assertEquals(listOf("callao"), dao.observeAll().first().map { it.zoneId })
    }

    @Test
    fun cacheReemplazaElPronosticoDelMismoPuerto() = runBlocking {
        val dao = database.cachedForecastDao()

        dao.upsert(CachedForecastEntity("ilo", json = "{}", savedAt = 1L))
        dao.upsert(CachedForecastEntity("ilo", json = "{\"a\":1}", savedAt = 2L))

        assertEquals(2L, dao.findByZone("ilo")?.savedAt)
        assertNull(dao.findByZone("paita"))
    }
}
