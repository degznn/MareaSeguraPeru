package com.example.mareaseguraperu.domain.model

/**
 * Preferencias del usuario. Por defecto: km/h, metros, Mollendo, perfil Pesca y tema según el sistema.
 */
data class AppSettings(
    val windUnit: WindUnit = WindUnit.KMH,
    val waveUnit: WaveUnit = WaveUnit.METERS,
    val defaultZoneId: String = CoastalZones.mollendo.id,
    val defaultAudience: UserAudience = UserAudience.FISHER,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** La pantalla de cuenta se ofrece una sola vez al abrir la app por primera vez. */
    val accountPromptSeen: Boolean = false,
) {
    /** Puerto por defecto del catálogo; si el id guardado ya no existe, vuelve a Mollendo. */
    val defaultZone: CoastalZone
        get() = CoastalZones.available.firstOrNull { it.id == defaultZoneId } ?: CoastalZones.mollendo
}
