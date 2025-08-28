package com.example.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteRequest(
    val name: String,
    val lat: Double,
    val lon: Double,
    val category: String? = null,
    val address: String? = null
)
