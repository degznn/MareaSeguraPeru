package com.example.mareaseguraperu.data.repository

import com.example.mareaseguraperu.data.remote.MarineApiResponse
import com.example.mareaseguraperu.data.remote.MarineCurrentDto
import com.example.mareaseguraperu.data.remote.MarineHourlyDto
import com.example.mareaseguraperu.data.remote.MarineWeatherService
import com.example.mareaseguraperu.data.remote.WeatherApiResponse
import com.example.mareaseguraperu.data.remote.WeatherCurrentDto
import com.example.mareaseguraperu.data.remote.WeatherHourlyDto
import com.example.mareaseguraperu.data.remote.WeatherService
import com.example.mareaseguraperu.domain.model.CoastalZones
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenMeteoMarineRepositoryTest {
    private val hours = (0..5).map { "2026-11-30T0$it:00" }

    @Test
    fun `pronostico horario empieza en la hora actual`() = runBlocking {
        val repository = OpenMeteoMarineRepository(
            marineService = FakeMarineService(currentTime = "2026-11-30T02:15"),
            weatherService = FakeWeatherService(),
        )

        val forecast = repository.getForecast(CoastalZones.callao)

        assertEquals("2026-11-30T02:00", forecast.hourly.first().time)
        assertEquals(4, forecast.hourly.size)
    }

    @Test
    fun `pronostico horario conserva direcciones y periodo`() = runBlocking {
        val repository = OpenMeteoMarineRepository(
            marineService = FakeMarineService(currentTime = "2026-11-30T00:00"),
            weatherService = FakeWeatherService(),
        )

        val point = repository.getForecast(CoastalZones.callao).hourly[1]

        assertEquals(201, point.waveDirectionDegrees)
        assertEquals(11.0, point.wavePeriodSeconds, 0.001)
        assertEquals(181, point.windDirectionDegrees)
    }

    @Test
    fun `rafaga usa el viento promedio cuando falta el dato`() = runBlocking {
        val repository = OpenMeteoMarineRepository(
            marineService = FakeMarineService(currentTime = "2026-11-30T00:00"),
            weatherService = FakeWeatherService(),
        )

        val hourly = repository.getForecast(CoastalZones.callao).hourly

        assertEquals(20.0, hourly[1].windGustKmh, 0.001)
        assertEquals(hourly[2].windSpeedKmh, hourly[2].windGustKmh, 0.001)
    }

    @Test
    fun `nivel del mar se conserva y queda vacio si falta el dato`() = runBlocking {
        val repository = OpenMeteoMarineRepository(
            marineService = FakeMarineService(currentTime = "2026-11-30T00:00"),
            weatherService = FakeWeatherService(),
        )

        val hourly = repository.getForecast(CoastalZones.callao).hourly

        assertEquals(0.2, hourly[2].seaLevelMeters!!, 0.001)
        assertEquals(null, hourly[3].seaLevelMeters)
    }

    private inner class FakeMarineService(private val currentTime: String) : MarineWeatherService {
        override suspend fun getMarineForecast(
            latitude: Double,
            longitude: Double,
            current: String,
            hourly: String,
            forecastDays: Int,
            timezone: String,
        ) = MarineApiResponse(
            current = MarineCurrentDto(
                time = currentTime,
                wave_height = 1.0,
                wave_direction = 200.0,
                wave_period = 10.0,
            ),
            hourly = MarineHourlyDto(
                time = hours,
                wave_height = hours.indices.map { 1.0 + it * 0.1 },
                wave_direction = hours.indices.map { 200.0 + it },
                wave_period = hours.indices.map { 10.0 + it },
                sea_level_height_msl = hours.indices.map { if (it == 3) null else it * 0.1 },
            ),
        )
    }

    private inner class FakeWeatherService : WeatherService {
        override suspend fun getWeatherForecast(
            latitude: Double,
            longitude: Double,
            current: String,
            hourly: String,
            forecastDays: Int,
            timezone: String,
        ) = WeatherApiResponse(
            current = WeatherCurrentDto(wind_speed_10m = 12.0, wind_direction_10m = 180.0),
            hourly = WeatherHourlyDto(
                time = hours,
                wind_speed_10m = hours.indices.map { 12.0 + it },
                wind_direction_10m = hours.indices.map { 180.0 + it },
                wind_gusts_10m = hours.indices.map { if (it == 1) 20.0 else null },
            ),
        )
    }

    @Test
    fun `si todas las horas ya pasaron no muestra horas viejas`() = runBlocking {
        val repository = OpenMeteoMarineRepository(
            marineService = FakeMarineService(currentTime = "2026-11-30T09:00"),
            weatherService = FakeWeatherService(),
        )

        val forecast = repository.getForecast(CoastalZones.callao)

        assertTrue(forecast.hourly.isEmpty())
    }
}
