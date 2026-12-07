package com.stateoftheapp.tripsplit

data class Trip(
    val name: String,
    val people: List<Person>,
    val expenses: List<Expense>,
) {
    val balances: Map<Person, Money> by lazy {
        balances(people, expenses)
    }
}
