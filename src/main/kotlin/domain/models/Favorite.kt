package com.example.domain.models

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class Favorite(
    @BsonId
    val id: String = ObjectId().toString(),             // stable key (place id, poi id, or generated UUID)
    val name: String,
    val lat: Double,
    val lon: Double,
    val category: String? = null,
    val address: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
