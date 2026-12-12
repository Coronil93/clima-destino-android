package com.antoniocoronil.climadestino.presentation.ui.search

import com.antoniocoronil.climadestino.domain.model.location.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationUiMapperTest {

    @Test
    fun `toUi maps name, flag and subtitle with region and country`() {
        // When
        val ui = location().toUi()

        // Then
        assertEquals(
            LocationUi(id = 3117735, name = "Madrid", flag = "🇪🇸", subtitle = "Comunidad de Madrid, España"),
            ui,
        )
    }

    @Test
    fun `toUi skips null region in subtitle`() {
        // When
        val ui = location(region = null).toUi()

        // Then
        assertEquals("España", ui.subtitle)
    }

    @Test
    fun `toUi returns null subtitle and flag when data is missing`() {
        // When
        val ui = location(region = null, country = null, countryCode = null).toUi()

        // Then
        assertNull(ui.subtitle)
        assertNull(ui.flag)
    }

    @Test
    fun `toFlagEmoji accepts lowercase codes`() {
        assertEquals("🇫🇷", "fr".toFlagEmoji())
    }

    @Test
    fun `toFlagEmoji returns null for invalid codes`() {
        assertNull("ESP".toFlagEmoji())
        assertNull("E1".toFlagEmoji())
    }

    private fun location(
        region: String? = "Comunidad de Madrid",
        country: String? = "España",
        countryCode: String? = "ES",
    ) = Location(
        id = 3117735,
        name = "Madrid",
        country = country,
        countryCode = countryCode,
        region = region,
        latitude = 40.4165,
        longitude = -3.70256,
        elevation = 667.0,
        population = 3255944,
        timezone = "Europe/Madrid",
    )
}
