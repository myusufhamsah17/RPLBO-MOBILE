package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.domain.model.Cashier
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.domain.repository.AuthRepository
import id.co.suskacoffee.kopikas.data.remote.AuthSessionStore
import kotlinx.coroutines.delay
import javax.inject.Inject

class DemoAuthRepositoryImpl @Inject constructor() : AuthRepository {
    override suspend fun login(
        email: String,
        pin: String,
        shift: ShiftType,
        openingCashRupiah: Long
    ): Result<Cashier> {
        delay(800)
        return if (email == "demo@suskacoffee.co.id" && pin == "123456") {
            Result.success(
                Cashier(
                    id = "demo-user-123",
                    username = "demo_user",
                    displayName = "User Demo",
                    activeShiftId = "shift-demo-${System.currentTimeMillis()}",
                    shiftType = shift,
                    openingCashRupiah = openingCashRupiah,
                    sessionExpiresAtMillis = System.currentTimeMillis() + AuthSessionStore.SESSION_DURATION_MILLIS
                )
            )
        } else {
            Result.failure(Exception("Email atau PIN demo salah. Gunakan demo@suskacoffee.co.id / 123456"))
        }
    }

    override suspend fun restoreSession(): Result<Cashier?> = Result.success(null)

    override suspend fun logout() {
        // No-op for demo
    }
}
