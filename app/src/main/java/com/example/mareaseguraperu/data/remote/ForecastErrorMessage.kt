package com.example.mareaseguraperu.data.remote

import retrofit2.HttpException
import java.io.IOException

/**
 * Traduce el error de la consulta del pronóstico a un mensaje claro según su causa.
 */
object ForecastErrorMessage {
    const val NO_CONNECTION =
        "No hay conexión a internet. Revisa tus datos móviles o Wi-Fi e inténtalo nuevamente."
    const val SERVER =
        "El servicio de pronóstico no responde en este momento. Inténtalo nuevamente en unos minutos."
    const val REQUEST =
        "No se pudo consultar el pronóstico de este puerto. Inténtalo nuevamente más tarde."
    const val UNKNOWN =
        "No se pudieron consultar las condiciones marítimas. Inténtalo nuevamente."

    fun from(error: Throwable): String = when (error) {
        is HttpException -> if (error.code() >= 500) SERVER else REQUEST
        is IOException -> NO_CONNECTION
        else -> UNKNOWN
    }
}
