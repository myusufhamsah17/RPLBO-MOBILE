package id.co.suskacoffee.kopikas.presentation.utils

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Long): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(value)
