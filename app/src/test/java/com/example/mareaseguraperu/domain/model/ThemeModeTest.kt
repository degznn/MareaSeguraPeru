package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {
    @Test
    fun `segun el sistema sigue al telefono`() {
        assertTrue(ThemeMode.SYSTEM.useDarkTheme(systemIsDark = true))
        assertFalse(ThemeMode.SYSTEM.useDarkTheme(systemIsDark = false))
    }

    @Test
    fun `claro y oscuro ignoran al sistema`() {
        assertFalse(ThemeMode.LIGHT.useDarkTheme(systemIsDark = true))
        assertTrue(ThemeMode.DARK.useDarkTheme(systemIsDark = false))
    }

    @Test
    fun `por defecto el tema sigue al sistema`() {
        assertEquals(ThemeMode.SYSTEM, AppSettings().themeMode)
    }
}
