package com.antoniocoronil.climadestino.data.mapper.weather

import com.antoniocoronil.climadestino.data.remote.forecast.dto.CurrentWeatherDto
import com.antoniocoronil.climadestino.data.remote.forecast.dto.ForecastResponseDto
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition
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
            condition = WeatherCondition.PARTLY_CLOUDY,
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
            condition = WeatherCondition.PARTLY_CLOUDY,
            windSpeed = 14.0,
        )
        assertEquals(expected, weather)
    }

    @Test
    fun `toDomain maps every WMO code group to its condition`() {
        // Given
        val expected = mapOf(
            listOf(0, 1) to WeatherCondition.CLEAR,
            listOf(2) to WeatherCondition.PARTLY_CLOUDY,
            listOf(3) to WeatherCondition.CLOUDY,
            listOf(45, 48) to WeatherCondition.FOG,
            listOf(51, 53, 55, 56, 57) to WeatherCondition.DRIZZLE,
            listOf(61, 63, 65, 66, 67, 80, 81, 82) to WeatherCondition.RAIN,
            listOf(71, 73, 75, 77, 85, 86) to WeatherCondition.SNOW,
            listOf(95, 96, 99) to WeatherCondition.THUNDERSTORM,
        )

        expected.forEach { (codes, condition) ->
            codes.forEach { code ->
                // When / Then
                assertEquals("WMO code $code", condition, conditionFor(code))
            }
        }
    }

    @Test
    fun `toDomain maps codes outside the WMO table to UNKNOWN`() {
        listOf(-1, 4, 50, 100).forEach { code ->
            assertEquals("WMO code $code", WeatherCondition.UNKNOWN, conditionFor(code))
        }
    }

    private fun conditionFor(code: Int): WeatherCondition =
        CurrentWeatherDto(
            temperature2m = 18.4,
            apparentTemperature = 17.9,
            relativeHumidity2m = 72,
            weatherCode = code,
            windSpeed10m = 14.0,
        ).toDomain().condition

    // Same configuration as NetworkModule
    private val json = Json { ignoreUnknownKeys = true }
}
