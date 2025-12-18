package com.example

import java.util.concurrent.atomic.AtomicLong

object CarsRepository {
    private val nextId = AtomicLong(1)
    private val cars = mutableListOf<Car>()

    init {
        // Тестовые данные, чтобы /cars сразу показывал список
        create(
            CarCreateRequest(
                title = "Toyota Camry, 2019",
                brand = "Toyota",
                model = "Camry",
                year = 2019,
                priceRub = 2150000,
                mileageKm = 78000,
                city = "Москва",
                bodyType = BodyType.SEDAN,
                fuelType = FuelType.PETROL,
                transmission = Transmission.AT,
                drive = Drive.FWD,
                description = "Один владелец, обслуживание у дилера",
                photos = listOf("camry_1.jpg", "camry_2.jpg")
            )
        )
    }

    fun list(
        q: String?,
        brand: String?,
        minPrice: Int?,
        maxPrice: Int?
    ): List<Car> {
        return cars
            .asSequence()
            .filter { it.isActive }
            .filter { car -> q.isNullOrBlank() || car.title.contains(q, ignoreCase = true) }
            .filter { car -> brand.isNullOrBlank() || car.brand.equals(brand, ignoreCase = true) }
            .filter { car -> minPrice == null || car.priceRub >= minPrice }
            .filter { car -> maxPrice == null || car.priceRub <= maxPrice }
            .toList()
    }

    fun getById(id: Long): Car? = cars.firstOrNull { it.id == id }

    fun create(req: CarCreateRequest): Car {
        val car = Car(
            id = nextId.getAndIncrement(),
            title = req.title,
            brand = req.brand,
            model = req.model,
            year = req.year,
            priceRub = req.priceRub,
            mileageKm = req.mileageKm,
            city = req.city,
            bodyType = req.bodyType,
            fuelType = req.fuelType,
            transmission = req.transmission,
            drive = req.drive,
            description = req.description,
            photos = req.photos
        )
        cars.add(car)
        return car
    }
}
