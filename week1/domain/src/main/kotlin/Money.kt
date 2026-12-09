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

        // TODO(step 5): read amounts such as "450.50", "450" and "450.5" as Money,
        //  with no Double: digits, at most 1 dot, at most 2 digits after it.
        //  Any other text gives null.
        //  Hint: split(".") cuts the text at each dot;
        //  getOrElse(i) { … } gives the item i, or … if there is none;
        //  all { it.isDigit() } is true when each character is a digit;
        //  padEnd(2, '0') adds zeros at the end; toLongOrNull() gives null for a number too big.
        //  Done when: MoneyParseTest is green, and the form takes 45.50 with no error.
        fun parse(text: String): Money? = null
    }
}
