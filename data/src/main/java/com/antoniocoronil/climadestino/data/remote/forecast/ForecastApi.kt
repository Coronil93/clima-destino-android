package com.antoniocoronil.climadestino.data.remote.forecast

import com.antoniocoronil.climadestino.data.remote.forecast.dto.ForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Open-Meteo Forecast API (base URL: https://api.open-meteo.com/). */
internal interface ForecastApi {

    @GET("v1/forecast?current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&temperature_unit=celsius&wind_speed_unit=kmh")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
    ): ForecastResponseDto
}
