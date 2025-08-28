package com.example.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteResponse(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val category: String? = null,
    val address: String? = null,
    val createdAt: Long
)
