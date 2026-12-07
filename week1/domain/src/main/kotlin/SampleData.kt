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
    )
    val taxi = Expense(
        title = "Taxi to the pier",
        payer = ruslan,
        amount = Money(45050),
        shares = listOf(Share(timur, Money(15017)), Share(ruslan, Money(15017)), Share(marat, Money(15016))),
        category = Category.TRANSPORT,
    )
    val hotel = Expense(
        title = "Hotel, one night",
        payer = marat,
        amount = Money(300000),
        shares = listOf(Share(timur, Money(100000)), Share(ruslan, Money(100000)), Share(marat, Money(100000))),
        note = "Two rooms",
        category = Category.LODGING,
    )
    val boat = Expense(
        title = "Boat trip",
        payer = timur,
        amount = Money(120000),
        shares = listOf(Share(ruslan, Money(60000)), Share(marat, Money(60000))),
        category = Category.OTHER,
    )

    val trip = Trip("Krabi weekend", people, listOf(dinner, taxi, hotel, boat))
}
