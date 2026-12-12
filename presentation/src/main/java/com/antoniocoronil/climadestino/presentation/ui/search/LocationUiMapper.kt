package com.antoniocoronil.climadestino.presentation.ui.search

import com.antoniocoronil.climadestino.domain.model.location.Location

internal fun Location.toUi(): LocationUi = LocationUi(
    id = id,
    name = name,
    flag = countryCode?.toFlagEmoji(),
    subtitle = listOfNotNull(region, country).joinToString(", ").ifEmpty { null },
)


internal fun String.toFlagEmoji(): String? {
    val code = uppercase()
    if (code.length != 2 || !code.all { it in 'A'..'Z' }) return null
    return buildString {
        code.forEach { appendCodePoint(REGIONAL_INDICATOR_A + (it - 'A')) }
    }
}

private const val REGIONAL_INDICATOR_A = 0x1F1E6
