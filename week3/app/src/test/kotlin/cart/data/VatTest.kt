package com.stateoftheapp.soibite.cart.data

import kotlin.test.Test
import kotlin.test.assertEquals

class VatTest {

    @Test
    fun vatIsInsideThePrice() {
        val vat = vatInside(totalBaht = 310)

        assertEquals(expected = 2028, actual = vat)
    }

    @Test
    fun vatIsTheSameAsOnTheReceipt() {
        val vat = vatInside(totalBaht = 70)

        assertEquals(expected = 458, actual = vat)
    }
}
