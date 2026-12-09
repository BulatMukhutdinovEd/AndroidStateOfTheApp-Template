package com.stateoftheapp.tripsplit

sealed interface SplitRule {
    data object Equal : SplitRule
    data class Exact(val amounts: Map<Person, Money>) : SplitRule
    data class Percent(val percents: Map<Person, Int>) : SplitRule
}

fun describe(rule: SplitRule): String = when (rule) {
    SplitRule.Equal -> "split equally"
    is SplitRule.Exact -> "exact amounts for ${rule.amounts.size} people"
    is SplitRule.Percent -> "by percent, largest share ${rule.percents.values.max()}%"
}
