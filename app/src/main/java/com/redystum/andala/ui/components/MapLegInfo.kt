package com.redystum.andala.ui.components

import androidx.compose.ui.graphics.Color

/**
 * Everything the map popup needs to describe one trip (leg) of the journey.
 */
data class MapLegInfo(
    val title: String,
    val transport: String,
    val operator: String? = null,
    val departureTime: String? = null,
    val arrivalTime: String? = null,
    val durationMinutes: Int? = null,
    val color: Color
)
