package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.remote.MarineWeatherService
import com.example.mareaseguraperu.data.remote.OpenMeteoClient
import com.example.mareaseguraperu.data.remote.WeatherService
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.domain.repository.MarineRepository
import kotlin.math.roundToInt

class OpenMeteoMarineRepository(
    private val marineService: MarineWeatherService = OpenMeteoClient.marineService,
    private val weatherService: WeatherService = OpenMeteoClient.weatherService,
) : MarineRepository {

    override suspend fun getForecast(zone: CoastalZone): MarineForecast {
        val marineResponse = marineService.getMarineForecast(zone.latitude, zone.longitude)
        val weatherResponse = weatherService.getWeatherForecast(zone.latitude, zone.longitude)

        val marineCurrent = requireNotNull(marineResponse.current) { "No se recibieron condiciones marinas actuales." }
        val weatherCurrent = requireNotNull(weatherResponse.current) { "No se recibieron condiciones de viento actuales." }
        val marineHourly = requireNotNull(marineResponse.hourly) { "No se recibió el pronóstico marino." }
        val weatherHourly = requireNotNull(weatherResponse.hourly) { "No se recibió el pronóstico de viento." }

        val limit = minOf(
            marineHourly.time.size,
            marineHourly.wave_height.size,
            marineHourly.wave_direction.size,
            marineHourly.wave_period.size,
            weatherHourly.wind_speed_10m.size,
            weatherHourly.wind_direction_10m.size,
            24,
        )

        val hourly = (0 until limit).map { index ->
            MarineForecastPoint(
                time = marineHourly.time[index],
                waveHeightMeters = marineHourly.wave_height[index],
                waveDirectionDegrees = marineHourly.wave_direction[index].roundToInt(),
                wavePeriodSeconds = marineHourly.wave_period[index],
                windSpeedKmh = weatherHourly.wind_speed_10m[index],
                windDirectionDegrees = weatherHourly.wind_direction_10m[index].roundToInt(),
            )
        }

        return MarineForecast(
            zone = zone,
            current = MarineConditions(
                zone = zone,
                observedAt = marineCurrent.time,
                waveHeightMeters = marineCurrent.wave_height,
                waveDirectionDegrees = marineCurrent.wave_direction.roundToInt(),
                wavePeriodSeconds = marineCurrent.wave_period,
                windSpeedKmh = weatherCurrent.wind_speed_10m,
                windDirectionDegrees = weatherCurrent.wind_direction_10m.roundToInt(),
            ),
            hourly = hourly,
        )
    }
}
