package com.antoniocoronil.climadestino.data.mapper.weather

import com.antoniocoronil.climadestino.data.remote.forecast.dto.CurrentWeatherDto
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition

internal fun CurrentWeatherDto.toDomain(): CurrentWeather = CurrentWeather(
    temperature = temperature2m,
    apparentTemperature = apparentTemperature,
    humidity = relativeHumidity2m,
    condition = weatherConditionFromCode(weatherCode),
    windSpeed = windSpeed10m,
)

// WMO weather interpretation codes, as documented by Open-Meteo
private fun weatherConditionFromCode(code: Int): WeatherCondition = when (code) {
    0, 1 -> WeatherCondition.CLEAR
    2 -> WeatherCondition.PARTLY_CLOUDY
    3 -> WeatherCondition.CLOUDY
    45, 48 -> WeatherCondition.FOG
    51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
    61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
    95, 96, 99 -> WeatherCondition.THUNDERSTORM
    else -> WeatherCondition.UNKNOWN
}
