package id.co.suskacoffee.kopikas.data.repository

import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingSummaryDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto
import id.co.suskacoffee.kopikas.domain.repository.CashClosingRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class DemoCashClosingRepositoryImpl @Inject constructor() : CashClosingRepository {
    override suspend fun getSummary(shiftId: String): Result<CashClosingSummaryDto> {
        delay(500)
        return Result.success(
            CashClosingSummaryDto(
                shiftId = shiftId,
                cashSalesRupiah = 150000L,
                qrisSalesRupiah = 75000L,
                openingCashRupiah = 200000L,
                transactionCount = 12
            )
        )
    }

    override suspend fun closeShift(
        shiftId: String,
        denominations: List<CashDenominationDto>,
        note: String
    ): Result<CashClosingDto> {
        delay(1000)
        val physicalCash = denominations.sumOf { it.denominationRupiah * it.quantity }
        val expectedCash = 150000L + 200000L
        return Result.success(
            CashClosingDto(
                shiftId = shiftId,
                cashSalesRupiah = 150000L,
                qrisSalesRupiah = 75000L,
                openingCashRupiah = 200000L,
                physicalCashRupiah = physicalCash,
                differenceRupiah = physicalCash - expectedCash,
                note = note
            )
        )
    }
}
