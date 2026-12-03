package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.api.ProductApi
import id.co.suskacoffee.kopikas.data.remote.AuthSessionStore
import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto
import id.co.suskacoffee.kopikas.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    private val sessionStore: AuthSessionStore
) : ProductRepository {
    override suspend fun getProducts(): Result<List<ProductDto>> {
        return try {
            val products = api.getProducts()
            val session = sessionStore.current()
                ?: error("Sesi login berakhir. Silakan masuk kembali.")
            if (session.role != "driver") {
                Result.success(products)
            } else {
                val stockByProduct = api.getDriverInventory("eq.${session.userId}")
                    .associate { it.productId to it.stock }
                Result.success(products.map { product ->
                    product.copy(stock = stockByProduct[product.id] ?: 0)
                })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
