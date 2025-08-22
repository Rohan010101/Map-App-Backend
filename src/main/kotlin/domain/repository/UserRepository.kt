package com.example.domain.repository

import com.example.data.model.User

interface UserRepository {
    suspend fun ensureIndexes()

    suspend fun createUser(user: User): User?

    suspend fun findUserByUsername(username: String): User?
    suspend fun findUserByEmail(email: String): User?
    suspend fun findUserByPhone(phone: String): User?
    suspend fun findUserByUserId(userId: String): User?

    suspend fun findAllUsers(): List<User>

    suspend fun isEmailTaken(email: String): Boolean
    suspend fun isUsernameTaken(username: String): Boolean
    suspend fun isPhoneTaken(phone: String): Boolean



//    suspend fun updateUserProfile(
//        userId: String,
//        name: String? = null,
//        username: String? = null,
//        bio: String? = null
//    ): Boolean


}