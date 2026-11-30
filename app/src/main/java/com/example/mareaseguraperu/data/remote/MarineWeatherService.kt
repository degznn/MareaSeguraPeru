package com.example.mareaseguraperu.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MarineWeatherService {
    @GET("v1/marine")
    suspend fun getMarineForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "wave_height,wave_direction,wave_period",
        @Query("hourly") hourly: String = "wave_height,wave_direction,wave_period,sea_level_height_msl",
        @Query("forecast_days") forecastDays: Int = 3,
        @Query("timezone") timezone: String = "America/Lima",
    ): MarineApiResponse
}
