package com.example

import java.util.concurrent.atomic.AtomicLong

object OrdersRepository {

    private val nextId = AtomicLong(1)
    private val orders = mutableListOf<Order>()

    fun create(userId: Long, req: OrderCreateRequest): Order {
        val order = Order(
            id = nextId.getAndIncrement(),
            userId = userId,
            carId = req.carId,
            datetimeIso = req.datetimeIso,
            status = OrderStatus.NEW,
            comment = req.comment
        )
        orders.add(order)
        return order
    }

    fun forUser(userId: Long): List<Order> =
        orders.filter { it.userId == userId }.sortedByDescending { it.id }

    fun all(): List<Order> =
        orders.sortedByDescending { it.id }

    fun updateStatus(id: Long, status: OrderStatus): Order? {
        val idx = orders.indexOfFirst { it.id == id }
        if (idx == -1) return null
        val existing = orders[idx]
        val updated = existing.copy(status = status)
        orders[idx] = updated
        return updated
    }
}
