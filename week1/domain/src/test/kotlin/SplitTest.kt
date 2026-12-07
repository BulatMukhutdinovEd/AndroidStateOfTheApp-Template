package com.stateoftheapp.tripsplit

import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Ignore // Lecture 4: remove this line when you start splitEqually.
class SplitTest {
    @Test
    fun tenBahtAmongThree() {
        assertEquals(listOf(Money(334), Money(333), Money(333)), splitEqually(Money(1000), 3))
    }

    @Test
    fun exactSplit() {
        assertEquals(List(3) { Money(30000) }, splitEqually(Money(90000), 3))
    }

    @Test
    fun partsAddUpToTheTotal() {
        for (total in listOf(1L, 99L, 100_00L, 12_345L)) {
            for (parts in 1..7) {
                val split = splitEqually(Money(total), parts)
                assertEquals(total, split.sumOf { it.satang })
            }
        }
    }

    @Test
    fun refund() {
        val parts = splitEqually(Money(-1000), 3)
        assertEquals(-1000L, parts.sumOf { it.satang })
        assertEquals(listOf(Money(-334), Money(-333), Money(-333)), parts)
    }

    @Test
    fun zero() {
        assertEquals(List(2) { Money.ZERO }, splitEqually(Money.ZERO, 2))
    }

    @Test
    fun noParts() {
        assertFailsWith<IllegalArgumentException> { splitEqually(Money(1000), 0) }
    }
}
