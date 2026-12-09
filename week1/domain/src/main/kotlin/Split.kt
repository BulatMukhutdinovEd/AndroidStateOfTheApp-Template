package com.stateoftheapp.tripsplit

fun splitEqually(total: Money, parts: Int): List<Money> {
    require(parts >= 1)
    val part = total.satang / parts
    val rest = total.satang % parts
    return List(parts) { i ->
        when {
            rest > 0 && i < rest -> Money(part + 1)
            rest < 0 && i < -rest -> Money(part - 1)
            else -> Money(part)
        }
    }
}
