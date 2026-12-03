package id.co.suskacoffee.kopikas.domain.model

data class Cashier(
    val id: String,
    val username: String,
    val displayName: String,
    val profilePhotoPath: String? = null,
    val profileEditingAvailable: Boolean = true,
    val activeShiftId: String,
    val shiftType: ShiftType,
    val openingCashRupiah: Long,
    val transactionCount: Int = 0,
    val sessionExpiresAtMillis: Long,
    val requiresCashClosing: Boolean = false
)

data class UpdatedUserProfile(
    val displayName: String,
    val profilePhotoPath: String?,
    val warning: String? = null
)
