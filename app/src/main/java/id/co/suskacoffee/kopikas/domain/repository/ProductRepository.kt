package id.co.suskacoffee.kopikas.domain.repository

import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto

interface ProductRepository {
    suspend fun getProducts(): Result<List<ProductDto>>
}
