fun totalPaid(expenses: List<Expense>): Map<Person, Money> =
    expenses
        .groupBy { it.payer }
        .mapValues { (_, list) ->
            Money(list.sumOf { it.amount.satang })
        }

// TODO(step 4): the total that each person owes, from the shares of all expenses.
//  Look at: totalPaid().
fun totalOwed(expenses: List<Expense>): Map<Person, Money> = emptyMap()

// TODO(step 4): paid minus owed, for every person in people — also for one who paid nothing or owes nothing.
//  Done when: Main prints a balance for each person and "Sum of balances: ฿0.00".
fun balances(people: List<Person>, expenses: List<Expense>): Map<Person, Money> = emptyMap()
