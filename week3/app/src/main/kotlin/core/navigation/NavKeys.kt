package com.stateoftheapp.soibite.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// The keys of the screens of SoiBite: the back stack holds keys, and each key has its screen.

// The 3 tabs.
@Serializable
data object MenuKey : NavKey

@Serializable
data object CartKey : NavKey

@Serializable
data object OrdersKey : NavKey

// The screen of one dish: the key holds only the id of the dish.
@Serializable
data class DishKey(val id: String) : NavKey

// The screen where the user places his order.
@Serializable
data object CheckoutKey : NavKey

// The screen of one order: the key holds only the id of the order.
@Serializable
data class OrderKey(val id: Long) : NavKey

// The list of the markets, when the user changes his market.
@Serializable
data object MarketsKey : NavKey

// The scanner of the code on a table.
@Serializable
data object ScanKey : NavKey

@Serializable
data object SettingsKey : NavKey

// The events that this phone logged: only in the debug build.
@Serializable
data object InspectorKey : NavKey

// The name of the screen of a key, for the analytics.
fun screenName(key: NavKey): String {
    return when (key) {
        MenuKey -> "Menu"
        CartKey -> "Cart"
        OrdersKey -> "Orders"
        is DishKey -> "Dish"
        CheckoutKey -> "Checkout"
        is OrderKey -> "Order"
        MarketsKey -> "Markets"
        ScanKey -> "Scan"
        SettingsKey -> "Settings"
        InspectorKey -> "Event inspector"
        else -> "Unknown"
    }
}
