package com.example.mareaseguraperu.data.remote

import retrofit2.HttpException
import java.io.IOException

/**
 * Falta la clave de Gemini en esta compilación (local.properties).
 */
class AiNotConfiguredException : IllegalStateException("Falta GEMINI_API_KEY en local.properties.")

/**
 * Traduce el error de Gemini a un mensaje según su causa: sin conexión, sin clave, límite de uso o servidor.
 */
object AiErrorMessage {
    const val NO_CONNECTION = "Sin conexión: la IA necesita internet. Conéctate y vuelve a intentarlo."
    const val NOT_CONFIGURED = "La IA no está configurada en esta versión (falta la clave de Gemini)."
    const val LIMIT = "La IA alcanzó su límite de uso. Espera un minuto y vuelve a intentarlo."
    const val SERVER = "Gemini no responde en este momento. Inténtalo en unos minutos."
    const val GENERIC = "No se pudo generar la respuesta con IA. Inténtalo nuevamente."

    fun from(error: Throwable): String = when (error) {
        is AiNotConfiguredException -> NOT_CONFIGURED
        is HttpException -> when {
            error.code() == TOO_MANY_REQUESTS -> LIMIT
            error.code() >= SERVER_ERROR -> SERVER
            else -> GENERIC
        }
        is IOException -> NO_CONNECTION
        else -> GENERIC
    }

    private const val TOO_MANY_REQUESTS = 429
    private const val SERVER_ERROR = 500
}
