package com.example.mareaseguraperu.domain.model

/**
 * Frases que la app no debe mostrar nunca: darían a entender que el mar o la playa no tienen riesgo.
 * Se envían como regla a Gemini y una prueba revisa que no aparezcan en los textos propios de la app.
 */
object ForbiddenPhrases {
    val phrases = listOf(
        "playa segura",
        "mar seguro",
        "puedes ingresar",
        "no existe peligro",
        "no hay peligro",
        "se recomienda bañarse",
        "es apto",
    )

    /** Instrucción para los prompts de Gemini. */
    val promptRule: String =
        "- Nunca uses expresiones como ${phrases.joinToString { "\"$it\"" }} ni otras que den a entender ausencia de riesgo."

    /** Frases prohibidas que aparecen en [text], sin importar mayúsculas. */
    fun findIn(text: String): List<String> = phrases.filter { text.contains(it, ignoreCase = true) }
}
