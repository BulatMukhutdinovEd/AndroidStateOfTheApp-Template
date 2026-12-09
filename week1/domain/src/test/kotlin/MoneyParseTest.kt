package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyParseTest {
    @Test
    fun bahtAndSatang() {
        assertEquals(Money(45050), Money.parse("450.50"))
    }

    @Test
    fun wholeBaht() {
        assertEquals(Money(45000), Money.parse("450"))
    }

    @Test
    fun oneDigitAfterTheDot() {
        assertEquals(Money(45050), Money.parse("450.5"))
    }

    @Test
    fun badText() {
        assertNull(Money.parse("12x"))
    }

    @Test
    fun emptyText() {
        assertNull(Money.parse(""))
    }

    @Test
    fun tooBig() {
        assertNull(Money.parse("99999999999999999.99"))
    }
}
