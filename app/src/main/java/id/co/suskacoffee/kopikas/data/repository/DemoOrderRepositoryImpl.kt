package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderRequest
import id.co.suskacoffee.kopikas.data.remote.dto.OrderDto
import id.co.suskacoffee.kopikas.data.remote.dto.OrderItemDto
import id.co.suskacoffee.kopikas.domain.repository.OrderRepository
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject

class DemoOrderRepositoryImpl @Inject constructor() : OrderRepository {
    override suspend fun createOrder(request: CreateOrderRequest): Result<OrderDto> {
        delay(1000)
        return Result.success(
            OrderDto(
                id = UUID.randomUUID().toString(),
                receiptNumber = request.receiptNumber,
                items = request.items.map { 
                    OrderItemDto(it.productId, "Produk Demo", it.quantity, 15000L) 
                },
                paymentMethod = request.paymentMethod,
                totalRupiah = 15000L * request.items.sumOf { it.quantity },
                amountReceivedRupiah = request.amountReceivedRupiah,
                changeRupiah = (request.amountReceivedRupiah - (15000L * request.items.sumOf { it.quantity })).coerceAtLeast(0),
                paidAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(java.util.Date())
            )
        )
    }
}
