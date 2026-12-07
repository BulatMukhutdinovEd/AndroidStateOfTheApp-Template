package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class BalancesTest {
    private val trip = SampleData.trip

    @Test fun totalPaid() = assertEquals(Money(210000), totalPaid(trip.expenses).getValue(SampleData.timur))

    @Test fun totalOwedFromShares() = assertEquals(Money(145017), totalOwed(trip.expenses).getValue(SampleData.timur))

    @Test fun everyPersonHasABalance() = assertEquals(trip.people.toSet(), balances(trip.people, trip.expenses).keys)

    @Test fun balanceIsPaidMinusOwed() =
        assertEquals(Money(210000 - 145017), balances(trip.people, trip.expenses).getValue(SampleData.timur))

    @Test fun personWhoPaidNothing() {
        val dana = Person(4, "Dana Wong")
        assertEquals(Money.ZERO, balances(trip.people + dana, trip.expenses).getValue(dana))
    }

    @Test fun balancesSumToZero() =
        assertEquals(0L, balances(trip.people, trip.expenses).values.sumOf { it.satang })
}
