package com.stateoftheapp.soibite.cart.data

import com.stateoftheapp.soibite.menu.data.Dish
import kotlinx.coroutines.flow.Flow

// The cart of the user: the dishes that he is going to order.
class CartRepository(private val dao: CartDao) {

    // The lines of the cart; the flow emits a new list after each change.
    val lines: Flow<List<CartLine>> = dao.lines()

    // Puts the dish into the cart. If the dish is there, its line gets a bigger quantity.
    suspend fun add(dish: Dish, quantity: Int) {
        val line = dao.line(dishId = dish.id)
        if (line == null) {
            dao.put(
                CartLine(
                    dish = dish,
                    quantity = quantity,
                    addedAt = System.currentTimeMillis(),
                )
            )
        } else {
            dao.put(line.copy(quantity = line.quantity + quantity))
        }
    }

    // Takes 1 of the dish out of the cart. The last one takes the whole line out.
    suspend fun takeOne(dishId: String) {
        val line = dao.line(dishId = dishId)
        if (line == null) {
            return
        }
        if (line.quantity > 1) {
            dao.put(line.copy(quantity = line.quantity - 1))
        } else {
            dao.remove(dishId = dishId)
        }
    }

    // Puts a line back as it was: for Undo.
    suspend fun restore(line: CartLine) {
        dao.put(line)
    }

    // Makes the cart empty.
    suspend fun clear() {
        dao.clear()
    }
}

// The price of all the lines in baht.
fun List<CartLine>.total(): Int {
    return sumOf { it.total }
}

// The VAT of 7% that is inside a price, in satang (1 baht is 100 satang).
// in: 310 (baht)  out: 2028 (satang, so 20.28 baht)
fun vatInside(totalBaht: Int): Long {
    val satang = totalBaht * 100L
    // the price is 107 parts, and 7 of them are the VAT
    // TODO(step 2): Round the result to the nearest satang: 457.94 satang is 458.
    //  Now the division of 2 whole numbers drops the part after the dot, so 457.94 is 457.
    //  Hint: first satang * 7, then add 53, the half of 107, and only then divide by 107.
    //  Done when: both tests of VatTest are green.
    return satang * 7 / 107
}
