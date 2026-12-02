package com.example.mareaseguraperu.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OpenMeteoClient {
    private const val MARINE_BASE_URL = "https://marine-api.open-meteo.com/"
    private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(HttpClients.forecast)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val marineService: MarineWeatherService by lazy {
        retrofit(MARINE_BASE_URL).create(MarineWeatherService::class.java)
    }

    val weatherService: WeatherService by lazy {
        retrofit(WEATHER_BASE_URL).create(WeatherService::class.java)
    }
}
