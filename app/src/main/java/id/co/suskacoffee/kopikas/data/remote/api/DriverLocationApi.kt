package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.DriverLocationTrackingDto
import id.co.suskacoffee.kopikas.data.remote.dto.DriverLocationUpsertDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import java.lang.Void

interface DriverLocationApi {
    @Headers("Prefer: resolution=merge-duplicates,return=minimal")
    @POST("driver_locations?on_conflict=id_driver")
    suspend fun upsertLocation(
        @Body location: DriverLocationUpsertDto
    ): Response<Void>

    @Headers("Prefer: return=minimal")
    @PATCH("driver_locations")
    suspend fun setTrackingActive(
        @Query("id_driver") driverIdFilter: String,
        @Body tracking: DriverLocationTrackingDto
    ): Response<Void>
}
