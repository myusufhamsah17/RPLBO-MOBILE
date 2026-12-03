package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.api.OrderApi
import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderRequest
import id.co.suskacoffee.kopikas.data.remote.dto.OrderDto
import id.co.suskacoffee.kopikas.domain.repository.OrderRepository
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val api: OrderApi
) : OrderRepository {
    override suspend fun createOrder(request: CreateOrderRequest): Result<OrderDto> {
        return try {
            val order = api.createOrder(request)
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
