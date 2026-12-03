package id.co.suskacoffee.kopikas.domain.model

data class CashClosing(
    val shiftId: String,
    val cashSalesRupiah: Long,
    val qrisSalesRupiah: Long,
    val openingCashRupiah: Long,
    val physicalCashRupiah: Long,
    val differenceRupiah: Long,
    val note: String?
)
