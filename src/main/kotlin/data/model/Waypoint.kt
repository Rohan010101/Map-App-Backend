package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Waypoint(
    val name: String = "",
    val location: List<Double> = emptyList()
)
