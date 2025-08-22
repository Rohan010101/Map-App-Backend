package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserLocation(
    val userId: String,
    val lat: Double,
    val lng: Double,
    val updatedAt: Long = System.currentTimeMillis()
)
