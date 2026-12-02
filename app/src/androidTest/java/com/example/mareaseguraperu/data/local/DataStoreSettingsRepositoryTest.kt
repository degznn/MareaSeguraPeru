package com.example.mareaseguraperu.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreSettingsRepositoryTest {
    private val repository = DataStoreSettingsRepository(InstrumentationRegistry.getInstrumentation().targetContext)

    @After
    fun restoreDefaults() = runBlocking {
        repository.setWindUnit(WindUnit.KMH)
        repository.setWaveUnit(WaveUnit.METERS)
        repository.setDefaultZone("mollendo")
        repository.setDefaultAudience(UserAudience.FISHER)
        repository.setThemeMode(ThemeMode.SYSTEM)
    }

    @Test
    fun losAjustesGuardadosSeLeenDeVuelta() = runBlocking {
        repository.setWindUnit(WindUnit.KNOTS)
        repository.setWaveUnit(WaveUnit.FEET)
        repository.setDefaultZone("ilo")
        repository.setDefaultAudience(UserAudience.BEACH_VISITOR)
        repository.setThemeMode(ThemeMode.DARK)

        val settings = repository.settings.first()

        assertEquals(WindUnit.KNOTS, settings.windUnit)
        assertEquals(WaveUnit.FEET, settings.waveUnit)
        assertEquals("ilo", settings.defaultZone.id)
        assertEquals(UserAudience.BEACH_VISITOR, settings.defaultAudience)
        assertEquals(ThemeMode.DARK, settings.themeMode)
    }
}
