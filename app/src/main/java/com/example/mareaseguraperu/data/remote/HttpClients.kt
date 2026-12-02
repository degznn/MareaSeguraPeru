package com.example.mareaseguraperu.data.remote

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Clientes HTTP con tiempo máximo por consulta. Sin este límite, una red mala (por ejemplo, DNS que no
 * responde) dejaba la pantalla en "Consultando…" indefinidamente en vez de mostrar el pronóstico guardado.
 */
object HttpClients {
    private const val CONNECT_SECONDS = 10L
    private const val FORECAST_CALL_SECONDS = 20L
    private const val AI_CALL_SECONDS = 45L

    /** Para Open-Meteo: respuestas pequeñas, conviene fallar rápido y usar la caché. */
    val forecast: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(FORECAST_CALL_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    /** Para Gemini: generar texto puede tardar más que una consulta de datos. */
    val ai: OkHttpClient by lazy {
        forecast.newBuilder()
            .readTimeout(AI_CALL_SECONDS, TimeUnit.SECONDS)
            .callTimeout(AI_CALL_SECONDS, TimeUnit.SECONDS)
            .build()
    }
}
