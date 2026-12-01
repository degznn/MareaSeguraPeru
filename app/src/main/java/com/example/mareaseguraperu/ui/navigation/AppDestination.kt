package com.example.mareaseguraperu.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la barra de navegación inferior.
 */
enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME(route = "inicio", label = "Inicio", icon = Icons.Default.Home),
    FISHING(route = "pesca", label = "Pesca", icon = Icons.Default.List),
    BEACH(route = "playa", label = "Playa", icon = Icons.Default.Place),
    FAVORITES(route = "favoritos", label = "Favoritos", icon = Icons.Default.Favorite),
    SETTINGS(route = "ajustes", label = "Ajustes", icon = Icons.Default.Settings),
    ;

    companion object {
        val start = HOME

        fun fromRoute(route: String?): AppDestination = entries.firstOrNull { it.route == route } ?: start
    }
}
