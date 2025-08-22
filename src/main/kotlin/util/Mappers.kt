package com.example.util

import com.example.data.dto.UserResponse
import com.example.data.model.User

fun User.toUserResponse() = UserResponse(
    id = id,
    username = username,
    name = name,
    email = email,
    phone = phone,
    role = role,
    createdAt = createdAt,
    lastKnownLat = lastKnownLat,
    lastKnownLon = lastKnownLon
)
