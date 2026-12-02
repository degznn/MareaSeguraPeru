package com.example.mareaseguraperu.domain.model

/**
 * Datos de la sección "Acerca de": versión de la app y fuentes que usa.
 */
object AboutInfo {
    val sources = listOf(
        "Open-Meteo Marine: oleaje, período y nivel del mar",
        "Open-Meteo Forecast: viento y ráfagas",
        "Google Gemini: explicaciones, ventanas de salida y chat",
        "Firebase Firestore: favoritos y alertas",
        "DIHIDRONAV: tabla oficial de mareas (enlace)",
    )

    /** Fotos de Unsplash usadas en la interfaz, con su autor. */
    val photoCredits = listOf(
        "Océano visto desde arriba: Ivan Bandura (Unsplash)",
        "Bote pesquero con gaviotas: Alex Voulgaris (Unsplash)",
        "Playa desde el aire: Aarom Ore (Unsplash)",
        "Torre de salvavidas al atardecer: Mauricio Artieda (Unsplash)",
        "Ola al atardecer: Silas Baisch (Unsplash)",
    )

    fun versionLabel(versionName: String, versionCode: Int): String = "Versión $versionName (compilación $versionCode)"
}
