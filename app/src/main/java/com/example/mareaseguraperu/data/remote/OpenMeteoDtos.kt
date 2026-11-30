package com.example.mareaseguraperu.data.remote

data class MarineApiResponse(
    val current: MarineCurrentDto?,
    val hourly: MarineHourlyDto?,
)

data class MarineCurrentDto(
    val time: String,
    val wave_height: Double,
    val wave_direction: Double,
    val wave_period: Double,
)

data class MarineHourlyDto(
    val time: List<String>,
    val wave_height: List<Double>,
    val wave_direction: List<Double>,
    val wave_period: List<Double>,
    val sea_level_height_msl: List<Double?>? = null,
)

data class WeatherApiResponse(
    val current: WeatherCurrentDto?,
    val hourly: WeatherHourlyDto?,
)

data class WeatherCurrentDto(
    val wind_speed_10m: Double,
    val wind_direction_10m: Double,
)

data class WeatherHourlyDto(
    val time: List<String>,
    val wind_speed_10m: List<Double>,
    val wind_direction_10m: List<Double>,
    val wind_gusts_10m: List<Double?>? = null,
)
