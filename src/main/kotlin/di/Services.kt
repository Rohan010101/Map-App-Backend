package com.example.di

import com.example.data.repository.FavoritesRepositoryImpl
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

import com.example.data.repository.MapRepositoryImpl
import com.example.domain.repository.FavoritesRepository
import com.example.domain.repository.MapRepository
import com.example.domain.util.ExpiringCache
import com.example.domain.util.TokenBucket
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.compression.*
import io.ktor.client.plugins.logging.*
import io.ktor.server.application.*
import kotlinx.serialization.json.Json
import java.time.Duration

class Services(app: Application) {
    // Shared Ktor HTTP client for external APIs
    val httpClient = HttpClient(CIO) {
        install(HttpTimeout) {
            requestTimeoutMillis = Duration.ofSeconds(10).toMillis()
            connectTimeoutMillis = Duration.ofSeconds(5).toMillis()
            socketTimeoutMillis = Duration.ofSeconds(10).toMillis()
        }
        install(Logging) { level = LogLevel.INFO }
        install(ContentEncoding) { gzip(); deflate() }
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true   // Nominatim adds extra fields
                    isLenient = true
                }
            )
        }

        defaultRequest {
            headers.append(
                "User-Agent",
                app.environment.config.propertyOrNull("app.userAgent")?.getString()
                    ?: "yourapp/1.0 (contact: youremail@example.com)"
            )
            headers.append("Accept-Language", "en")
        }
    }

    // Simple in-memory cache with TTL in milliseconds
    val cache = ExpiringCache<String, Any>(ttlMs = 60_000)

    // Token-bucket rate limiters
    val nominatimLimiter = TokenBucket(ratePerSecond = 1.0, burst = 2)
    val overpassLimiter = TokenBucket(ratePerSecond = 0.5, burst = 1)
    val osrm = OsrmService(httpClient)   // ← add this

    // External services
    val nominatim = NominatimService(httpClient, cache, nominatimLimiter)
    val overpass = OverpassService(httpClient, cache, overpassLimiter)

    // Repository
    val mapRepository: MapRepository = MapRepositoryImpl(overpass, osrm)
    val favoritesRepository: FavoritesRepository = FavoritesRepositoryImpl()

}
