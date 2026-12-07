package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyFormatTest {
    @Test
    fun bahtIsTheWholePart() {
        assertEquals(125L, Money(12550).baht)
    }

    @Test
    fun printsTwoDigitsOfSatang() {
        assertEquals("฿125.50", Money(12550).toString())
    }

    @Test
    fun fiveSatang() {
        assertEquals("฿0.05", Money(5).toString())
    }

    @Test
    fun zero() {
        assertEquals("฿0.00", Money.ZERO.toString())
    }

    @Test
    fun wholeBaht() {
        assertEquals("฿900.00", Money(90000).toString())
    }

    @Test
    fun negative() {
        assertEquals("-฿12.50", Money(-1250).toString())
    }

    @Test
    fun negativeBahtOfNegative() {
        assertEquals(-12L, Money(-1250).baht)
    }
}
