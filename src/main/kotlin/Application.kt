package com.example

import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    Db.init()          // <-- добавь вот это первой строкой
    configureMonitoring()
    configureSecurity()
    configureSerialization()
    configureRouting()
}
