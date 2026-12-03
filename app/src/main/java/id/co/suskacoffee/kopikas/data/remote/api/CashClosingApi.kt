package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingSummaryDto
import id.co.suskacoffee.kopikas.data.remote.dto.GetCashClosingSummaryRequest
import id.co.suskacoffee.kopikas.data.remote.dto.SubmitCashClosingRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface CashClosingApi {
    @POST("rpc/get_pos_cash_closing_summary")
    suspend fun getSummary(
        @Body request: GetCashClosingSummaryRequest
    ): CashClosingSummaryDto

    @POST("rpc/close_pos_shift")
    suspend fun submitClosing(
        @Body request: SubmitCashClosingRequest
    ): CashClosingDto
}
