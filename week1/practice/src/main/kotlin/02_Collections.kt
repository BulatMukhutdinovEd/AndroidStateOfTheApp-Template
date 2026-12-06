// Run this file with the green arrow next to main().

fun main() {
    totalCount()
    menuCheck()
    spellNumber()
}

// You have a list of "green" numbers and a list of "red" numbers.
// Complete the code to print how many numbers there are in total.
fun totalCount() {
    val greenNumbers = listOf(1, 4, 23)
    val redNumbers = listOf(17, 2)
    // TODO 3: write your code here
}

// A café has a set of drinks on its menu, and a customer asks for one.
// Complete the program to check whether the drink that a customer asks for is on the menu
// (isOnMenu must be a Boolean value).
// Hint: check the drink in upper case, with the .uppercase() function.
fun menuCheck() {
    val MENU = setOf("TEA", "COFFEE", "JUICE")
    val requested = "coffee"
    val isOnMenu = false // TODO 4: replace false with the check
    println("Is $requested on the menu: $isOnMenu")
}

// Make a map from the numbers 1 to 3 to the same numbers in words.
// Use this map to print the given number in words.
fun spellNumber() {
    // TODO 5: replace the empty map
    val number2word: Map<Int, String> = emptyMap()
    val n = 2
    println("$n is spelled as '${number2word[n]}'")
}
