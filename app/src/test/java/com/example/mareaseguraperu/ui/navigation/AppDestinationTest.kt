package com.example.mareaseguraperu.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {
    @Test
    fun `encuentra el destino por su ruta`() {
        assertEquals(AppDestination.FISHING, AppDestination.fromRoute("pesca"))
        assertEquals(AppDestination.FAVORITES, AppDestination.fromRoute("favoritos"))
    }

    @Test
    fun `una ruta desconocida vuelve al inicio`() {
        assertEquals(AppDestination.HOME, AppDestination.fromRoute(null))
        assertEquals(AppDestination.HOME, AppDestination.fromRoute("otra"))
    }

    @Test
    fun `las rutas no se repiten`() {
        val routes = AppDestination.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }
}
