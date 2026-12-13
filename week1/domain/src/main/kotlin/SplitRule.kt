package com.stateoftheapp.tripsplit

sealed interface SplitRule {
    data object Equal : SplitRule
    data class Exact(val amounts: Map<Person, Money>) : SplitRule

    // TODO(lecture 4): add Percent, with a map from each person to a percentage (Int).
    //  Look at: Exact.
}

fun describe(rule: SplitRule): String = when (rule) {
    SplitRule.Equal -> "split equally"
    is SplitRule.Exact -> "exact amounts for ${rule.amounts.size} people"
    // TODO(lecture 4): Percent gives "by percent, largest share 50%"
    //  — the largest percentage in the map.
    //  Done when: Main prints one line per rule, three lines in total.
}
