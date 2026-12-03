package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.api.CashClosingApi
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingSummaryDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto
import id.co.suskacoffee.kopikas.data.remote.dto.GetCashClosingSummaryRequest
import id.co.suskacoffee.kopikas.data.remote.dto.SubmitCashClosingRequest
import id.co.suskacoffee.kopikas.domain.repository.CashClosingRepository
import javax.inject.Inject

class CashClosingRepositoryImpl @Inject constructor(
    private val api: CashClosingApi
) : CashClosingRepository {
    override suspend fun getSummary(shiftId: String): Result<CashClosingSummaryDto> =
        try {
            Result.success(api.getSummary(GetCashClosingSummaryRequest(shiftId)))
        } catch (exception: Exception) {
            Result.failure(exception)
        }

    override suspend fun closeShift(
        shiftId: String,
        denominations: List<CashDenominationDto>,
        note: String
    ): Result<CashClosingDto> =
        try {
            Result.success(
                api.submitClosing(
                    SubmitCashClosingRequest(
                        shiftId = shiftId,
                        denominations = denominations,
                        note = note
                    )
                )
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
}
