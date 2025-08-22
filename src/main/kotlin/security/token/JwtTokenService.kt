package com.example.security.token

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.data.model.User
import java.util.*

class JwtTokenService(
    private val config: JwtConfig
): TokenService {
    override fun generateAccessToken(user: User): String {
        val algorithm = Algorithm.HMAC256(config.accessSecret)
        return JWT.create()
            .withKeyId(config.accessKid)
            .withAudience(config.audience)
            .withIssuer(config.issuer)
            .withClaim("userId", user.id)
            .withClaim("username", user.username)
            .withExpiresAt(Date(System.currentTimeMillis() + config.accessExpiresMs))
            .sign(algorithm)

    }

    override fun generateRefreshToken(userId: String, jti: String, familyId: String): String {
        val algorithm = Algorithm.HMAC256(config.refreshSecret)
        return JWT.create()
            .withKeyId(config.refreshKid)
            .withAudience(config.audience)
            .withIssuer(config.issuer)
            .withJWTId(jti)                    // jti
            .withClaim("userId", userId)
            .withClaim("familyId", familyId)
            .withExpiresAt(Date(System.currentTimeMillis() + config.refreshExpiresMs))
            .sign(algorithm)
    }

    override fun decodeAccessUserId(token: String): String? = try {
        val verifier = JWT
            .require(Algorithm.HMAC256(config.accessSecret))
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .build()
        val decoded = verifier.verify(token)
        decoded.getClaim("userId").asString()
    } catch (e: Exception) {
        null
    }
}

    //    override fun generateToken(user: User): String {
//        val algorithm = Algorithm.HMAC256(config.secret)
//
//        return JWT.create()
//            .withAudience(config.audience)
//            .withIssuer(config.issuer)
//            .withClaim("userId", user.id)
//            .withClaim("username", user.username)
//            .withExpiresAt(Date(System.currentTimeMillis() + config.expires))
//            .sign(algorithm)
//    }
//
//    override fun decodeToken(token: String): String? {
//        return  try {
//            val verifier = JWT
//                .require(Algorithm.HMAC256(config.secret))
//                .withIssuer(config.issuer)
//                .withAudience(config.audience)
//                .build()
//
//            val decodeJWT = verifier.verify(token)
//            decodeJWT.getClaim("userId").asString()
//        } catch (e: Exception) {
//            null
//        }
//    }
//}