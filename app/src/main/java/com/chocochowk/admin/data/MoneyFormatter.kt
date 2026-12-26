package com.chocochowk.admin.data

import java.math.BigDecimal
import java.math.RoundingMode

object MoneyFormatter {
    /**
     * Parses a rupee input into integer paise. Null means invalid input.
     * More than two decimal places and negative amounts are rejected.
     */
    fun parseRupeesToPaise(input: String): Long? {
        val normalized = input.trim().replace(",", "")
        if (normalized.isEmpty()) return 0L

        val amount = normalized.toBigDecimalOrNull() ?: return null
        if (amount.signum() < 0 || amount.scale() > 2) return null

        return runCatching {
            amount.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
        }.getOrNull()
    }

    fun formatPaise(paise: Long): String {
        val value = BigDecimal.valueOf(paise, 2).setScale(2, RoundingMode.HALF_UP)
        return "₹" + value.toPlainString()
    }
}
