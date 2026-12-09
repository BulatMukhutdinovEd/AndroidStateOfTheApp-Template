package com.stateoftheapp.tripsplit

import kotlin.test.Test
import kotlin.test.assertEquals

class SplitRuleTest {
    @Test
    fun equal() {
        assertEquals("split equally", describe(SplitRule.Equal))
    }

    @Test
    fun exact() {
        assertEquals(
            "exact amounts for 2 people",
            describe(SplitRule.Exact(mapOf(SampleData.timur to Money(100), SampleData.ruslan to Money(200)))),
        )
    }

    @Test
    fun percent() {
        val rule = SplitRule.Percent(mapOf(SampleData.timur to 50, SampleData.ruslan to 50))
        assertEquals("by percent, largest share 50%", describe(rule))
    }
}
