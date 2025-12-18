package com.example

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true          // Делает JSON “красивым” в ответе (для отладки).
                isLenient = true            // Позволяет немного “вольный” формат JSON.
                ignoreUnknownKeys = true    // Если клиент пришлёт лишние поля — сервер не упадёт.
            }
        )
    }
}
