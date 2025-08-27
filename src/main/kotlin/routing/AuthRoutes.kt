package com.example.routing

import com.example.data.dto.LoginRequest
import com.example.data.dto.LogoutRequest
import com.example.data.dto.RefreshRequest
import com.example.data.dto.SignUpRequest
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.UserRepository
import com.example.domain.util.AuthResult
import com.example.logger
import com.example.util.toUserResponse
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(
    authRepository: AuthRepository,
    userRepository: UserRepository
) {
    route("/auth") {




        // SIGN UP
        post("/signup") {
            val request = call.receive<SignUpRequest>()
            when (val result = authRepository.signupUser(request)) {
                is AuthResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                is AuthResult.Error -> call.respond(result.status, mapOf("error" to result.message))
            }
        }



        // LOGIN
        post("/login") {
            val request = call.receive<LoginRequest>()
            when (val result = authRepository.loginUser(request)) {
                is AuthResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is AuthResult.Error -> call.respond(result.status, mapOf("error" to result.message))
            }
        }


        // REFRESH (delegated)
        post("/refresh") {
            val request = call.receive<RefreshRequest>()
            when (val result = authRepository.refreshToken(request)) {
                is AuthResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is AuthResult.Error -> call.respond(result.status, mapOf("error" to result.message))
            }
        }

        // LOGOUT (delegated)
        post("/logout") {
            val request = call.receive<LogoutRequest>()
            when (val result = authRepository.logout(request)) {
                is AuthResult.Success -> call.respond(HttpStatusCode.NoContent)
                is AuthResult.Error -> call.respond(result.status, mapOf("error" to result.message))
            }
        }
    }


//    authenticate("auth-jwt") {
//        get("/me") {
//            val principal = call.principal<JWTPrincipal>()!!
//            val userId = principal.payload.getClaim("userId").asString()
//            call.respond(mapOf("userId" to userId))
//        }
//    }

    authenticate("auth-jwt") {
        logger().info("authenticate('auth-jwt') triggered")

        get("/auth/me") {
            logger().info("/auth/me triggered!!!")
            val principal = call.principal<JWTPrincipal>()
                ?: return@get call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid or missing token"))

            logger().info("principal: $principal")

            val userId = principal.payload.getClaim("userId").asString()
            logger().info("userId: $userId")
            if (userId.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid token payload"))
                return@get
            }

            // CHANGE (#8): return full safe profile, not only userId
            val user = userRepository.findUserByUserId(userId)?.toUserResponse()
            if (user == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                return@get
            }

            call.respond(user) // omit passwordHash etc.
        }
    }

}

