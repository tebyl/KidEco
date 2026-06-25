package com.example.kideco.utils

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object MoneyUtils {
    fun format(amount: Double, currencyCode: String): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return runCatching {
            formatter.currency = Currency.getInstance(currencyCode)
            formatter.format(amount)
        }.getOrElse {
            "${currencyCode.uppercase()} ${String.format(Locale.getDefault(), "%.0f", amount)}"
        }
    }
}
