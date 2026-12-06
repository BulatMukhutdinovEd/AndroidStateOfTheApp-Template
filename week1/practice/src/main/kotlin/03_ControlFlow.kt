// Run this file with the green arrow next to main().

import kotlin.random.Random

fun main() {
    diceGame()
    consoleButton()
    countPizzaSlices()
    fizzBuzz()
    wordsStartingWithL()
}

// Create a simple game where you win if throwing two dice results in the same number.
// Use if to print "You win :)" if the dice match or "You lose :(" otherwise.
// Hint: use the equality operator (==) to compare the dice results.
fun diceGame() {
    val firstResult = Random.nextInt(6)
    val secondResult = Random.nextInt(6)
    // TODO 6: write your code here
}

// Using a when expression, print the corresponding action for the button:
// A - Yes, B - No, X - Menu, Y - Nothing, any other button - There is no such button.
// The value of button is "A", but you can change it to try other buttons.
fun consoleButton() {
    val button = "A"
    // TODO 7: print the action for the button
}

// This code counts pizza slices until there's a whole pizza with 8 slices.
// Refactor it in two ways: with a while loop, and with a do-while loop.
fun countPizzaSlices() {
    var pizzaSlices = 0
    // TODO 8: start refactoring here
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    println("There's only $pizzaSlices slice/s of pizza :(")
    pizzaSlices++
    // End refactoring here
    println("There are $pizzaSlices slices of pizza. Hooray! We have a whole pizza! :D")
}

// Print the numbers from 1 to 100, replacing any number divisible by 3 with "fizz",
// any number divisible by 5 with "buzz", and any number divisible by both 3 and 5 with "fizzbuzz".
// Hint: use a for loop and a when expression; % gives the remainder, == checks that it is zero.
fun fizzBuzz() {
    // TODO 9: write your code here
}

// You have a list of words. Use for and if to print only the words that start with the letter l.
// Hint: use the .startsWith() function of String.
fun wordsStartingWithL() {
    val words = listOf("dog", "lemon", "milk", "lamp")
    // TODO 10: write your code here
}
