package com.stateoftheapp.soibite.cart.data

import com.stateoftheapp.soibite.FakeCartDao
import com.stateoftheapp.soibite.somTam
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CartRepositoryTest {

    private val repository = CartRepository(dao = FakeCartDao())

    @Test
    fun theLastOneTakesTheLineOut() = runTest {
        repository.add(dish = somTam, quantity = 1)

        repository.takeOne(dishId = somTam.id)

        val lines = repository.lines.first()
        assertEquals(expected = 0, actual = lines.size)
    }

    // TODO(step 4): Write a test: the user adds som tam 2 times, and the cart has 1 line for it.
    //  Call add 2 times, each time with the quantity 1. Then read the lines of the cart.
    //  Check 2 things: the cart has 1 line, and the quantity of this line is 2.
    //  Name the test theSameDishIsOneLine.
    //  Look at: the test theLastOneTakesTheLineOut above.
    //  Done when: both tests of CartRepositoryTest are green.
}
