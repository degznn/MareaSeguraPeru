package com.example.mareaseguraperu.domain.model

/**
 * Tema de la app: seguir al sistema o fijar claro u oscuro (útil de noche en el muelle).
 */
enum class ThemeMode(val label: String) {
    SYSTEM("Según el sistema"),
    LIGHT("Claro"),
    DARK("Oscuro"),
    ;

    /** Indica si se debe usar el tema oscuro, dado lo que pide el sistema. */
    fun useDarkTheme(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }
}
