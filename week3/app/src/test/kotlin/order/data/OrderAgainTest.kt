package com.stateoftheapp.soibite.order.data

import com.stateoftheapp.soibite.satay
import com.stateoftheapp.soibite.somTam
import kotlin.test.Test
import kotlin.test.assertEquals

class OrderAgainTest {

    // The menu of today.
    private val menu = listOf(satay, somTam)

    @Test
    fun theDishesOfTheOrderComeBack() {
        val lines = listOf(
            orderLine(dishId = "satay", quantity = 1),
            orderLine(dishId = "somtam", quantity = 2),
        )

        val dishes = orderAgain(lines = lines, menu = menu)

        assertEquals(
            expected = listOf(
                DishAgain(dish = satay, quantity = 1),
                DishAgain(dish = somTam, quantity = 2),
            ),
            actual = dishes,
        )
    }

    @Test
    fun aDishThatLeftTheMenuIsLeftOut() {
        val lines = listOf(
            orderLine(dishId = "satay", quantity = 1),
            orderLine(dishId = "coconut", quantity = 1),
        )

        val dishes = orderAgain(lines = lines, menu = menu)

        assertEquals(
            expected = listOf(DishAgain(dish = satay, quantity = 1)),
            actual = dishes,
        )
    }

    // A line of an old order: only the id of the dish and the quantity matter here.
    private fun orderLine(dishId: String, quantity: Int): OrderLine {
        return OrderLine(
            orderId = 1,
            dishId = dishId,
            name = "",
            price = 0,
            quantity = quantity,
        )
    }
}
