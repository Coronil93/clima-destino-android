package com.antoniocoronil.climadestino.presentation.ui.common

import com.antoniocoronil.climadestino.domain.model.location.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationFormattingTest {

    // region toSubtitle

    @Test
    fun `toSubtitle joins region and country`() {
        assertEquals("Andalucía, España", location().toSubtitle())
    }

    @Test
    fun `toSubtitle uses only the country when the region is missing`() {
        assertEquals("España", location(region = null).toSubtitle())
    }

    @Test
    fun `toSubtitle returns null when region and country are missing`() {
        assertNull(location(region = null, country = null).toSubtitle())
    }

    // endregion

    // region toFlagEmoji

    @Test
    fun `toFlagEmoji builds the flag from a country code`() {
        assertEquals("🇪🇸", "ES".toFlagEmoji())
    }

    @Test
    fun `toFlagEmoji accepts lowercase codes`() {
        assertEquals("🇫🇷", "fr".toFlagEmoji())
    }

    @Test
    fun `toFlagEmoji returns null for invalid codes`() {
        assertNull("ESP".toFlagEmoji())
        assertNull("E1".toFlagEmoji())
        assertNull("".toFlagEmoji())
    }

    // endregion

    private fun location(
        region: String? = "Andalucía",
        country: String? = "España",
    ) = Location(
        id = 2520600,
        name = "Cádiz",
        country = country,
        countryCode = "ES",
        region = region,
        latitude = 36.52672,
        longitude = -6.2891,
        elevation = 22.0,
        population = 116979,
        timezone = "Europe/Madrid",
    )
}
