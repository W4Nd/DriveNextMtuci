package com.example.drivenext

import kotlinx.coroutines.delay


sealed class Result<out T> {

    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}
class CarRepository {
    suspend fun searchCars(query: String): Result<List<Car>> {
        return try {
            delay(1000) // Имитация загрузки

            // все данные используют одно изображение
            val testCars = listOf(
                Car("1", "S 500 Sedan", "Mercedes-Benz", 2500, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("2", "E 350", "Mercedes-Benz", 2200, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("3", "C 300", "Mercedes-Benz", 1900, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("4", "GLE 450", "Mercedes-Benz", 3200, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("5", "A 200", "Mercedes-Benz", 1800, "А/Т", "Бензин", R.drawable.mercedes_s500)
            )

            val filteredCars = if (query.contains("mercedes", ignoreCase = true) ||
                query.contains("мерседес", ignoreCase = true) ||
                query.contains("benz", ignoreCase = true)) {
                testCars
            } else {
                testCars.filter { car ->
                    car.model.contains(query, ignoreCase = true) ||
                            car.brand.contains(query, ignoreCase = true)
                }
            }

            Result.Success(filteredCars)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getCars(): Result<List<Car>> {
        return try {
            delay(2000)
            val cars = listOf(
                Car("1", "S 500 Sedan", "Mercedes-Benz", 2500, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("2", "E 350", "Mercedes-Benz", 2200, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("3", "C 300", "Mercedes-Benz", 1900, "А/Т", "Бензин", R.drawable.mercedes_s500),
                Car("4", "GLE 450", "Mercedes-Benz", 3200, "А/Т", "Бензин", R.drawable.mercedes_s500)
            )
            Result.Success(cars)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }}