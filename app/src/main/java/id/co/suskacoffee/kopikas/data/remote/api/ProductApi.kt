package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto
import id.co.suskacoffee.kopikas.data.remote.dto.DriverInventoryDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApi {
    @GET("products?select=id_product,nama_produk,kategori,harga_jual,gambar_url,status_aktif,stok_gudang,emoji&status_aktif=eq.true&order=nama_produk")
    suspend fun getProducts(): List<ProductDto>

    @GET("product_driver_inventories?select=id_product,stok")
    suspend fun getDriverInventory(
        @Query("id_driver") driverIdFilter: String
    ): List<DriverInventoryDto>
}
