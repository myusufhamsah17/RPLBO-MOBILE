package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.api.AuthApi
import id.co.suskacoffee.kopikas.data.remote.api.PosApi
import id.co.suskacoffee.kopikas.data.remote.AuthSessionStore
import id.co.suskacoffee.kopikas.data.remote.dto.LoginRequest
import id.co.suskacoffee.kopikas.data.remote.dto.OpenPosShiftRequest
import id.co.suskacoffee.kopikas.data.remote.dto.UserProfileDto
import id.co.suskacoffee.kopikas.domain.model.Cashier
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.domain.repository.AuthRepository
import retrofit2.HttpException
import javax.inject.Inject

private data class LoadedUserProfile(
    val profile: UserProfileDto,
    val profileEditingAvailable: Boolean
)

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val posApi: PosApi,
    private val sessionStore: AuthSessionStore
) : AuthRepository {
    override suspend fun login(
        email: String,
        pin: String,
        shift: ShiftType,
        openingCashRupiah: Long
    ): Result<Cashier> {
        return try {
            val authSession = authApi.login(LoginRequest(email.trim().lowercase(), pin))
            sessionStore.clear()
            sessionStore.update(authSession)

            val loadedProfile = loadUserProfile(authSession.user.id)
                ?: error(
                    "Login berhasil, tetapi profil aplikasi tidak ditemukan atau tidak dapat dibaca. " +
                        "Minta admin memastikan public.users.id_user sama dengan ID akun Auth, " +
                        "status_aktif = true, role driver/kasir/manager/owner, dan policy RLS " +
                        "mengizinkan akun membaca profilnya sendiri."
                )
            val profile = loadedProfile.profile
            if (!profile.isActive) {
                error("Akun kasir sedang tidak aktif.")
            }
            val role = profile.role.trim().lowercase()
            if (role !in listOf("owner", "manager", "kasir", "driver")) {
                error("Akun ini ber-role '$role' dan tidak memiliki akses POS.")
            }
            sessionStore.updateRole(role)

            val shiftDto = posApi.openShift(
                OpenPosShiftRequest(
                    shiftType = if (shift == ShiftType.MORNING) "morning" else "evening",
                    openingCashRupiah = openingCashRupiah
                )
            )
            sessionStore.saveShift(shiftDto)
            val transactionCount = posApi.getSuccessfulShiftSales("eq.${shiftDto.id}").size
            Result.success(
                Cashier(
                    id = profile.id,
                    username = profile.username ?: email,
                    displayName = profile.displayName,
                    profilePhotoPath = profile.profilePhotoPath,
                    profileEditingAvailable = loadedProfile.profileEditingAvailable,
                    activeShiftId = shiftDto.id,
                    shiftType = if (shiftDto.shiftType == "evening") ShiftType.EVENING else ShiftType.MORNING,
                    openingCashRupiah = shiftDto.openingCashRupiah,
                    transactionCount = transactionCount,
                    sessionExpiresAtMillis = (sessionStore.current()?.loginAtMillis
                        ?: System.currentTimeMillis()) + AuthSessionStore.SESSION_DURATION_MILLIS
                )
            )
        } catch (e: Exception) {
            sessionStore.clear()
            Result.failure(e)
        }
    }

    override suspend fun restoreSession(): Result<Cashier?> {
        return try {
            val session = sessionStore.restore()
                ?: return Result.success(null)
            val shiftId = session.shiftId
                ?: run {
                    sessionStore.clear()
                    return Result.success(null)
                }
            val loadedProfile = loadUserProfile(session.userId)
                ?: run {
                    sessionStore.clear()
                    return Result.success(null)
                }
            val profile = loadedProfile.profile
            if (!profile.isActive) {
                sessionStore.clear()
                error("Akun kasir sedang tidak aktif.")
            }
            val role = profile.role.trim().lowercase()
            if (role !in listOf("owner", "manager", "kasir", "driver")) {
                sessionStore.clear()
                error("Akun ini tidak memiliki akses POS.")
            }
            sessionStore.updateRole(role)

            val shiftRecord = posApi.getOpenShifts(
                userIdFilter = "eq.${session.userId}",
                statusFilter = "eq.open"
            ).singleOrNull()
            if (shiftRecord == null || shiftRecord.id != shiftId) {
                sessionStore.clear()
                return Result.success(null)
            }
            val transactionCount = posApi.getSuccessfulShiftSales("eq.$shiftId").size
            val shiftType = shiftRecord.shiftType
            Result.success(
                Cashier(
                    id = profile.id,
                    username = profile.username ?: profile.displayName,
                    displayName = profile.displayName,
                    profilePhotoPath = profile.profilePhotoPath,
                    profileEditingAvailable = loadedProfile.profileEditingAvailable,
                    activeShiftId = shiftRecord.id,
                    shiftType = if (shiftType == "evening") ShiftType.EVENING else ShiftType.MORNING,
                    openingCashRupiah = shiftRecord.openingCashRupiah,
                    transactionCount = transactionCount,
                    sessionExpiresAtMillis = session.loginAtMillis + AuthSessionStore.SESSION_DURATION_MILLIS
                )
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun logout() {
        sessionStore.clear()
    }

    private suspend fun loadUserProfile(userId: String): LoadedUserProfile? {
        return try {
            posApi.getUserProfile("eq.$userId").singleOrNull()?.let {
                LoadedUserProfile(it, profileEditingAvailable = true)
            }
        } catch (exception: HttpException) {
            val detail = exception.response()?.errorBody()?.string().orEmpty()
            val photoColumnMissing = detail.contains("foto_profil_path", ignoreCase = true) &&
                (detail.contains("does not exist", ignoreCase = true) ||
                    detail.contains("schema cache", ignoreCase = true) ||
                    detail.contains("could not find", ignoreCase = true))
            if (!photoColumnMissing) throw exception
            posApi.getUserProfileWithoutPhoto("eq.$userId").singleOrNull()?.let {
                LoadedUserProfile(it, profileEditingAvailable = false)
            }
        }
    }
}
