package com.antoniocoronil.climadestino.data.remote.geocoding.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResponseDto(
    val locations: List<LocationDto>? = null,
)
