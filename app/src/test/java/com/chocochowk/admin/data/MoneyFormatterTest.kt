package com.chocochowk.admin.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun parsesRupeesIntoIntegerPaise() {
        assertEquals(12_345L, MoneyFormatter.parseRupeesToPaise("123.45"))
        assertEquals(123_456L, MoneyFormatter.parseRupeesToPaise("1,234.56"))
        assertEquals(0L, MoneyFormatter.parseRupeesToPaise("0"))
        assertEquals(5_000L, MoneyFormatter.parseRupeesToPaise("50"))
    }

    @Test
    fun rejectsNegativeInvalidAndOverPrecisionAmounts() {
        assertNull(MoneyFormatter.parseRupeesToPaise("-10.00"))
        assertNull(MoneyFormatter.parseRupeesToPaise("12.345"))
        assertNull(MoneyFormatter.parseRupeesToPaise("not money"))
    }

    @Test
    fun formatsPaiseAsRupeesWithTwoDecimalPlaces() {
        assertEquals("₹123.45", MoneyFormatter.formatPaise(12_345L))
        assertEquals("₹0.00", MoneyFormatter.formatPaise(0L))
        assertEquals("₹50.00", MoneyFormatter.formatPaise(5_000L))
    }
}
