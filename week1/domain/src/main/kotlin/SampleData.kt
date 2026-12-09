package com.stateoftheapp.tripsplit

object SampleData {
    val timur = Person(1, "Timur Safin")
    val ruslan = Person(2, "Ruslan Garaev", phone = "081-555-0101")
    val marat = Person(3, "Marat Valiev")
    val people = listOf(timur, ruslan, marat)

    val dinner = Expense(
        title = "Dinner at the night market",
        payer = timur,
        amount = Money(90000),
        shares = listOf(Share(timur, Money(30000)), Share(ruslan, Money(30000)), Share(marat, Money(30000))),
        note = "Som tam and grilled fish",
        category = Category.FOOD,
        id = 1,
    )
    val taxi = Expense(
        title = "Taxi to the pier",
        payer = ruslan,
        amount = Money(45050),
        shares = listOf(Share(timur, Money(15017)), Share(ruslan, Money(15017)), Share(marat, Money(15016))),
        category = Category.TRANSPORT,
        id = 2,
    )
    val hotel = Expense(
        title = "Hotel, one night",
        payer = marat,
        amount = Money(300000),
        shares = listOf(Share(timur, Money(100000)), Share(ruslan, Money(100000)), Share(marat, Money(100000))),
        note = "Two rooms",
        category = Category.LODGING,
        id = 3,
    )
    val boat = Expense(
        title = "Boat trip",
        payer = timur,
        amount = Money(120000),
        shares = listOf(Share(ruslan, Money(60000)), Share(marat, Money(60000))),
        category = Category.OTHER,
        id = 4,
    )

    val trip = Trip("Krabi weekend", people, listOf(dinner, taxi, hotel, boat))

    // A whole week: 16 expenses over 4 days, each split equally among the 3.
    val week = Trip(
        "Krabi week",
        people,
        listOf(
            equal(1, "Taxi from the airport", ruslan, 60000, category = Category.TRANSPORT),
            equal(1, "Hotel, 3 nights", marat, 900000, "Two rooms", Category.LODGING),
            equal(
                1,
                "Dinner at the night market by the river in Ao Nang",
                timur,
                90000,
                "Som tam and grilled fish, and we went back for more because we could not stop eating",
                Category.FOOD,
            ),
            equal(1, "Mango sticky rice", ruslan, 15000, category = Category.FOOD),
            equal(2, "Breakfast", timur, 36000, category = Category.FOOD),
            equal(2, "Boat to Phi Phi", timur, 360000, "Long-tail boat"),
            equal(2, "Snorkel masks", marat, 45000),
            equal(2, "Lunch on the beach", ruslan, 75000, category = Category.FOOD),
            equal(3, "Scooters for the day", marat, 75000, category = Category.TRANSPORT),
            equal(3, "Petrol", ruslan, 20000, category = Category.TRANSPORT),
            equal(3, "Coffee", timur, 25500, category = Category.FOOD),
            equal(3, "Thai massage", marat, 120000, "1 hour each"),
            equal(3, "Seafood dinner", timur, 145050, "Crab and prawns", Category.FOOD),
            equal(4, "Breakfast", ruslan, 33000, category = Category.FOOD),
            equal(4, "Gifts for home", marat, 60000),
            equal(4, "Taxi to the airport", timur, 65000, category = Category.TRANSPORT),
        ).mapIndexed { i, expense -> expense.copy(id = i + 1) },
    )

    // A new trip: no expenses yet.
    val empty = Trip("Pattaya weekend", people, emptyList())

    // An expense of one day, split equally; the first people get the satang that is left.
    private fun equal(
        day: Int,
        title: String,
        payer: Person,
        satang: Long,
        note: String? = null,
        category: Category = Category.OTHER,
    ): Expense {
        val part = satang / people.size
        val rest = satang % people.size
        val shares = people.mapIndexed { i, person ->
            val extra = if (i < rest) 1L else 0L
            Share(person, Money(part + extra))
        }
        return Expense(title, payer, Money(satang), shares, note, category, day)
    }
}
