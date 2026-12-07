package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class BalancesTest {
    private val trip = SampleData.trip

    @Test
    fun totalPaid() {
        val paid = totalPaid(trip.expenses)
        assertEquals(Money(210000), paid.getValue(SampleData.timur))
    }

    @Test
    fun totalOwedFromShares() {
        val owed = totalOwed(trip.expenses)
        assertEquals(Money(145017), owed.getValue(SampleData.timur))
    }

    @Test
    fun everyPersonHasABalance() {
        val balances = balances(trip.people, trip.expenses)
        assertEquals(trip.people.toSet(), balances.keys)
    }

    @Test
    fun balanceIsPaidMinusOwed() {
        val balances = balances(trip.people, trip.expenses)
        assertEquals(Money(210000 - 145017), balances.getValue(SampleData.timur))
    }

    @Test
    fun personWhoPaidNothing() {
        val dana = Person(4, "Dana Wong")
        val balances = balances(trip.people + dana, trip.expenses)
        assertEquals(Money.ZERO, balances.getValue(dana))
    }

    @Test
    fun balancesSumToZero() {
        val balances = balances(trip.people, trip.expenses)
        assertEquals(0L, balances.values.sumOf { it.satang })
    }
}
