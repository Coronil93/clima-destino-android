package com.antoniocoronil.climadestino.data.mapper.location

import com.antoniocoronil.climadestino.data.remote.geocoding.dto.LocationDto
import com.antoniocoronil.climadestino.domain.model.location.Location
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationMapperTest {

    @Test
    fun `toDomain maps every field and admin1 to region`() {
        // Given
        val dto = LocationDto(
            id = 3117735,
            name = "Madrid",
            latitude = 40.4165,
            longitude = -3.70256,
            elevation = 665.0,
            timezone = "Europe/Madrid",
            population = 3255944,
            country = "España",
            countryCode = "ES",
            admin1 = "Comunidad de Madrid",
        )

        // When
        val location = dto.toDomain()

        // Then
        val expected = Location(
            id = 3117735,
            name = "Madrid",
            country = "España",
            countryCode = "ES",
            region = "Comunidad de Madrid",
            latitude = 40.4165,
            longitude = -3.70256,
            elevation = 665.0,
            population = 3255944,
            timezone = "Europe/Madrid",
        )
        assertEquals(expected, location)
    }

    @Test
    fun `toDomain keeps optional fields as null when they are missing`() {
        // Given
        val dto = LocationDto(id = 1, name = "Somewhere", latitude = 0.0, longitude = 0.0)

        // When
        val location = dto.toDomain()

        // Then
        val expected = Location(
            id = 1,
            name = "Somewhere",
            country = null,
            countryCode = null,
            region = null,
            latitude = 0.0,
            longitude = 0.0,
            elevation = null,
            population = null,
            timezone = null,
        )
        assertEquals(expected, location)
    }
}
