package com.stateoftheapp.soibite

import com.stateoftheapp.soibite.menu.data.Category
import com.stateoftheapp.soibite.menu.data.Dish
import com.stateoftheapp.soibite.menu.data.Stall

// The dishes of our tests.
val somTam = Dish(
    id = "somtam",
    name = "Som tam",
    stall = Stall.TAM,
    price = 60,
    category = Category.SALADS,
    about = "",
    contains = "",
)

val satay = Dish(
    id = "satay",
    name = "Chicken satay",
    stall = Stall.LEK,
    price = 75,
    category = Category.GRILL,
    about = "",
    contains = "",
)
