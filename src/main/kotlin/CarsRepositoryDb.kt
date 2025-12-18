package com.example

import java.util.concurrent.atomic.AtomicLong

object CarsRepositoryDb {

    private val nextId = AtomicLong(1)
    private val cars = mutableListOf<Car>()
    private val photos = mutableMapOf<Long, MutableList<String>>()

    init {
        // Пара тестовых машин, чтобы /cars сразу что-то отдавал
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
        create(
            CarCreateRequest(
                title = "Kia Rio, 2020",
                brand = "Kia",
                model = "Rio",
                year = 2020,
                priceRub = 1250000,
                mileageKm = 54000,
                city = "Москва",
                bodyType = BodyType.SEDAN,
                fuelType = FuelType.PETROL,
                transmission = Transmission.AT,
                drive = Drive.FWD,
                description = "Хорошее состояние",
                photos = listOf("rio_1.jpg")
            )
        )
    }

    fun list(
        q: String?,
        brand: String?,
        minPrice: Int?,
        maxPrice: Int?,
        page: Int,
        size: Int
    ): PagedCarsResponse {
        val safePage = page.coerceAtLeast(1)
        val safeSize = size.coerceIn(1, 50)
        val offset = (safePage - 1) * safeSize

        val filtered = cars
            .filter { it.isActive }
            .filter { car -> q.isNullOrBlank() || car.title.contains(q, ignoreCase = true) }
            .filter { car -> brand.isNullOrBlank() || car.brand.equals(brand, ignoreCase = true) }
            .filter { car -> minPrice == null || car.priceRub >= minPrice }
            .filter { car -> maxPrice == null || car.priceRub <= maxPrice }
            .sortedByDescending { it.id }
            .map { car ->
                car.copy(photos = photos[car.id]?.toList() ?: emptyList())
            }

        val total = filtered.size
        val pageItems = if (offset >= total) {
            emptyList()
        } else {
            filtered.drop(offset).take(safeSize)
        }

        return PagedCarsResponse(
            items = pageItems,
            total = total,
            page = safePage,
            size = safeSize
        )
    }

    fun getById(id: Long): Car? {
        val car = cars.firstOrNull { it.id == id && it.isActive } ?: return null
        return car.copy(photos = photos[car.id]?.toList() ?: emptyList())
    }

    fun create(req: CarCreateRequest): Car {
        val id = nextId.getAndIncrement()
        val car = Car(
            id = id,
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
            photos = emptyList(),
            isActive = true
        )
        cars.add(car)
        photos[id] = req.photos.toMutableList()
        return getById(id)!!
    }

    fun deactivate(id: Long): Boolean {
        val idx = cars.indexOfFirst { it.id == id }
        if (idx == -1) return false
        val car = cars[idx]
        cars[idx] = car.copy(isActive = false)
        return true
    }
}
