package com.antoniocoronil.climadestino.presentation.ui.detail

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import com.antoniocoronil.climadestino.presentation.ui.common.toEmoji
import com.antoniocoronil.climadestino.presentation.ui.common.toFlagEmoji
import com.antoniocoronil.climadestino.presentation.ui.common.toLabelRes
import com.antoniocoronil.climadestino.presentation.ui.common.toSubtitle
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

internal fun Location.toDetailUi(locale: Locale = Locale.getDefault()): LocationDetailUi =
    LocationDetailUi(
        name = name,
        flag = countryCode?.toFlagEmoji(),
        subtitle = toSubtitle(),
        population = population?.let { NumberFormat.getIntegerInstance(locale).format(it) },
    )

internal fun CurrentWeather.toUi(): WeatherUi = WeatherUi(
    temperature = temperature.roundToInt(),
    apparentTemperature = apparentTemperature.roundToInt(),
    humidity = humidity,
    windSpeed = windSpeed.roundToInt(),
    conditionLabel = condition.toLabelRes(),
    conditionEmoji = condition.toEmoji(),
)
