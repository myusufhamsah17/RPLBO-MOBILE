package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderRequest
import id.co.suskacoffee.kopikas.data.remote.dto.OrderDto
import retrofit2.http.Body
import retrofit2.http.POST

interface OrderApi {
    @POST("rpc/create_pos_sale")
    suspend fun createOrder(@Body request: CreateOrderRequest): OrderDto
}
