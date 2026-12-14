package com.antoniocoronil.climadestino.data.repository.weather

import com.antoniocoronil.climadestino.data.cache.MemoryCache
import com.antoniocoronil.climadestino.data.mapper.weather.toDomain
import com.antoniocoronil.climadestino.data.remote.forecast.ForecastApi
import com.antoniocoronil.climadestino.data.repository.resultOf
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.repository.weather.WeatherRepository
import javax.inject.Inject

internal class WeatherRepositoryImpl @Inject constructor(
    private val api: ForecastApi,
    private val weatherCache: MemoryCache<Long, CurrentWeather>,
) : WeatherRepository {

    override suspend fun getCurrentWeather(location: Location): Result<CurrentWeather> {
        weatherCache.get(location.id)?.let { return Result.success(it) }

        return resultOf {
            val weather = api.getForecast(location.latitude, location.longitude).current.toDomain()
            weatherCache.put(location.id, weather)
            weather
        }
    }
}