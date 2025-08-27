package com.example.routing

import com.example.data.model.User
import com.example.domain.repository.UserRepository
import com.example.logger
import com.example.util.toUserResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.userRoutes(
    userRepository: UserRepository
) {
    route("/users") {

        // ---------------------------
        // PUBLIC ENDPOINTS
        // ---------------------------

        // CREATE USER
        post("") {
            call.application.log.info("POST /users called")
            val user = try {
                call.receive<User>()
            } catch (e: Exception) {
                call.application.log.error("Invalid request body: ${e.message}", e)
                return@post call.respond(HttpStatusCode.BadRequest, "Invalid user payload")
            }

            val created = userRepository.createUser(user)
                ?: return@post call.respond(HttpStatusCode.InternalServerError, "Failed to create user")

            call.application.log.info("User created with id: ${created.id}")
            call.respond(HttpStatusCode.Created, created.toUserResponse())
        }

        // GET ALL USERS
        get("") {
            call.application.log.info("GET /users called")
            val users = userRepository.findAllUsers().map { it.toUserResponse() }
            call.application.log.info("Fetched ${users.size} users")
            call.respond(HttpStatusCode.OK, users)
        }

        // GET USER BY ID
        get("/id/{userId}") {
            val userId = call.parameters["userId"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing userId")

            val user = userRepository.findUserByUserId(userId)?.toUserResponse()
                ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")

            call.application.log.info("User found: ${user.username}")
            call.respond(HttpStatusCode.OK, user)
        }

        // GET USER BY USERNAME
        get("/username/{username}") {
            val username = call.parameters["username"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing username")

            val user = userRepository.findUserByUsername(username)?.toUserResponse()
                ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")

            call.application.log.info("User found by username: $username")
            call.respond(HttpStatusCode.OK, user)
        }

        // GET USER BY EMAIL
        get("/email/{email}") {
            val email = call.parameters["email"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing email")

            val user = userRepository.findUserByEmail(email)?.toUserResponse()
                ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")

            call.application.log.info("User found by email: $email")
            call.respond(HttpStatusCode.OK, user)
        }

        // GET USER BY PHONE
        get("/phone/{phone}") {
            val phone = call.parameters["phone"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing phone")

            val user = userRepository.findUserByPhone(phone)?.toUserResponse()
                ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")

            call.application.log.info("User found by phone: $phone")
            call.respond(HttpStatusCode.OK, user)
        }




        // CHECK IF EMAIL IS TAKEN
        get("/check/email/{email}") {
            val email = call.parameters["email"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing email")

            val taken = userRepository.isEmailTaken(email)
            call.respond(HttpStatusCode.OK, mapOf("emailTaken" to taken))
        }

        // CHECK IF USERNAME IS TAKEN
        get("/check/username/{username}") {
            val username = call.parameters["username"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing username")

            val taken = userRepository.isUsernameTaken(username)
            call.respond(HttpStatusCode.OK, mapOf("usernameTaken" to taken))
        }

        // CHECK IF PHONE IS TAKEN
        get("/check/phone/{phone}") {
            val phone = call.parameters["phone"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Missing phone")

            val taken = userRepository.isPhoneTaken(phone)
            call.respond(HttpStatusCode.OK, mapOf("phoneTaken" to taken))
        }


        authenticate("auth-jwt") { // Use your JWT authentication config name
            // GET CURRENT USER (self)
            get("/current") {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid token"))

                val userId = principal.payload.getClaim("userId")?.asString()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing userId in token"))

                val user = userRepository.findUserByUserId(userId)?.toUserResponse()
                    ?: return@get call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))

                call.application.log.info("Fetched current user: ${user.username}")
                call.respond(HttpStatusCode.OK, user)
            }
        }

    }
}
