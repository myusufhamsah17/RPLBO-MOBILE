package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.CreateRestockRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.CreateDamagedItemReportDto
import id.co.suskacoffee.kopikas.data.remote.dto.CreateInventoryItemRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.DamagedItemReportDto
import id.co.suskacoffee.kopikas.data.remote.dto.DriverMaterialInventoryDto
import id.co.suskacoffee.kopikas.data.remote.dto.InventoryItemRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.InventoryMaterialDto
import id.co.suskacoffee.kopikas.data.remote.dto.RestockRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MaterialApi {
    @GET("inventory_items?select=id_inventory,nama_bahan,satuan,stok_saat_ini,batas_stok_minimum,gambar_url&order=nama_bahan")
    suspend fun getInventoryMaterials(): List<InventoryMaterialDto>

    @GET("driver_inventories?select=id_inventory,stok_di_driver")
    suspend fun getDriverMaterialInventory(
        @Query("id_driver") driverIdFilter: String
    ): List<DriverMaterialInventoryDto>

    @GET("restock_requests?select=id_restock_request,id_inventory,stok_tersisa_dilaporkan,jumlah_diminta,jumlah_rusak,status,catatan_driver,catatan_admin,jumlah_diserahkan,created_at&order=created_at.desc&limit=30")
    suspend fun getRestockRequests(
        @Query("id_driver") driverIdFilter: String
    ): List<RestockRequestDto>

    @GET("damaged_item_reports?select=id_report,id_inventory,jumlah_rusak,catatan_driver,status,catatan_admin,created_at&order=created_at.desc")
    suspend fun getDamagedItemReports(
        @Query("id_driver") driverIdFilter: String,
        @Query("created_at") createdAtFilter: String? = null,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): List<DamagedItemReportDto>

    @POST("rpc/create_restock_request")
    suspend fun createRestockRequest(
        @Body request: CreateRestockRequestDto
    ): String

    @POST("rpc/create_damaged_item_report")
    suspend fun createDamagedItemReport(
        @Body request: CreateDamagedItemReportDto
    ): String

    @GET("inventory_item_requests?select=id_request,nama_bahan,satuan,stok_tersisa,jumlah_diminta,jumlah_rusak,catatan,status,created_at&order=created_at.desc&limit=30")
    suspend fun getInventoryItemRequests(
        @Query("id_user") userIdFilter: String
    ): List<InventoryItemRequestDto>

    @POST("rpc/submit_inventory_item_request")
    suspend fun createInventoryItemRequest(
        @Body request: CreateInventoryItemRequestDto
    ): String
}
