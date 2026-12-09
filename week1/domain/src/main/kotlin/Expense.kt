package com.stateoftheapp.tripsplit

enum class Category { FOOD, TRANSPORT, LODGING, OTHER }

data class Share(val person: Person, val amount: Money)

data class Expense(
    val title: String,
    val payer: Person,
    val amount: Money,
    val shares: List<Share>,
    val note: String? = null,
    val category: Category = Category.OTHER,
    val day: Int = 1,
    val id: Int = 0,
) {
    fun noteOrDash(): String = note ?: "-"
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

fun List<Expense>.largest(n: Int = 3): List<Expense> =
    sortedByDescending { it.amount.satang }.take(n)
