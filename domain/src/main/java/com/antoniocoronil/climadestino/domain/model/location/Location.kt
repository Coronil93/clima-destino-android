package com.antoniocoronil.climadestino.domain.model.location

data class Location(
    val id: Long,
    val name: String,
    val country: String?,
    val countryCode: String?,
    val region: String?,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double?,
    val population: Long?,
    val timezone: String?,
)
