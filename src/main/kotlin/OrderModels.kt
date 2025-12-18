package com.example

import kotlinx.serialization.Serializable

@Serializable
data class OrderCreateRequest(
    val carId: Long,
    val datetimeIso: String,   // например "2025-12-20T15:30"
    val comment: String = ""
)

@Serializable
data class Order(
    val id: Long,
    val userId: Long,
    val carId: Long,
    val datetimeIso: String,
    val status: OrderStatus,
    val comment: String
)

@Serializable
enum class OrderStatus { NEW, CONFIRMED, CANCELED, DONE }
