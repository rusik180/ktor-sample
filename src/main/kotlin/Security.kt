package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import java.util.Date

private const val JWT_ISSUER = "autosalon-server"
private const val JWT_AUDIENCE = "autosalon-app"
private const val JWT_REALM = "autosalon"
private const val JWT_SECRET = "CHANGE_ME_SUPER_SECRET" // потом вынесем в application.conf
private const val JWT_EXP_MS = 7L * 24 * 60 * 60 * 1000 // 7 дней

fun generateToken(userId: Long, email: String, role: UserRole): String {
    val now = System.currentTimeMillis()
    return JWT.create()
        .withIssuer(JWT_ISSUER)
        .withAudience(JWT_AUDIENCE)
        .withClaim("userId", userId)
        .withClaim("email", email)
        .withClaim("role", role.name)
        .withExpiresAt(Date(now + JWT_EXP_MS))
        .sign(Algorithm.HMAC256(JWT_SECRET))
}

fun Application.configureSecurity() {
    authentication {
        jwt("auth-jwt") {
            realm = JWT_REALM
            verifier(
                JWT
                    .require(Algorithm.HMAC256(JWT_SECRET))
                    .withIssuer(JWT_ISSUER)
                    .withAudience(JWT_AUDIENCE)
                    .build()
            )
            validate { credential ->
                val role = credential.payload.getClaim("role").asString()
                if (!role.isNullOrBlank()) JWTPrincipal(credential.payload) else null
            }
        }
    }
}

fun ApplicationCall.requireRole(required: UserRole) {
    val principal = this.principal<JWTPrincipal>() ?: throw IllegalStateException("No principal")
    val role = principal.payload.getClaim("role").asString()
    if (role != required.name) throw IllegalAccessException("Forbidden")
}

fun ApplicationCall.currentUserId(): Long {
    val principal = this.principal<JWTPrincipal>()
        ?: throw IllegalStateException("No JWT principal")
    return principal.payload.getClaim("userId").asLong()
}