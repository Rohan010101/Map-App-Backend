package com.example

import com.example.data.repository.AuthRepositoryImpl
import com.example.data.repository.MapRepositoryImpl
import com.example.data.repository.RefreshTokenRepositoryImpl
import com.example.data.repository.UserRepositoryImpl
import com.example.di.Services
import com.example.security.hashing.BcryptHasher
import com.example.security.token.JwtConfig
import com.example.security.token.JwtTokenService
import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import io.ktor.server.application.*
import kotlinx.coroutines.launch
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {



    val mongoPw = System.getenv("MONGO_PW")
    val dbName = "map-app"

    // TODO: Changed!!!
    val db = KMongo.createClient(
        MongoClientSettings.builder()
            .applyConnectionString(
                ConnectionString("mongodb+srv://rohansinghrawat05:$mongoPw@cluster0.ntvtmic.mongodb.net/$dbName?retryWrites=true&w=majority&appName=Cluster0")
            )
            .applyToSslSettings { it.enabled(true)}     // enforce TLS
            .build()
    ).coroutine
        .getDatabase(dbName)

    logger().info("Database Connected")

    val jwtConfig = JwtConfig(
        issuer = "ktor.io",
        audience = "jwt-audience",
        accessExpiresMs = 15 * 60 * 1000L,     // 15 min
        refreshExpiresMs = 14L * 24 * 60 * 60 * 1000, // 14 days
        accessSecret = System.getenv("JWT_ACCESS_SECRET") ?: "dev-access-secret",
        refreshSecret = System.getenv("JWT_REFRESH_SECRET") ?: "dev-refresh-secret"
    )


    val tokenService = JwtTokenService(jwtConfig)
    val passwordHasher = BcryptHasher()

    // REPOSITORIES
    // ✅ Repositories
    val userRepository = UserRepositoryImpl(db)

    val services = Services(this) // initialize all services and repository

    val mapRepository = services.mapRepository
    val overpassService = services.overpass
    val nominatimService = services.nominatim


    // ✅ Ensure indexes at startup
    launch {
        userRepository.ensureIndexes()
    }
        val refreshTokenRepository = RefreshTokenRepositoryImpl(db)


    // ✅ Auth repository depends on User + RefreshToken repo
    val authRepository = AuthRepositoryImpl(
        userRepository,
        refreshTokenRepository,
        passwordHasher,
        tokenService,
        jwtConfig
    )


    configureHTTP()
    configureSockets()
    configureSerialization()
    configureMonitoring()
    configureSecurity(jwtConfig)
    configureRouting(authRepository, userRepository, mapRepository, services)
}
