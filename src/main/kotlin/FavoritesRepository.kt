package com.example

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.and
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

object FavoritesRepository {

    fun addFavorite(userId: Long, carId: Long): Boolean {
        return try {
            Db.dbQuery {
                FavoritesTable.insert {
                    it[FavoritesTable.userId] = userId
                    it[FavoritesTable.carId] = carId
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun removeFavorite(userId: Long, carId: Long): Boolean {
        return Db.dbQuery {
            FavoritesTable.deleteWhere {
                (FavoritesTable.userId eq userId) and (FavoritesTable.carId eq carId)
            } > 0
        }
    }

    fun getUserFavorites(userId: Long): List<Car> {
        return Db.dbQuery {
            FavoritesTable
                .innerJoin(CarsTable)
                .select { (FavoritesTable.userId eq userId) and (CarsTable.isActive eq true) }
                .map { row ->
                    Car(
                        id = row[CarsTable.id],
                        title = row[CarsTable.title],
                        brand = row[CarsTable.brand],
                        model = row[CarsTable.model],
                        year = row[CarsTable.year],
                        priceRub = row[CarsTable.priceRub],
                        mileageKm = row[CarsTable.mileageKm],
                        city = row[CarsTable.city],
                        bodyType = BodyType.valueOf(row[CarsTable.bodyType]),
                        fuelType = FuelType.valueOf(row[CarsTable.fuelType]),
                        transmission = Transmission.valueOf(row[CarsTable.transmission]),
                        drive = Drive.valueOf(row[CarsTable.drive]),
                        description = row[CarsTable.description],
                        photos = emptyList(),
                        isActive = row[CarsTable.isActive]
                    )
                }
        }
    }

    fun isFavorite(userId: Long, carId: Long): Boolean {
        return Db.dbQuery {
            FavoritesTable
                .select { (FavoritesTable.userId eq userId) and (FavoritesTable.carId eq carId) }
                .count() > 0
        }
    }
}
