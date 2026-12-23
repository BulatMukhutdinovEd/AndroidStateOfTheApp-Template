package com.stateoftheapp.soibite.menu.data

// A dish of the menu.
data class Dish(
    val id: String,
    val name: String,
    // The stall that cooks it.
    val stall: Stall,
    // The price in baht.
    val price: Int,
    val category: Category,
    // A few words about the dish, for its own screen.
    val about: String,
    // What is in the dish that some people cannot eat.
    val contains: String,
)

// A stall of a market. Each stall has its own color in the app.
enum class Stall(val title: String) {
    NOI(title = "Auntie Noi's Wok"),
    TAM(title = "Som Tam Station"),
    LEK(title = "Uncle Lek Grill"),
    SWEET(title = "Sweet Mango"),
}

// The kinds of dishes: the filter of the menu has a chip for each kind.
enum class Category {
    NOODLES,
    GRILL,
    SALADS,
    SWEETS,
    RICE,
}
