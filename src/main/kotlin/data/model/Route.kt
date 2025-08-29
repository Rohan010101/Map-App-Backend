package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Route(
    val geometry: List<List<Double>>, // [[lon, lat], [lon, lat], ...]
    val distance: Double,             // in meters
    val duration: Double              // in seconds
)

