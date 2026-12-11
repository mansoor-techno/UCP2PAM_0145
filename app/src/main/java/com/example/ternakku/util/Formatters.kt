package com.example.ternakku.util

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Long): String =
    NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }.format(value)

/** Validasi format tanggal YYYY-MM-DD yang diminta backend. */
fun isValidDate(value: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false
    return try {
        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value)
        true
    } catch (_: Exception) {
        false
    }
}
