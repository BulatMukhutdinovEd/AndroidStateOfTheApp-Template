package com.stateoftheapp.tripsplit

data class Trip(
    val name: String,
    val people: List<Person>,
    val expenses: List<Expense>,
) {
    val balances: Map<Person, Money> by lazy {
        balances(people, expenses)
    }

    // A new expense on the last day of the trip, split equally among its people.
    fun newExpense(title: String, payer: Person, amount: Money): Expense {
        val parts = splitEqually(amount, people.size)
        val shares = people.zip(parts) { person, part -> Share(person, part) }
        val day = expenses.maxOfOrNull { it.day } ?: 1
        val id = (expenses.maxOfOrNull { it.id } ?: 0) + 1
        return Expense(title, payer, amount, shares, day = day, id = id)
    }
}
