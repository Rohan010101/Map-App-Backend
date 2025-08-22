package com.example.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: String,
    val username: String,
    val name: String,
    val email: String?,
    val phone: String?,
    val role: String,
    val createdAt: Long,
    val lastKnownLat: Double?,
    val lastKnownLon: Double?
)
