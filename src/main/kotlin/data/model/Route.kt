package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Route(
    val distance: Double = 0.0,
    val duration: Double = 0.0,
    val geometry: String = "" // polyline
)

