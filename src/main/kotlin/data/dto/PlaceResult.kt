package com.example.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlaceResult(
    val name: String,
    val lat: Double,
    val lon: Double,
    val displayName: String? = null,
    val address: Map<String, String>? = null

)
