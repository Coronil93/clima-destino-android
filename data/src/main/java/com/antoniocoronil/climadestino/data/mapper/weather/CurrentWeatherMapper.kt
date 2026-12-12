package com.antoniocoronil.climadestino.data.mapper.weather

import com.antoniocoronil.climadestino.data.remote.forecast.dto.CurrentWeatherDto
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather

internal fun CurrentWeatherDto.toDomain(): CurrentWeather = CurrentWeather(
    temperature = temperature2m,
    apparentTemperature = apparentTemperature,
    humidity = relativeHumidity2m,
    weatherCode = weatherCode,
    windSpeed = windSpeed10m,
)