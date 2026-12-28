package com.stateoftheapp.soibite.market.data

import com.stateoftheapp.soibite.menu.data.Stall

// A night market: SoiBite shows the menu of one market at a time.
data class Market(
    val id: String,
    val name: String,
    // The stalls of this market.
    val stalls: List<Stall>,
    // Where the user picks up his food.
    val pickUp: String,
)

// The markets that work with SoiBite.
val markets = listOf(
    Market(
        id = "lantern",
        name = "Lantern Market",
        stalls = listOf(Stall.NOI, Stall.TAM, Stall.LEK, Stall.SWEET),
        pickUp = "The counter at the entrance",
    ),
    Market(
        id = "river",
        name = "River Market",
        stalls = listOf(Stall.LEK, Stall.SWEET),
        pickUp = "The counter by the pier",
    ),
)

// The market of a code on a table; null: this is not a code of SoiBite.
// in: "soibite:lantern-market"  out: Lantern Market
fun marketOfCode(code: String): Market? {
    return markets.find { code == "soibite:${it.id}-market" }
}
