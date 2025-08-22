package com.example.data.model

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class User(
    @BsonId
    val id: String = ObjectId().toHexString(),
    val username: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis(),

    // optional fields you may use later
    val role: String = "user",
    val lastKnownLat: Double? = null,
    val lastKnownLon: Double? = null
)
