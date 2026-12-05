enum class Category { FOOD, TRANSPORT, LODGING, OTHER }

data class Share(val person: Person, val amount: Money)

data class Expense(
    val title: String,
    val payer: Person,
    val amount: Money,
    val shares: List<Share>,
    val note: String? = null,
    val category: Category = Category.OTHER,
) {
    // TODO(step 2): the note, or "-" when there is no note.
    //  Look at: Person.contact().
    //  Done when: Main prints a dash for a missing note.
    fun noteOrDash(): String = ""
}

fun icon(category: Category): String = when (category) {
    Category.FOOD -> "food"
    Category.TRANSPORT -> "bus"
    Category.LODGING -> "bed"
    Category.OTHER -> "dot"
}

fun List<Expense>.byPayer(payer: Person): List<Expense> =
    filter { it.payer == payer }

fun List<Expense>.titles(prefix: String = "- "): List<String> =
    map { prefix + it.title }

// TODO(step 5): the n largest expenses, the biggest first. n is 3 by default.
//  Look at: byPayer() and titles().
//  Done when: Main prints the 3 largest expenses, then the 2 largest.
fun List<Expense>.largest(n: Int = 3): List<Expense> = emptyList()
