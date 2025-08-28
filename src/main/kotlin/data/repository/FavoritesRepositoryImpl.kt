package com.example.data.repository

import com.example.data.dto.FavoriteRequest
import com.example.domain.models.Favorite
import com.example.domain.repository.FavoritesRepository
import com.example.logger
import java.util.concurrent.ConcurrentHashMap

class FavoritesRepositoryImpl: FavoritesRepository {

    private val map = ConcurrentHashMap<String, Favorite>()

    override suspend fun list(): List<Favorite> {
        return map.values.sortedByDescending { it.createdAt }
    }

    override suspend fun upsert(fav: Favorite): Favorite {
        logger().info("Fav: $fav")
        map[fav.id] = fav
        return fav
    }

    override suspend fun delete(id: String): Boolean {
        return map.remove(id) != null
    }
}