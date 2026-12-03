package id.co.suskacoffee.kopikas.domain.model

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Long,
    val category: String,
    val emoji: String,
    val stock: Int = 0
)

data class CartLine(
    val product: Product,
    val quantity: Int
)
