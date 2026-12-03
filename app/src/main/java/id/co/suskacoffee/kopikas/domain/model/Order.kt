package id.co.suskacoffee.kopikas.domain.model

data class OrderItem(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPriceRupiah: Long
) {
    val subtotalRupiah: Long
        get() = quantity * unitPriceRupiah
}

enum class PaymentMethod {
    CASH,
    QRIS
}

data class Order(
    val id: String,
    val receiptNumber: String,
    val items: List<OrderItem>,
    val paymentMethod: PaymentMethod,
    val totalRupiah: Long,
    val amountReceivedRupiah: Long,
    val changeRupiah: Long,
    val paidAt: String
)
