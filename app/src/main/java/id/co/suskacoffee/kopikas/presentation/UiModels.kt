package id.co.suskacoffee.kopikas.presentation

import id.co.suskacoffee.kopikas.domain.model.PaymentMethod

data class MenuProduct(
    val id: String,
    val name: String,
    val description: String,
    val price: Long,
    val category: String,
    val emoji: String,
    var stock: Int = 0,
    val imageUrl: String? = null
)

data class CartLine(val product: MenuProduct, val quantity: Int)

data class CompletedSale(
    val receiptNumber: String,
    val items: List<CartLine>,
    val total: Long,
    val received: Long,
    val change: Long,
    val method: PaymentMethod,
    val time: String,
    val queueNumber: String = receiptNumber
)

data class ExpenseReport(
    val id: String,
    val title: String,
    val amount: Long,
    val time: String
)
