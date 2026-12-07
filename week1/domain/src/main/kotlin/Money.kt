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

        // TODO(lecture 4): read "450.50", "450" and "450.5"
        //  as Money, with no Double. Bad text gives null.
        //  Look at: Person.parseId().
        //  Done when: MoneyParseTest is green
        //  and Main prints ฿450.50 for "450.5".
        fun parse(text: String): Money? = null
    }
}
