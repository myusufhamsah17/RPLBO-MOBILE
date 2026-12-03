package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto
import id.co.suskacoffee.kopikas.domain.repository.ProductRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class DemoProductRepositoryImpl @Inject constructor() : ProductRepository {
    override suspend fun getProducts(): Result<List<ProductDto>> {
        delay(500) // Simulasi loading
        return Result.success(
            listOf(
                ProductDto("demo-1", "Kopi Susu Gula Aren", "Kopi", 18000.0, null, true, 50, "☕"),
                ProductDto("demo-2", "Americano Ice", "Kopi", 15000.0, null, true, 30, "🧊"),
                ProductDto("demo-3", "Matcha Latte", "Non-kopi", 22000.0, null, true, 25, "🍵"),
                ProductDto("demo-4", "Kopi Panas", "Kopi", 20000.0, null, true, 20, "☕")
            )
        )
    }
}
