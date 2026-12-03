package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProductDto(
    @SerializedName("id_product")
    val id: String,
    @SerializedName("nama_produk")
    val name: String,
    @SerializedName("kategori")
    val categoryName: String,
    @SerializedName("harga_jual")
    val priceRupiah: Double,
    @SerializedName("gambar_url")
    val imageUrl: String?,
    @SerializedName("status_aktif")
    val isAvailable: Boolean,
    @SerializedName("stok_gudang")
    val stock: Int,
    val emoji: String
)

data class DriverInventoryDto(
    @SerializedName("id_product")
    val productId: String,
    @SerializedName("stok")
    val stock: Int
)

data class WeeklyBestSellerDto(
    @SerializedName("product_id")
    val productId: String,
    @SerializedName("product_name")
    val productName: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("quantity_sold")
    val quantitySold: Long
)
