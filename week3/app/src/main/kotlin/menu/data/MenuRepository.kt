package com.stateoftheapp.soibite.menu.data

import com.stateoftheapp.soibite.core.network.Kitchen

// The menu of a market. The dishes come from the server.
class MenuRepository(private val kitchen: Kitchen) {

    // The last menu that came, kept in memory: the Dish screen takes its dish from here.
    private var lastMenu: List<Dish> = emptyList()

    // The dishes that the market sells now.
    // Fails with an IOException when the phone has no connection.
    suspend fun menu(marketId: String): List<Dish> {
        val dishes = kitchen.menu(marketId = marketId)
        lastMenu = dishes
        return dishes
    }

    // The dish with this id: from the last menu, or from the server when the app has no menu yet.
    // Fails with an IOException when the phone has no connection.
    suspend fun dish(id: String): Dish {
        val known = lastMenu.find { it.id == id }
        if (known != null) {
            return known
        }
        return kitchen.dish(id = id)
    }
}
