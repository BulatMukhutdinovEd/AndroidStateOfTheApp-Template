package com.stateoftheapp.tripsplit

data class Transfer(val from: Person, val to: Person, val amount: Money)

fun settle(balances: Map<Person, Money>): List<Transfer> {
    val owes = balances
        .filterValues { it.satang < 0 }
        .map { (person, money) -> Pair(person, -money.satang) }
        .sortedByDescending { it.second }
        .toMutableList()
    val gets = balances
        .filterValues { it.satang > 0 }
        .map { (person, money) -> Pair(person, money.satang) }
        .sortedByDescending { it.second }
        .toMutableList()

    val result = mutableListOf<Transfer>()
    var i = 0
    var j = 0
    while (i < owes.size && j < gets.size) {
        val (debtor, debt) = owes[i]
        val (creditor, credit) = gets[j]
        val pay = minOf(debt, credit)
        result += Transfer(debtor, creditor, Money(pay))
        owes[i] = Pair(debtor, debt - pay)
        gets[j] = Pair(creditor, credit - pay)
        if (owes[i].second == 0L) {
            i++
        }
        if (gets[j].second == 0L) {
            j++
        }
    }
    return result
}
