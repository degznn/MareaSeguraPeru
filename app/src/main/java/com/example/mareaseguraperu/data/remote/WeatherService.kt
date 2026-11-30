package com.example.mareaseguraperu.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {
    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "wind_speed_10m,wind_direction_10m",
        @Query("hourly") hourly: String = "wind_speed_10m,wind_direction_10m,wind_gusts_10m",
        @Query("forecast_days") forecastDays: Int = 3,
        @Query("timezone") timezone: String = "America/Lima",
    ): WeatherApiResponse
}
