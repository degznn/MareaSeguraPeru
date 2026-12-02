package com.example.mareaseguraperu.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.MarineIcons

/**
 * Destinos de la barra de navegación inferior.
 */
enum class AppDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(route = "inicio", labelRes = R.string.nav_home, icon = Icons.Default.Home),
    FISHING(route = "pesca", labelRes = R.string.nav_fishing, icon = Icons.AutoMirrored.Filled.List),
    BEACH(route = "playa", labelRes = R.string.nav_beach, icon = MarineIcons.Beach),
    FAVORITES(route = "favoritos", labelRes = R.string.nav_favorites, icon = Icons.Default.Favorite),
    SETTINGS(route = "ajustes", labelRes = R.string.nav_settings, icon = Icons.Default.Settings),
    ;

    companion object {
        val start = HOME

        fun fromRoute(route: String?): AppDestination = entries.firstOrNull { it.route == route } ?: start
    }
}
