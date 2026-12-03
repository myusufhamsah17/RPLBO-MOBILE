package id.co.suskacoffee.kopikas.domain.repository

import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingSummaryDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto

interface CashClosingRepository {
    suspend fun getSummary(shiftId: String): Result<CashClosingSummaryDto>

    suspend fun closeShift(
        shiftId: String,
        denominations: List<CashDenominationDto>,
        note: String
    ): Result<CashClosingDto>
}
