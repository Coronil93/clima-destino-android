package com.antoniocoronil.climadestino.presentation.ui.search

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.presentation.ui.common.toFlagEmoji
import com.antoniocoronil.climadestino.presentation.ui.common.toSubtitle

internal fun Location.toUi(): LocationUi = LocationUi(
    id = id,
    name = name,
    flag = countryCode?.toFlagEmoji(),
    subtitle = toSubtitle(),
)
