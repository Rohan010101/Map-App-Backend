package com.example.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LogoutRequest(val refreshToken: String)
