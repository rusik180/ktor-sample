package com.example

import kotlinx.serialization.Serializable

@Serializable
data class Car(
    val id: Long,
    val title: String,          // "Toyota Camry, 2019"
    val brand: String,          // "Toyota"
    val model: String,          // "Camry"
    val year: Int,              // 2019
    val priceRub: Int,          // цена в рублях
    val mileageKm: Int,         // пробег
    val city: String,           // город
    val bodyType: BodyType,
    val fuelType: FuelType,
    val transmission: Transmission,
    val drive: Drive,
    val description: String = "",
    val photos: List<String> = emptyList(),  // пока ссылки/имена, позже сделаем загрузку
    val isActive: Boolean = true             // снято/активно
)

@Serializable
data class CarCreateRequest(
    val title: String,
    val brand: String,
    val model: String,
    val year: Int,
    val priceRub: Int,
    val mileageKm: Int,
    val city: String,
    val bodyType: BodyType,
    val fuelType: FuelType,
    val transmission: Transmission,
    val drive: Drive,
    val description: String = "",
    val photos: List<String> = emptyList()
)

@Serializable
data class PagedCarsResponse(
    val items: List<Car>,
    val total: Int,
    val page: Int,
    val size: Int
)

@Serializable enum class BodyType { SEDAN, HATCHBACK, WAGON, SUV, COUPE, MINIVAN, PICKUP }
@Serializable enum class FuelType { PETROL, DIESEL, HYBRID, ELECTRIC }
@Serializable enum class Transmission { AT, MT, CVT, ROBOT }
@Serializable enum class Drive { FWD, RWD, AWD }
