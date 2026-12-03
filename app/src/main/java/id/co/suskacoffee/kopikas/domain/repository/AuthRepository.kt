package id.co.suskacoffee.kopikas.domain.repository

import id.co.suskacoffee.kopikas.domain.model.Cashier
import id.co.suskacoffee.kopikas.domain.model.ShiftType

interface AuthRepository {
    suspend fun login(
        email: String,
        pin: String,
        shift: ShiftType,
        openingCashRupiah: Long
    ): Result<Cashier>

    suspend fun restoreSession(): Result<Cashier?>

    suspend fun logout()
}
