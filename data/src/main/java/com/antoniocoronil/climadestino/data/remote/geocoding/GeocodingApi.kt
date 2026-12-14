package com.antoniocoronil.climadestino.data.remote.geocoding

import com.antoniocoronil.climadestino.data.remote.geocoding.dto.LocationDto
import com.antoniocoronil.climadestino.data.remote.geocoding.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Open-Meteo Geocoding API (base URL: https://geocoding-api.open-meteo.com/). */
internal interface GeocodingApi {

    @GET("v1/search?count=20&language=es&format=json")
    suspend fun search(@Query("name") name: String): SearchResponseDto

    @GET("v1/get?language=es")
    suspend fun getById(@Query("id") id: Long): LocationDto
}
