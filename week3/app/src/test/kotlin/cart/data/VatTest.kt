package com.stateoftheapp.soibite.cart.data

import kotlin.test.Test
import kotlin.test.assertEquals

class VatTest {

    @Test
    fun vatIsInsideThePrice() {
        val vat = vatInside(totalBaht = 310)

        assertEquals(expected = 2028, actual = vat)
    }

    // TODO(step 1): Write a test for a cart of 70 baht, 1 pad krapao with a fried egg.
    //  The receipt of the counter says that its VAT is ฿4.58, so vatInside must return 458 satang.
    //  Name the test vatIsTheSameAsOnTheReceipt.
    //  Look at: the test vatIsInsideThePrice above.
    //  Done when: you run VatTest, your test is red, and it says:
    //  expected:<458> but was:<457>
}
