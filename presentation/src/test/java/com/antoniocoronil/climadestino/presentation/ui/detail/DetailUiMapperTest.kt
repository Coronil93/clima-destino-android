package com.antoniocoronil.climadestino.presentation.ui.detail

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.domain.model.weather.WeatherCondition
import com.antoniocoronil.climadestino.presentation.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class DetailUiMapperTest {

    private val spanish = Locale.forLanguageTag("es-ES")

    // region location

    @Test
    fun `toDetailUi maps name, flag, subtitle and formatted population`() {
        // When
        val ui = cadiz.toDetailUi(spanish)

        // Then
        val expected = LocationDetailUi(
            name = "Cádiz",
            flag = "🇪🇸",
            subtitle = "Andalucía, España",
            population = "116.979",
        )
        assertEquals(expected, ui)
    }

    @Test
    fun `toDetailUi formats population with the given locale`() {
        // When
        val ui = cadiz.toDetailUi(Locale.US)

        // Then
        assertEquals("116,979", ui.population)
    }

    @Test
    fun `toDetailUi leaves optional rows as null when the data is missing`() {
        // Given
        val bare = cadiz.copy(countryCode = null, region = null, country = null, population = null)

        // When
        val ui = bare.toDetailUi(spanish)

        // Then
        assertNull(ui.flag)
        assertNull(ui.subtitle)
        assertNull(ui.population)
    }

    @Test
    fun `toDetailUi uses only the country as subtitle when the region is missing`() {
        // When
        val ui = cadiz.copy(region = null).toDetailUi(spanish)

        // Then
        assertEquals("España", ui.subtitle)
    }

    // endregion

    // region weather

    @Test
    fun `toUi rounds the numbers and resolves the condition text and emoji`() {
        // Given
        val weather = CurrentWeather(
            temperature = 17.5,
            apparentTemperature = 16.4,
            humidity = 72,
            condition = WeatherCondition.PARTLY_CLOUDY,
            windSpeed = 14.6,
        )

        // When
        val ui = weather.toUi()

        // Then
        val expected = WeatherUi(
            temperature = 18,
            apparentTemperature = 16,
            humidity = 72,
            windSpeed = 15,
            conditionLabel = R.string.weather_partly_cloudy,
            conditionEmoji = "⛅",
        )
        assertEquals(expected, ui)
    }

    @Test
    fun `toUi rounds negative temperatures to the nearest degree`() {
        // Given
        val weather = CurrentWeather(
            temperature = -2.4,
            apparentTemperature = -6.6,
            humidity = 90,
            condition = WeatherCondition.SNOW,
            windSpeed = 20.0,
        )

        // When
        val ui = weather.toUi()

        // Then
        assertEquals(-2, ui.temperature)
        assertEquals(-7, ui.apparentTemperature)
    }

    @Test
    fun `toUi gives a text and emoji for an unknown condition`() {
        // Given
        val weather = CurrentWeather(
            temperature = 10.0,
            apparentTemperature = 10.0,
            humidity = 50,
            condition = WeatherCondition.UNKNOWN,
            windSpeed = 5.0,
        )

        // When
        val ui = weather.toUi()

        // Then
        assertEquals(R.string.weather_unknown, ui.conditionLabel)
        assertEquals("🌡️", ui.conditionEmoji)
    }

    // endregion

    private val cadiz = Location(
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
}
