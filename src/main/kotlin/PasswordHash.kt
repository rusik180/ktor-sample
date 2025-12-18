package com.example

import org.mindrot.jbcrypt.BCrypt

object PasswordHash {
    fun hash(password: String): String = BCrypt.hashpw(password, BCrypt.gensalt(10))
    fun verify(password: String, hash: String): Boolean = BCrypt.checkpw(password, hash)
}
