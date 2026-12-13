package com.antoniocoronil.climadestino.data.mapper.location

import com.antoniocoronil.climadestino.data.remote.geocoding.dto.LocationDto
import com.antoniocoronil.climadestino.data.remote.geocoding.dto.SearchResponseDto
import com.antoniocoronil.climadestino.domain.model.location.Location
import kotlinx.serialization.json.Json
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

    @Test
    fun `a real search response is parsed and mapped`() {
        // Given: shape of a real Open-Meteo search response, with fields we do not use
        val body = """
            {
              "results": [
                {
                  "id": 2520600,
                  "name": "Cádiz",
                  "latitude": 36.52672,
                  "longitude": -6.2891,
                  "elevation": 22.0,
                  "feature_code": "PPLA2",
                  "country_code": "ES",
                  "timezone": "Europe/Madrid",
                  "population": 116979,
                  "postcodes": ["11001", "11003"],
                  "country": "España",
                  "admin1": "Andalucía"
                }
              ],
              "generationtime_ms": 0.5
            }
        """.trimIndent()

        // When
        val locations = json.decodeFromString<SearchResponseDto>(body).results.orEmpty().map { it.toDomain() }

        // Then
        val expected = Location(
            id = 2520600,
            name = "Cádiz",
            country = "España",
            countryCode = "ES",
            region = "Andalucía",
            latitude = 36.52672,
            longitude = -6.2891,
            elevation = 22.0,
            population = 116979,
            timezone = "Europe/Madrid",
        )
        assertEquals(listOf(expected), locations)
    }

    @Test
    fun `a search response without results is parsed as no results`() {
        // Given: Open-Meteo omits "results" when nothing matches
        val body = """{ "generationtime_ms": 0.3 }"""

        // When
        val response = json.decodeFromString<SearchResponseDto>(body)

        // Then
        assertEquals(null, response.results)
    }

    // Same configuration as NetworkModule
    private val json = Json { ignoreUnknownKeys = true }
}
