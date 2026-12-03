package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class AuthSessionDto(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
    val user: AuthUserDto
)

data class AuthUserDto(
    val id: String
)

data class UserProfileDto(
    @SerializedName("id_user")
    val id: String,
    @SerializedName("nama_lengkap")
    val displayName: String,
    @SerializedName("foto_profil_path")
    val profilePhotoPath: String? = null,
    val username: String?,
    @SerializedName("status_aktif")
    val isActive: Boolean,
    val role: String
)

data class UpdateOwnProfileRequest(
    @SerializedName("p_display_name")
    val displayName: String,
    @SerializedName("p_photo_path")
    val photoPath: String?
)

data class UpdatedOwnProfileDto(
    @SerializedName("display_name")
    val displayName: String,
    @SerializedName("photo_path")
    val photoPath: String?
)

data class OpenPosShiftRequest(
    @SerializedName("p_shift_type")
    val shiftType: String,
    @SerializedName("p_opening_cash")
    val openingCashRupiah: Long
)

data class PosShiftDto(
    @SerializedName("id_shift")
    val id: String,
    @SerializedName("shift_type")
    val shiftType: String,
    @SerializedName("opening_cash_rupiah")
    val openingCashRupiah: Long
)

data class PosShiftRecordDto(
    @SerializedName("id_shift")
    val id: String,
    @SerializedName("shift_type")
    val shiftType: String,
    @SerializedName("opening_cash")
    val openingCashRupiah: Long
)

data class SaleIdDto(
    @SerializedName("id_sale")
    val id: String
)
