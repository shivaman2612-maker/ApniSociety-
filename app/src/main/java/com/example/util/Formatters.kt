package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {

    /**
     * Formats an integer rupee amount using Indian comma grouping (e.g., 1245000 -> "₹12,45,000").
     */
    fun formatInr(amount: Long): String {
        val negative = amount < 0
        val digits = abs(amount).toString()
        val formatted = if (digits.length <= 3) {
            digits
        } else {
            val lastThree = digits.takeLast(3)
            val rest = digits.dropLast(3)
            val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
            "$groupedRest,$lastThree"
        }
        return if (negative) "-₹$formatted" else "₹$formatted"
    }

    fun formatInr(amount: Int): String = formatInr(amount.toLong())

    /**
     * Formats timestamp as "DD MMM YYYY" (e.g., "28 Dec 2026").
     */
    fun formatDate(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        return sdf.format(Date(epochMillis))
    }

    /**
     * Formats timestamp as "hh:mm a" (e.g., "10:42 AM").
     */
    fun formatTime(epochMillis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
        return sdf.format(Date(epochMillis))
    }

    /**
     * Formats timestamp as "DD MMM, hh:mm a".
     */
    fun formatDateTime(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
        return sdf.format(Date(epochMillis))
    }

    fun generatePassCode(): String {
        val num = (1000..9999).random()
        return "GP-$num"
    }

    fun generateReceiptId(sequenceSeed: Long = System.currentTimeMillis()): String {
        val tail = (sequenceSeed % 900000L + 100000L).toString()
        return "RCPT-26-$tail"
    }

    fun generateTicketId(sequenceSeed: Long = System.currentTimeMillis()): String {
        val tail = (sequenceSeed % 9000L + 1000L).toString()
        return "TKT-$tail"
    }

    fun formatIndianPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }.takeLast(10)
        return if (digits.length == 10) {
            "+91 ${digits.substring(0, 5)} ${digits.substring(5)}"
        } else {
            if (raw.startsWith("+91")) raw else "+91 $raw"
        }
    }
}
