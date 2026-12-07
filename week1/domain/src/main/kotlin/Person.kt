package com.stateoftheapp.tripsplit

data class Person(
    val id: Int,
    val name: String,
    val phone: String? = null,
) {
    val initials: String
        get() = name.split(" ").joinToString("") { it.take(1) }

    override fun toString(): String = "$name ($initials)"

    fun contact(): String = phone ?: "no phone"

    companion object {
        fun parseId(text: String): Int? =
            text.trim().toIntOrNull()?.takeIf { it > 0 }
    }
}
