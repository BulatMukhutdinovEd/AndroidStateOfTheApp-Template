package com.stateoftheapp.tripsplit

fun totalPaid(expenses: List<Expense>): Map<Person, Money> =
    expenses
        .groupBy { it.payer }
        .mapValues { (_, list) ->
            Money(list.sumOf { it.amount.satang })
        }

fun totalOwed(expenses: List<Expense>): Map<Person, Money> =
    expenses
        .flatMap { it.shares }
        .groupBy { it.person }
        .mapValues { (_, list) ->
            Money(list.sumOf { it.amount.satang })
        }

fun balances(people: List<Person>, expenses: List<Expense>): Map<Person, Money> {
    val paid = totalPaid(expenses)
    val owed = totalOwed(expenses)
    return people.associateWith { person ->
        (paid[person] ?: Money.ZERO) - (owed[person] ?: Money.ZERO)
    }
}
