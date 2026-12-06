// Run this file with the green arrow next to main().

import kotlin.math.PI

fun main() {
    areaOfCircle()
    printIntervals()
    printUrls()
    sayHello()
}

// Write a function called circleArea that takes the radius of a circle in integer format as a parameter
// and returns the area of that circle.
// The area of a circle: π × r², where r is the radius. In Kotlin, π is PI.
// TODO 11: write circleArea here, then uncomment the line in areaOfCircle

fun areaOfCircle() {
    // println(circleArea(2))
}

// Rewrite your circleArea function as a single-expression function.
// TODO 12: rewrite circleArea above

// intervalInSeconds translates a time interval given in hours, minutes, and seconds into seconds.
// In most cases, you need to pass only one or two parameters while the rest are equal to 0.
// Improve the function and the code that calls it with default parameter values and named arguments.
fun intervalInSeconds(hours: Int, minutes: Int, seconds: Int) =
    ((hours * 60) + minutes) * 60 + seconds

fun printIntervals() {
    // TODO 13: default values of 0 in intervalInSeconds,
    // named arguments in these calls where possible
    println(intervalInSeconds(1, 20, 15))
    println(intervalInSeconds(0, 1, 25))
    println(intervalInSeconds(2, 0, 0))
    println(intervalInSeconds(0, 10, 0))
    println(intervalInSeconds(1, 0, 1))
}

// You have a list of actions supported by a web service, a common prefix for all requests, and an ID of a resource.
// To request the action title over the resource with ID 5, you need the URL https://example.com/book-info/5/title.
// Use a lambda expression to create a list of URLs from the list of actions.
fun buildUrls(actions: List<String>, prefix: String, id: Int): List<String> {
    return emptyList() // TODO 14: build the URLs with a lambda expression
}

fun printUrls() {
    val actions = listOf("title", "year", "author")
    val urls = buildUrls(actions, "https://example.com/book-info", 5)
    println(urls)
}

// Write a function that takes an Int value and an action (a function with type () -> Unit),
// and repeats the action the given number of times. Then use this function to print "Hello" 5 times.
fun repeatN(n: Int, action: () -> Unit) {
    // TODO 15: repeat the action n times
}

fun sayHello() {
    // TODO 15: use repeatN to print "Hello" 5 times
}
