package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseTest {
    @Test
    fun noteWhenPresent() {
        assertEquals("Two rooms", SampleData.hotel.noteOrDash())
    }

    @Test
    fun dashWhenMissing() {
        assertEquals("-", SampleData.taxi.noteOrDash())
    }

    @Test
    fun threeLargestByDefault() {
        assertEquals(
            listOf(SampleData.hotel, SampleData.boat, SampleData.dinner),
            SampleData.trip.expenses.largest(),
        )
    }

    @Test
    fun twoLargest() {
        assertEquals(
            listOf(SampleData.hotel, SampleData.boat),
            SampleData.trip.expenses.largest(n = 2),
        )
    }

    @Test
    fun moreThanTheList() {
        assertEquals(4, SampleData.trip.expenses.largest(n = 10).size)
    }
}
