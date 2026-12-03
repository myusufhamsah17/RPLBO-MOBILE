package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreateOrderRequest(
    @SerializedName("p_shift_id")
    val shiftId: String,
    @SerializedName("p_receipt_number")
    val receiptNumber: String,
    @SerializedName("p_payment_method")
    val paymentMethod: String,
    @SerializedName("p_amount_received")
    val amountReceivedRupiah: Long,
    @SerializedName("p_items")
    val items: List<CreateOrderItemRequest>
)

data class CreateOrderItemRequest(
    @SerializedName("product_id")
    val productId: String,
    val quantity: Int
)

data class OrderItemDto(
    @SerializedName("product_id")
    val productId: String,
    @SerializedName("product_name")
    val productName: String,
    val quantity: Int,
    @SerializedName("unit_price_rupiah")
    val unitPriceRupiah: Long
)

data class OrderDto(
    val id: String,
    @SerializedName("receipt_number")
    val receiptNumber: String,
    val items: List<OrderItemDto>,
    @SerializedName("payment_method")
    val paymentMethod: String,
    @SerializedName("total_rupiah")
    val totalRupiah: Long,
    @SerializedName("amount_received_rupiah")
    val amountReceivedRupiah: Long,
    @SerializedName("change_rupiah")
    val changeRupiah: Long,
    @SerializedName("paid_at")
    val paidAt: String
)

data class CreateQrisRequest(
    @SerializedName("gross_amount")
    val grossAmount: Long,
    @SerializedName("receipt_number")
    val receiptNumber: String
)

data class QrisTransactionResponse(
    @SerializedName("order_id")
    val orderId: String,
    @SerializedName("qr_url")
    val qrUrl: String,
    @SerializedName("transaction_status")
    val transactionStatus: String,
    @SerializedName("expires_at")
    val expiresAt: String?
)

data class QrisStatusRequest(
    @SerializedName("order_id")
    val orderId: String
)

data class QrisStatusResponse(
    @SerializedName("order_id")
    val orderId: String,
    val status: String,
    val paid: Boolean
)
