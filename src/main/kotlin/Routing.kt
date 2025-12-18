package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {

        get("/health") {
            call.respondText("OK", status = HttpStatusCode.OK)
        }

        get("/debug-build") {
            call.respondText("DEBUG_OK_123")
        }


        route("/auth") {
            get("/ping") { call.respondText("AUTH_OK") }

            post("/register") {
                val req = call.receive<RegisterRequest>()
                val email = req.email.trim()
                val created = UsersRepositoryDb.createUser(email, req.password, UserRole.USER)
                val token = generateToken(created.id, email, UserRole.USER)
                call.respond(AuthResponse(token = token, role = UserRole.USER.name))
            }

            post("/login") {
                val req = call.receive<LoginRequest>()
                val email = req.email.trim()
                val user = UsersRepositoryDb.findByEmail(email)

                if (user == null || !PasswordHash.verify(req.password, user.passwordHash)) {
                    call.respond(HttpStatusCode.Unauthorized, "Wrong email or password")
                    return@post
                }

                val token = generateToken(user.id, user.email, user.role)
                call.respond(AuthResponse(token = token, role = user.role.name))
            }
        }

        route("/cars") {
            get {
                val q = call.request.queryParameters["q"]
                val brand = call.request.queryParameters["brand"]
                val minPrice = call.request.queryParameters["minPrice"]?.toIntOrNull()
                val maxPrice = call.request.queryParameters["maxPrice"]?.toIntOrNull()
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10

                val response = CarsRepositoryDb.list(q, brand, minPrice, maxPrice, page, size)
                call.respond(response)
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid id")
                    return@get
                }

                val car = CarsRepositoryDb.getById(id)
                if (car == null) {
                    call.respond(HttpStatusCode.NotFound, "Car not found")
                    return@get
                }

                call.respond(car)
            }
        }

        authenticate("auth-jwt") {

            // favorites — отдельным роутом на верхнем уровне auth-jwt
            route("/favorites") {
                post("/{carId}") {
                    val userId = call.currentUserId()
                    val carId = call.parameters["carId"]?.toLongOrNull()
                    if (carId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid carId")
                        return@post
                    }

                    val car = CarsRepositoryDb.getById(carId)
                    if (car == null) {
                        call.respond(HttpStatusCode.NotFound, "Car not found")
                        return@post
                    }

                    val added = FavoritesRepository.addFavorite(userId, carId)
                    if (!added) {
                        call.respond(HttpStatusCode.Conflict, "Already in favorites")
                        return@post
                    }

                    call.respondText("Added to favorites")
                }

                delete("/{carId}") {
                    val userId = call.currentUserId()
                    val carId = call.parameters["carId"]?.toLongOrNull()
                    if (carId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid carId")
                        return@delete
                    }

                    val removed = FavoritesRepository.removeFavorite(userId, carId)
                    if (!removed) {
                        call.respond(HttpStatusCode.NotFound, "Not in favorites")
                        return@delete
                    }

                    call.respondText("Removed from favorites")
                }

                get {
                    val userId = call.currentUserId()
                    val favorites = FavoritesRepository.getUserFavorites(userId)
                    call.respond(favorites)
                }
            }

            route("/admin/cars") {
                post {
                    call.requireRole(UserRole.ADMIN)
                    val req = call.receive<CarCreateRequest>()
                    val created = CarsRepositoryDb.create(req)
                    call.respond(HttpStatusCode.Created, created)
                }

                delete("/{id}") {
                    call.requireRole(UserRole.ADMIN)
                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid id")
                        return@delete
                    }

                    val ok = CarsRepositoryDb.deactivate(id)
                    if (!ok) {
                        call.respond(HttpStatusCode.NotFound, "Car not found")
                        return@delete
                    }

                    call.respondText("OK")
                }
            }

            route("/orders") {
                post {
                    val userId = call.currentUserId()
                    val req = call.receive<OrderCreateRequest>()

                    val car = CarsRepositoryDb.getById(req.carId)
                    if (car == null) {
                        call.respond(HttpStatusCode.BadRequest, "Car not found")
                        return@post
                    }

                    val created = OrdersRepository.create(userId, req)
                    call.respond(HttpStatusCode.Created, created)
                }

                get("/my") {
                    val userId = call.currentUserId()
                    val list = OrdersRepository.forUser(userId)
                    call.respond(list)
                }
            }

            route("/admin/orders") {
                get {
                    call.requireRole(UserRole.ADMIN)
                    val list = OrdersRepository.all()
                    call.respond(list)
                }

                put("/{id}/status") {
                    call.requireRole(UserRole.ADMIN)

                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid id")
                        return@put
                    }

                    val value = call.request.queryParameters["value"]
                    val status = try {
                        OrderStatus.valueOf(value ?: "")
                    } catch (_: Exception) {
                        null
                    }

                    if (status == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid status")
                        return@put
                    }

                    val updated = OrdersRepository.updateStatus(id, status)
                    if (updated == null) {
                        call.respond(HttpStatusCode.NotFound, "Order not found")
                        return@put
                    }

                    call.respond(updated)
                }
            }
        }
    }
}
