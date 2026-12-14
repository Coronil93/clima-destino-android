package com.antoniocoronil.climadestino.presentation.ui.common

import com.antoniocoronil.climadestino.domain.model.location.Location

internal fun Location.toSubtitle(): String? =
    listOfNotNull(region, country).joinToString(SUBTITLE_SEPARATOR).ifEmpty { null }

internal fun String.toFlagEmoji(): String? {
    val code = uppercase()
    if (code.length != 2 || !code.all { it in 'A'..'Z' }) return null
    return buildString {
        code.forEach { appendCodePoint(REGIONAL_INDICATOR_A + (it - 'A')) }
    }
}

private const val SUBTITLE_SEPARATOR = ", "
private const val REGIONAL_INDICATOR_A = 0x1F1E6
