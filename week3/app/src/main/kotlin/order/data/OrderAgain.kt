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
    // TODO(step 10): A dish of an old order can leave the menu. Do not crash: leave this dish out.
    //  Replace map with mapNotNull, and take !! away: find returns null when no dish fits.
    //  When dish is null, the block must give null too, and mapNotNull drops this dish.
    //  Hint: no return here. The last value of the block is what it gives: if (…) { null } else { … }
    //  Done when: all the tests of OrderAgainTest are green,
    //  and a tap on Order again in order 8 puts the chicken satay into the cart.
    return lines.map { line ->
        val dish = menu.find { it.id == line.dishId }!!
        DishAgain(dish = dish, quantity = line.quantity)
    }
}
