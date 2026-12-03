package id.co.suskacoffee.kopikas.domain.repository

import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderRequest
import id.co.suskacoffee.kopikas.data.remote.dto.OrderDto

interface OrderRepository {
    suspend fun createOrder(request: CreateOrderRequest): Result<OrderDto>
}
