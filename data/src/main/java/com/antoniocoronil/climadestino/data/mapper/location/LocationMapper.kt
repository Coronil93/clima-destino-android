package com.antoniocoronil.climadestino.data.mapper.location

import com.antoniocoronil.climadestino.data.remote.geocoding.dto.LocationDto
import com.antoniocoronil.climadestino.domain.model.location.Location

internal fun LocationDto.toDomain(): Location = Location(
    id = id,
    name = name,
    country = country,
    countryCode = countryCode,
    region = admin1,
    latitude = latitude,
    longitude = longitude,
    elevation = elevation,
    population = population,
    timezone = timezone,
)
