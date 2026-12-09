package com.stateoftheapp.tripsplit

fun main() {
    val trip = SampleData.trip
    println("Trip: ${trip.name}")
    println("People: ${trip.people.joinToString()}")

    println()
    println("Money: ${Money(12550)}")
    println("Text \"450.5\" as money: ${Money.parse("450.5")}")

    println()
    println("Expenses:")
    for (expense in trip.expenses) {
        println("  ${expense.title}: ${expense.amount}, paid by ${expense.payer.name}, note: ${expense.noteOrDash()}")
    }

    println()
    println("Split rules:")
    val rules = listOf(
        SplitRule.Equal,
        SplitRule.Exact(mapOf(SampleData.timur to Money(20000), SampleData.ruslan to Money(10000))),
        SplitRule.Percent(mapOf(SampleData.timur to 50, SampleData.ruslan to 30, SampleData.marat to 20)),
    )
    for (rule in rules) println("  ${describe(rule)}")

    println()
    println("Balances:")
    val balances = trip.balances
    for ((person, money) in balances) println("  ${person.name}: $money")
    println("Sum of balances: ${Money(balances.values.sumOf { it.satang })}")

    println()
    println("Payments:")
    for (transfer in settle(balances)) {
        println("  ${transfer.from.name} pays ${transfer.to.name} ${transfer.amount}")
    }

    println()
    println("The 3 largest expenses:")
    for (expense in trip.expenses.largest()) println("  ${expense.title}: ${expense.amount}")
    println("The 2 largest expenses:")
    for (expense in trip.expenses.largest(n = 2)) println("  ${expense.title}: ${expense.amount}")

    println()
    println("฿10.00 among 3: ${splitEqually(Money(1000), 3)}")
}
