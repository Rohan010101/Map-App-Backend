package com.example.data.repository

import com.example.data.model.User
import com.example.domain.repository.UserRepository
import com.example.logger
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.eq

class UserRepositoryImpl(
    db: CoroutineDatabase
): UserRepository {

    private val users = db.getCollection<User>()

    override suspend fun ensureIndexes() {
        users.ensureUniqueIndex(User::email)
        users.ensureUniqueIndex(User::username)
        users.ensureUniqueIndex(User::phone)
    }

    override suspend fun createUser(user: User): User? {
        logger().info("UserRepositoryImpl => createUser executed => user: $user")
        return try {
            logger().info("UserRepositoryImpl => createUser => try executed")
            val result = users.insertOne(user)
            if (result.wasAcknowledged()) {
                logger().info("Insert successful for user ${user.id}")
                user
            } else {
                logger().warn("Insert not acknowledged for user ${user.id}")
                null
            }
        } catch (e: Exception) {
            logger().info("UserRepositoryImpl => createUser => catch executed")
            logger().error("Error inserting user: ${e.message}", e)
            null
        }
    }

    override suspend fun findUserByUsername(username: String): User? {
        logger().info("Finding user by username: $username")
        val user = users.findOne(User::username eq username)
        logger().info("Result for findByUsername($username): $user")
        return user
    }

    override suspend fun findUserByEmail(email: String): User? {
        logger().info("Finding user by email: $email")
        val user = users.findOne(User::email eq email)
        logger().info("Result for findByEmail($email): $user")
        return user
    }

    override suspend fun findUserByPhone(phone: String): User? {
        logger().info("Finding user by phone: $phone")
        val user = users.findOne(User::phone eq phone)
        logger().info("Result for findByPhone($phone): $user")
        return user
    }

    override suspend fun findUserByUserId(userId: String): User? {
        logger().info("Finding user by id: $userId")
        val user = users.findOneById(userId)
        logger().info("Result for findById($userId): $user")
        return user
    }

    override suspend fun findAllUsers(): List<User> {
        logger().info("Fetching all users")
        val users = users.find().toList()
        logger().info("Fetched ${users.size} users")
        return users
    }

    override suspend fun isEmailTaken(email: String): Boolean {
        logger().info("Checking if email is taken: $email")
        val taken = findUserByEmail(email) != null
        logger().info("isEmailTaken($email): $taken")
        return taken
    }

    override suspend fun isUsernameTaken(username: String): Boolean {
        logger().info("Checking if username is taken: $username")
        val taken = findUserByUsername(username) != null
        logger().info("isUsernameTaken($username): $taken")
        return taken
    }

    override suspend fun isPhoneTaken(phone: String): Boolean {
        logger().info("Checking if phone is taken: $phone")
        val taken = findUserByPhone(phone) != null
        logger().info("isPhoneTaken($phone): $taken")
        return taken
    }
}