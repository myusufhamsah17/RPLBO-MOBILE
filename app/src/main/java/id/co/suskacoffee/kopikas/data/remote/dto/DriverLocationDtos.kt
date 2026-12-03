package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DriverLocationUpsertDto(
    @SerializedName("id_driver")
    val driverId: String,
    val latitude: Double,
    val longitude: Double,
    @SerializedName("accuracy_m")
    val accuracyMeters: Float,
    @SerializedName("tracking_active")
    val trackingActive: Boolean = true,
    @SerializedName("work_status")
    val workStatus: String = "active"
)

data class DriverLocationTrackingDto(
    @SerializedName("tracking_active")
    val trackingActive: Boolean,
    @SerializedName("work_status")
    val workStatus: String
)
