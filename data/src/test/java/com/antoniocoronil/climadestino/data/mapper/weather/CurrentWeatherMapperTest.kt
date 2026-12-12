package com.antoniocoronil.climadestino.data.mapper.weather

import com.antoniocoronil.climadestino.data.remote.forecast.dto.CurrentWeatherDto
import com.antoniocoronil.climadestino.data.remote.forecast.dto.ForecastResponseDto
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrentWeatherMapperTest {

    @Test
    fun `toDomain maps every field to its clean domain name`() {
        // Given
        val dto = CurrentWeatherDto(
            temperature2m = 18.4,
            apparentTemperature = 17.9,
            relativeHumidity2m = 72,
            weatherCode = 2,
            windSpeed10m = 14.0,
        )

        // When
        val weather = dto.toDomain()

        // Then
        val expected = CurrentWeather(
            temperature = 18.4,
            apparentTemperature = 17.9,
            humidity = 72,
            weatherCode = 2,
            windSpeed = 14.0,
        )
        assertEquals(expected, weather)
    }

    @Test
    fun `a real forecast response is parsed and mapped`() {
        // Given: shape of a real Open-Meteo response, with fields we do not use
        val body = """
            {
              "latitude": 36.53,
              "longitude": -6.29,
              "timezone": "GMT",
              "current_units": { "temperature_2m": "°C", "wind_speed_10m": "km/h" },
              "current": {
                "time": "2026-12-12T10:00",
                "interval": 900,
                "temperature_2m": 18.4,
                "apparent_temperature": 17.9,
                "relative_humidity_2m": 72,
                "weather_code": 2,
                "wind_speed_10m": 14.0
              }
            }
        """.trimIndent()

        // When
        val weather = json.decodeFromString<ForecastResponseDto>(body).current.toDomain()

        // Then
        val expected = CurrentWeather(
            temperature = 18.4,
            apparentTemperature = 17.9,
            humidity = 72,
            weatherCode = 2,
            windSpeed = 14.0,
        )
        assertEquals(expected, weather)
    }

    // Same configuration as NetworkModule
    private val json = Json { ignoreUnknownKeys = true }
}
