package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class InventoryMaterialDto(
    @SerializedName("id_inventory")
    val id: String,
    @SerializedName("nama_bahan")
    val name: String,
    @SerializedName("satuan")
    val unit: String,
    @SerializedName("stok_saat_ini")
    val warehouseStock: Double,
    @SerializedName("batas_stok_minimum")
    val minimumStock: Double,
    @SerializedName("gambar_url")
    val imageUrl: String?
)

data class DriverMaterialInventoryDto(
    @SerializedName("id_inventory")
    val materialId: String,
    @SerializedName("stok_di_driver")
    val quantity: Double
)

data class MaterialStockDto(
    val id: String,
    val name: String,
    val unit: String,
    val quantity: Double,
    val minimumStock: Double,
    val warehouseStock: Double,
    val imageUrl: String?
)

data class RestockRequestDto(
    @SerializedName("id_restock_request")
    val id: String,
    @SerializedName("id_inventory")
    val materialId: String,
    @SerializedName("stok_tersisa_dilaporkan")
    val reportedRemaining: Double,
    @SerializedName("jumlah_diminta")
    val requestedQuantity: Double,
    @SerializedName("jumlah_rusak")
    val damagedQuantity: Double,
    val status: String,
    @SerializedName("catatan_driver")
    val driverNote: String?,
    @SerializedName("catatan_admin")
    val adminNote: String?,
    @SerializedName("jumlah_diserahkan")
    val deliveredQuantity: Double?,
    @SerializedName("created_at")
    val createdAt: String
)

data class DamagedItemReportDto(
    @SerializedName("id_report")
    val id: String,
    @SerializedName("id_inventory")
    val materialId: String,
    @SerializedName("jumlah_rusak")
    val damagedQuantity: Double,
    @SerializedName("catatan_driver")
    val driverNote: String?,
    val status: String,
    @SerializedName("catatan_admin")
    val adminNote: String?,
    @SerializedName("created_at")
    val createdAt: String
)

data class DamagedItemMonthlyTotal(
    val materialId: String,
    val monthlyQuantity: Double
)

data class CreateRestockRequestDto(
    @SerializedName("p_inventory_id")
    val materialId: String,
    @SerializedName("p_reported_remaining")
    val reportedRemaining: Double,
    @SerializedName("p_requested_quantity")
    val requestedQuantity: Double,
    @SerializedName("p_damaged_quantity")
    val damagedQuantity: Double,
    @SerializedName("p_note")
    val note: String?
)

data class CreateDamagedItemReportDto(
    @SerializedName("p_inventory_id")
    val materialId: String,
    @SerializedName("p_damaged_quantity")
    val damagedQuantity: Double,
    @SerializedName("p_note")
    val note: String?
)

data class InventoryItemRequestDto(
    @SerializedName("id_request")
    val id: String,
    @SerializedName("nama_bahan")
    val name: String,
    @SerializedName("satuan")
    val unit: String,
    @SerializedName("stok_tersisa")
    val remainingStock: Double,
    @SerializedName("jumlah_diminta")
    val requestedQuantity: Double,
    @SerializedName("jumlah_rusak")
    val damagedQuantity: Double,
    val catatan: String?,
    val status: String,
    @SerializedName("created_at")
    val createdAt: String
)

data class CreateInventoryItemRequestDto(
    @SerializedName("p_nama_bahan")
    val name: String,
    @SerializedName("p_satuan")
    val unit: String,
    @SerializedName("p_stok_tersisa")
    val remainingStock: Double,
    @SerializedName("p_jumlah_diminta")
    val requestedQuantity: Double,
    @SerializedName("p_jumlah_rusak")
    val damagedQuantity: Double,
    @SerializedName("p_catatan")
    val note: String?
)
