package id.co.suskacoffee.kopikas.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CashClosingSummaryDto(
    @SerializedName("shift_id")
    val shiftId: String,
    @SerializedName("cash_sales_rupiah")
    val cashSalesRupiah: Long,
    @SerializedName("qris_sales_rupiah")
    val qrisSalesRupiah: Long,
    @SerializedName("opening_cash_rupiah")
    val openingCashRupiah: Long,
    @SerializedName("transaction_count")
    val transactionCount: Int
)

data class GetCashClosingSummaryRequest(
    @SerializedName("p_shift_id")
    val shiftId: String,
)

data class SubmitCashClosingRequest(
    @SerializedName("p_shift_id")
    val shiftId: String,
    @SerializedName("p_denominations")
    val denominations: List<CashDenominationDto>,
    @SerializedName("p_note")
    val note: String?
)

data class CashDenominationDto(
    @SerializedName("denomination_rupiah")
    val denominationRupiah: Long,
    val quantity: Int
)

data class CashClosingDto(
    @SerializedName("shift_id")
    val shiftId: String,
    @SerializedName("cash_sales_rupiah")
    val cashSalesRupiah: Long,
    @SerializedName("qris_sales_rupiah")
    val qrisSalesRupiah: Long,
    @SerializedName("opening_cash_rupiah")
    val openingCashRupiah: Long,
    @SerializedName("physical_cash_rupiah")
    val physicalCashRupiah: Long,
    @SerializedName("difference_rupiah")
    val differenceRupiah: Long,
    val note: String?
)
