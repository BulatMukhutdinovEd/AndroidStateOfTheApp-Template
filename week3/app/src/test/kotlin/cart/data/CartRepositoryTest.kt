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

    @Test
    fun theSameDishIsOneLine() = runTest {
        repository.add(dish = somTam, quantity = 1)
        repository.add(dish = somTam, quantity = 1)

        val lines = repository.lines.first()
        assertEquals(expected = 1, actual = lines.size)
        assertEquals(expected = 2, actual = lines.first().quantity)
    }
}
