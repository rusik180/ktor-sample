package com.example

import java.util.concurrent.atomic.AtomicLong

data class UserDb(
    val id: Long,
    val email: String,
    val passwordHash: String,
    val role: UserRole
)

object UsersRepositoryDb {

    private val nextId = AtomicLong(1)
    private val users = mutableListOf<UserDb>()

    init {
        // Админ по умолчанию
        val adminEmail = "admin@salon.ru"
        val adminPass = "admin12345"
        val hash = PasswordHash.hash(adminPass)
        users.add(
            UserDb(
                id = nextId.getAndIncrement(),
                email = adminEmail,
                passwordHash = hash,
                role = UserRole.ADMIN
            )
        )
    }

    fun findByEmail(email: String): UserDb? =
        users.firstOrNull { it.email.equals(email, ignoreCase = true) }

    fun createUser(email: String, password: String, role: UserRole): UserDb {
        val existing = findByEmail(email)
        require(existing == null) { "User already exists" }

        val user = UserDb(
            id = nextId.getAndIncrement(),
            email = email,
            passwordHash = PasswordHash.hash(password),
            role = role
        )
        users.add(user)
        return user
    }

    fun ensureDefaultAdmin() {
        // уже сделано в init, но оставляем метод, если где-то вызывается
    }

    fun setRole(email: String, role: UserRole): Boolean {
        val idx = users.indexOfFirst { it.email.equals(email, ignoreCase = true) }
        if (idx == -1) return false
        val u = users[idx]
        users[idx] = u.copy(role = role)
        return true
    }
}
