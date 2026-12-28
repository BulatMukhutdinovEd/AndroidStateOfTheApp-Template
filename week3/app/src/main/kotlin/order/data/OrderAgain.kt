package com.stateoftheapp.soibite.order.data

import com.stateoftheapp.soibite.menu.data.Dish

// A dish of an old order as the menu has it today, and how many of it the user wants.
data class DishAgain(
    val dish: Dish,
    val quantity: Int,
)

// Looks for the dishes of an old order in the menu of today: the price of a dish may be new.
// lines: the dishes of the old order. menu: the dishes that the market sells now.
fun orderAgain(lines: List<OrderLine>, menu: List<Dish>): List<DishAgain> {
    return lines.mapNotNull { line ->
        val dish = menu.find { it.id == line.dishId }
        if (dish == null) {
            // the dish left the menu
            null
        } else {
            DishAgain(dish = dish, quantity = line.quantity)
        }
    }
}
