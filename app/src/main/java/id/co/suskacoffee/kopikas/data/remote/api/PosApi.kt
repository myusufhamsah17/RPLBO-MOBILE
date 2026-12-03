package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.OpenPosShiftRequest
import id.co.suskacoffee.kopikas.data.remote.dto.PosShiftRecordDto
import id.co.suskacoffee.kopikas.data.remote.dto.PosShiftDto
import id.co.suskacoffee.kopikas.data.remote.dto.SaleIdDto
import id.co.suskacoffee.kopikas.data.remote.dto.UserProfileDto
import id.co.suskacoffee.kopikas.data.remote.dto.UpdateOwnProfileRequest
import id.co.suskacoffee.kopikas.data.remote.dto.UpdatedOwnProfileDto
import id.co.suskacoffee.kopikas.data.remote.dto.WeeklyBestSellerDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface PosApi {
    @GET("users?select=id_user,nama_lengkap,foto_profil_path,username,status_aktif,role")
    suspend fun getUserProfile(
        @Query("id_user") userIdFilter: String
    ): List<UserProfileDto>

    @GET("users?select=id_user,nama_lengkap,username,status_aktif,role")
    suspend fun getUserProfileWithoutPhoto(
        @Query("id_user") userIdFilter: String
    ): List<UserProfileDto>

    @POST("rpc/update_own_profile")
    suspend fun updateOwnProfile(
        @Body request: UpdateOwnProfileRequest
    ): Response<List<UpdatedOwnProfileDto>>

    @POST("rpc/open_pos_shift")
    suspend fun openShift(@Body request: OpenPosShiftRequest): PosShiftDto

    @GET("pos_shifts?select=id_shift,shift_type,opening_cash")
    suspend fun getOpenShifts(
        @Query("id_user") userIdFilter: String,
        @Query("status") statusFilter: String
    ): List<PosShiftRecordDto>

    @GET("sales?select=id_sale&status_transaksi=eq.sukses")
    suspend fun getSuccessfulShiftSales(
        @Query("id_shift") shiftIdFilter: String
    ): List<SaleIdDto>

    @GET("rpc/get_weekly_best_seller")
    suspend fun getWeeklyBestSeller(): List<WeeklyBestSellerDto>
}
