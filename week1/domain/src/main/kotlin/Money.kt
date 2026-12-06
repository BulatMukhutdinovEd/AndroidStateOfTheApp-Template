data class Money(val satang: Long) {
    // TODO(step 1): baht — the whole baht part, a Long.
    //  Look at: Person.initials.
    //  Done when: MoneyFormatTest is green.
    val baht: Long
        get() = 0

    // TODO(step 1): the text form, for example ฿125.50.
    //  Satang always have 2 digits: 5 satang is ฿0.05.
    //  A negative amount starts with a minus: -฿12.50.
    //  Look at: Person.toString().
    //  Done when: Main prints ฿125.50.
    override fun toString(): String = ""

    operator fun plus(other: Money) = Money(satang + other.satang)
    operator fun minus(other: Money) = Money(satang - other.satang)
    operator fun unaryMinus() = Money(-satang)

    companion object {
        val ZERO = Money(0)

        // TODO(step 2): read "450.50", "450" and "450.5"
        //  as Money, with no Double. Bad text gives null.
        //  Look at: Person.parseId().
        //  Done when: MoneyParseTest is green
        //  and Main prints ฿450.50 for "450.5".
        fun parse(text: String): Money? = null
    }
}
