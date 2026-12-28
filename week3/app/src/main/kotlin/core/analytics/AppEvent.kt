package com.stateoftheapp.soibite.core.analytics

// An event of SoiBite: something that the user did, or something that happened to him.
// Each event of our event schema is a class here: its name and its properties are written in 1 place.
sealed interface AppEvent {

    // The name of the event in PostHog.
    val name: String

    // What we know about the event: the names of its properties and their values.
    val properties: Map<String, Any>

    // The user sees another screen.
    data class ScreenView(val screenName: String) : AppEvent {
        override val name: String = "screen_view"
        override val properties: Map<String, Any> = mapOf(
            "screen_name" to screenName,
        )
    }

    // The user opened the screen of a dish.
    // value: the price of the dish in baht.
    data class ViewItem(val itemId: String, val value: Int) : AppEvent {
        override val name: String = "view_item"
        override val properties: Map<String, Any> = mapOf(
            "item_id" to itemId,
            "value" to value,
            "currency" to "THB",
        )
    }

    // The user put a dish into his cart.
    // quantity: how many of the dish. value: the price of all of them in baht.
    data class AddToCart(val itemId: String, val quantity: Int, val value: Int) : AppEvent {
        override val name: String = "add_to_cart"
        override val properties: Map<String, Any> = mapOf(
            "item_id" to itemId,
            "quantity" to quantity,
            "value" to value,
            "currency" to "THB",
        )
    }

    // The user opened Checkout.
    // value: the price of his cart in baht.
    data class BeginCheckout(val value: Int) : AppEvent {
        override val name: String = "begin_checkout"
        override val properties: Map<String, Any> = mapOf(
            "value" to value,
            "currency" to "THB",
        )
    }

    // The order of the user is placed.
    // orderId: the id of the order. value: its price in baht.
    data class Purchase(val orderId: Long, val value: Int) : AppEvent {
        override val name: String = "purchase"
        override val properties: Map<String, Any> = mapOf(
            "order_id" to orderId,
            "value" to value,
            "currency" to "THB",
        )
    }

    // The order of the user did not go through.
    // reason: why, as a short name: "no_connection".
    data class OrderFailed(val reason: String) : AppEvent {
        override val name: String = "order_failed"
        override val properties: Map<String, Any> = mapOf(
            "reason" to reason,
        )
    }
    // The user answered the question of Android about the camera.
    // allowed: true when he allowed it.
    data class CameraAnswered(val allowed: Boolean) : AppEvent {
        override val name: String = "camera_answered"
        override val properties: Map<String, Any> = mapOf(
            "allowed" to allowed,
        )
    }
}
