package com.stateoftheapp.tripsplit

data class Money(val satang: Long) {
    val baht: Long
        get() = satang / 100

    override fun toString(): String {
        val sign = if (satang < 0) "-" else ""
        val positive = if (satang < 0) -satang else satang
        val rest = (positive % 100).toString().padStart(2, '0')
        return "$sign฿${positive / 100}.$rest"
    }

    operator fun plus(other: Money) = Money(satang + other.satang)
    operator fun minus(other: Money) = Money(satang - other.satang)
    operator fun unaryMinus() = Money(-satang)

    companion object {
        val ZERO = Money(0)

        fun parse(text: String): Money? {
            val parts = text.trim().split(".")
            if (parts.size > 2) {
                return null
            }
            val baht = parts[0]
            val after = parts.getOrElse(1) { "" }
            if (baht.isEmpty() || after.length > 2) {
                return null
            }
            if (!(baht + after).all { it.isDigit() }) {
                return null
            }
            val digits = baht + after.padEnd(2, '0')
            val satang = digits.toLongOrNull() ?: return null
            return Money(satang)
        }
    }
}
