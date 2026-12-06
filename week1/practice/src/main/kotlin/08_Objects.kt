// Run this file with the green arrow next to main().

fun main() {
    skateboardDemo()
    registerDemo()
}

// Create an object FlyingSkateboard that implements the Vehicle interface:
// name is "Flying Skateboard", move() returns "Glides through the air with a hover engine",
// and a function fly() returns "Woooooooo"
interface Vehicle {
    val name: String
    fun move(): String
}

// TODO 27: declare the object FlyingSkateboard here,
// then uncomment the code in skateboardDemo

fun skateboardDemo() {
    // println("${FlyingSkateboard.name}: ${FlyingSkateboard.move()}")
    // println("${FlyingSkateboard.name}: ${FlyingSkateboard.fly()}")
}

// You are building a registration module. Keep the email check with the Account class,
// but do not create an Account if the email is not valid.
// An email is valid if it contains both @ and .
data class Account(val name: String, val email: String) {
    // TODO 28: a companion object with isValidEmail(email: String): Boolean,
    // then uncomment the code in register
}

fun register(name: String, email: String) {
    // if (Account.isValidEmail(email)) {
    //     val account = Account(name, email)
    //     println("Registered: ${account.name}, ${account.email}")
    // } else {
    //     println("Error: '$email' is not valid")
    // }
}

fun registerDemo() {
    register("Alice", "alice@example.com")
    register("Bob", "bob2example-com")
}
