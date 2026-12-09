package com.antoniocoronil.climadestino.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResponseDto(
    val results: List<LocationDto>? = null,
)
