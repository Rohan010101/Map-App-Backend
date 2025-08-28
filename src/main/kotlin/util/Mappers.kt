package com.example.util

import com.example.data.dto.FavoriteRequest
import com.example.data.dto.UserResponse
import com.example.data.model.User
import com.example.domain.models.Favorite

fun User.toUserResponse() =
    UserResponse(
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



fun FavoriteRequest.toFavorite(): Favorite =
    Favorite(
        name = name,
        lat = lat,
        lon = lon,
        category = category,
        address = address
    )
