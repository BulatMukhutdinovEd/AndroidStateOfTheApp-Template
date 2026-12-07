package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class SettleTest {
    private val timur = SampleData.timur
    private val ruslan = SampleData.ruslan
    private val marat = SampleData.marat

    @Test
    fun everyBalanceEndsAtZero() {
        val balances = mapOf(timur to Money(60000), ruslan to Money(-30000), marat to Money(-30000))
        val left = balances.mapValues { it.value.satang }.toMutableMap()
        for (t in settle(balances)) {
            left[t.from] = left.getValue(t.from) + t.amount.satang
            left[t.to] = left.getValue(t.to) - t.amount.satang
        }
        assertEquals(setOf(0L), left.values.toSet())
    }

    @Test
    fun nothingToSettle() {
        assertEquals(emptyList(), settle(mapOf(timur to Money.ZERO)))
    }
}
