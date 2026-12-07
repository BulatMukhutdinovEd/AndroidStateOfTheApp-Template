package com.stateoftheapp.tripsplit

import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@Ignore // Lecture 4: remove this line when you start Money.parse.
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
}
