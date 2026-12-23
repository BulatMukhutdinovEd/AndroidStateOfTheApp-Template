package com.stateoftheapp.soibite.cart.data

import com.stateoftheapp.soibite.menu.data.Dish
import kotlinx.coroutines.flow.Flow

// The cart of the user: the dishes that he is going to order.
class CartRepository(private val dao: CartDao) {

    // The lines of the cart; the flow emits a new list after each change.
    val lines: Flow<List<CartLine>> = dao.lines()

    // Puts the dish into the cart. If the dish is there, its line gets a bigger quantity.
    // TODO(step 7): MenuViewModel logs add_to_cart, but it is not the only place that adds a dish.
    //  Find each call of this function: right click on its name add, then Find Usages.
    //  Log AppEvent.AddToCart after each call that has no log yet,
    //  with the quantity that this call adds and the price of all the added dishes.
    //  Done when: Add to cart on the screen of a dish and plus in the cart
    //  each give 1 line add_to_cart in the Event inspector.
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
    // the price is 107 parts, and 7 of them are the VAT; + 53 rounds to the nearest satang
    return (satang * 7 + 53) / 107
}
