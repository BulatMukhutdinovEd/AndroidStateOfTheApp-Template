package com.stateoftheapp.soibite.core.network

import android.content.Context
import android.net.ConnectivityManager
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.market.data.markets
import com.stateoftheapp.soibite.menu.data.Category
import com.stateoftheapp.soibite.menu.data.Dish
import com.stateoftheapp.soibite.menu.data.Stall
import kotlinx.coroutines.delay
import java.io.IOException

// The server of the markets. SoiBite has no real server: this class plays its part inside the app.
// It waits as a network does, and it fails when the phone has no connection.
class Kitchen(context: Context) {

    private val connectivityManager =
        context.getSystemService(ConnectivityManager::class.java)

    // The server remembers the number of its last order: here in a small file on the phone.
    private val memory = context.getSharedPreferences("kitchen", Context.MODE_PRIVATE)

    // The dishes that the market sells now.
    suspend fun menu(marketId: String): List<Dish> {
        delay(1_200)
        checkConnection()
        val market = markets.first { it.id == marketId }
        return dishes.filter { it.stall in market.stalls }
    }

    // The dish with this id.
    suspend fun dish(id: String): Dish {
        delay(600)
        checkConnection()
        return dishes.first { it.id == id }
    }

    // Takes an order and returns its number: the number that the counter calls.
    suspend fun placeOrder(
        marketId: String,
        lines: List<CartLine>,
        note: String,
    ): Int {
        delay(1_500)
        checkConnection()
        val number = memory.getInt("last_number", 41) + 1
        memory.edit()
            .putInt("last_number", number)
            .apply()
        return number
    }

    // No network on the phone: the request fails, as a real request does.
    private fun checkConnection() {
        if (connectivityManager.activeNetwork == null) {
            throw IOException("No connection")
        }
    }
}

// All the dishes of all the markets.
private val dishes = listOf(
    Dish(
        id = "padthai",
        name = "Pad thai with shrimp",
        stall = Stall.NOI,
        price = 80,
        category = Category.NOODLES,
        about = "Rice noodles fried in a hot wok with shrimp, egg, tofu and bean sprouts, " +
            "in a sweet and sour tamarind sauce.",
        contains = "peanuts, shrimp and egg",
    ),
    Dish(
        id = "krapao",
        name = "Pad krapao with a fried egg",
        stall = Stall.NOI,
        price = 70,
        category = Category.RICE,
        about = "Minced pork fried with holy basil, garlic and chili, on rice, " +
            "with a fried egg on top.",
        contains = "egg, soy and fish sauce",
    ),
    Dish(
        id = "somtam",
        name = "Som tam",
        stall = Stall.TAM,
        price = 60,
        category = Category.SALADS,
        about = "Green papaya salad from the mortar, with tomato, long beans, lime and chili.",
        contains = "peanuts, dried shrimp and fish sauce",
    ),
    Dish(
        id = "satay",
        name = "Chicken satay, 5 sticks",
        stall = Stall.LEK,
        price = 75,
        category = Category.GRILL,
        about = "Chicken in turmeric and coconut milk from the charcoal grill, " +
            "with a peanut sauce.",
        contains = "peanuts",
    ),
    Dish(
        id = "prawn",
        name = "Grilled river prawns with hot seafood sauce",
        stall = Stall.LEK,
        price = 220,
        category = Category.GRILL,
        about = "2 big river prawns from the charcoal grill, " +
            "with a green sauce of chili, garlic and lime.",
        contains = "prawns and fish sauce",
    ),
    Dish(
        id = "mango",
        name = "Mango sticky rice",
        stall = Stall.SWEET,
        price = 90,
        category = Category.SWEETS,
        about = "Ripe mango with sticky rice in sweet coconut milk and crispy mung beans.",
        contains = "coconut milk and mung beans",
    ),
    Dish(
        id = "milktea",
        name = "Thai iced milk tea",
        stall = Stall.SWEET,
        price = 45,
        category = Category.SWEETS,
        about = "Strong orange tea with condensed milk, on a lot of ice.",
        contains = "milk",
    ),
)
