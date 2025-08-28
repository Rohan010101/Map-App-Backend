package com.example.domain.repository

import com.example.data.dto.FavoriteRequest
import com.example.domain.models.Favorite

interface FavoritesRepository {
    suspend fun list(): List<Favorite>
    suspend fun upsert(fav: Favorite): Favorite
    suspend fun delete(id: String): Boolean
}
