package com.example

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object UsersTable : Table("users") {
    val id = long("id").autoIncrement()
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 20) // "USER" или "ADMIN"
    override val primaryKey = PrimaryKey(id)
}

object CarsTable : Table("cars") {
    val id = long("id").autoIncrement()
    val title = varchar("title", 200)
    val brand = varchar("brand", 50)
    val model = varchar("model", 50)
    val year = integer("year")
    val priceRub = integer("price_rub")
    val mileageKm = integer("mileage_km")
    val city = varchar("city", 60)
    val bodyType = varchar("body_type", 20)
    val fuelType = varchar("fuel_type", 20)
    val transmission = varchar("transmission", 20)
    val drive = varchar("drive", 10)
    val description = text("description")
    val isActive = bool("is_active").default(true)
    override val primaryKey = PrimaryKey(id)
}

object FavoritesTable : Table("favorites") {
    val userId = long("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val carId = long("car_id").references(CarsTable.id, onDelete = ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(userId, carId)
}

object OrdersTable : Table("orders") {
    val id = long("id").autoIncrement()
    val userId = long("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val carId = long("car_id").references(CarsTable.id, onDelete = ReferenceOption.CASCADE)
    val datetimeIso = varchar("datetime_iso", 40) // пока строкой (потом можно норм. дату)
    val status = varchar("status", 20) // NEW/CONFIRMED/CANCELED/DONE
    val comment = text("comment").default("")
    override val primaryKey = PrimaryKey(id)
}
object CarPhotosTable : Table("car_photos") {
    val id = long("id").autoIncrement()
    val carId = long("car_id").references(CarsTable.id, onDelete = ReferenceOption.CASCADE)
    val url = varchar("url", 500)
    override val primaryKey = PrimaryKey(id)
}
