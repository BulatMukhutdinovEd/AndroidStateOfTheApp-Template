package com.stateoftheapp.tripsplit

fun totalPaid(expenses: List<Expense>): Map<Person, Money> =
    expenses
        .groupBy { it.payer }
        .mapValues { (_, list) ->
            Money(list.sumOf { it.amount.satang })
        }

// TODO(step 3): the total that each person owes,
//  from the shares of all expenses.
//  Look at: totalPaid().
//  Hint: list.flatMap { … } makes one list
//  from the lists of all the items.
fun totalOwed(expenses: List<Expense>): Map<Person, Money> = emptyMap()

// TODO(step 3): paid minus owed, for every person in people,
//  also for one who paid nothing or owes nothing.
//  Hint: list.associateWith { … } makes a map with
//  the items of the list as keys;
//  map[key] ?: default gives default for a missing key.
//  Done when: BalancesTest is green,
//  and the phone shows the payments.
fun balances(people: List<Person>, expenses: List<Expense>): Map<Person, Money> = emptyMap()
