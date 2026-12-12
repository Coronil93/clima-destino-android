package com.antoniocoronil.climadestino.domain.repository.weather

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather

interface WeatherRepository {
    suspend fun getCurrentWeather(location: Location): Result<CurrentWeather>
}