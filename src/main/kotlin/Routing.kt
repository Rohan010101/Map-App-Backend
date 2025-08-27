package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.di.OverpassService
import com.example.di.Services
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.MapRepository
import com.example.domain.repository.UserRepository
import com.example.routing.authRoutes
import com.example.routing.mapRoutes
import com.example.routing.placeRoutes
import com.example.routing.userRoutes
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import java.time.Duration
import kotlin.time.Duration.Companion.seconds
import org.slf4j.event.*

fun Application.configureRouting(
    authRepository: AuthRepository,
    userRepository: UserRepository,
    service: Services
) {
    routing {
        authRoutes(authRepository, userRepository)
        userRoutes(userRepository)
        mapRoutes(service)
        placeRoutes(service)
    }
}
