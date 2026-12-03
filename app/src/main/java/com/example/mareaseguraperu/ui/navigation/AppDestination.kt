package com.example.mareaseguraperu.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.NavIcons

/**
 * Destinos de la barra de navegación inferior.
 */
enum class AppDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    /** Versión rellena para la sección activa. */
    val selectedIcon: ImageVector,
) {
    HOME(route = "inicio", labelRes = R.string.nav_home, icon = NavIcons.Home, selectedIcon = NavIcons.HomeFilled),
    FISHING(route = "pesca", labelRes = R.string.nav_fishing, icon = NavIcons.Boat, selectedIcon = NavIcons.BoatFilled),
    BEACH(route = "playa", labelRes = R.string.nav_beach, icon = NavIcons.Umbrella, selectedIcon = NavIcons.UmbrellaFilled),
    FAVORITES(route = "favoritos", labelRes = R.string.nav_favorites, icon = NavIcons.Heart, selectedIcon = NavIcons.HeartFilled),
    SETTINGS(route = "ajustes", labelRes = R.string.nav_settings, icon = NavIcons.Sliders, selectedIcon = NavIcons.SlidersFilled),
    ;

    companion object {
        val start = HOME

        fun fromRoute(route: String?): AppDestination = entries.firstOrNull { it.route == route } ?: start
    }
}
