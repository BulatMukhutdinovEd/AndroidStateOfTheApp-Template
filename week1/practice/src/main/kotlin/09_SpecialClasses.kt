// Run this file with the green arrow next to main().

fun main() {
    deliveryDemo()
    coffeeDemo()
    healthDemo()
}

// You manage a delivery service and need a way to track the status of packages.
// Create a sealed class DeliveryStatus with the data classes Pending, InTransit, Delivered
// and Canceled inside it.
// TODO 29: declare the sealed class DeliveryStatus here,
// then uncomment printDeliveryStatus and the code in deliveryDemo

// fun printDeliveryStatus(status: DeliveryStatus) {
//     val text = when (status) {
//         is DeliveryStatus.Pending -> "pending pickup from ${status.sender}"
//         is DeliveryStatus.InTransit -> "in transit, expected on ${status.date}"
//         is DeliveryStatus.Delivered -> "delivered to ${status.customer}"
//         is DeliveryStatus.Canceled -> "canceled: ${status.reason}"
//     }
//     println("The package is $text.")
// }

fun deliveryDemo() {
    // printDeliveryStatus(DeliveryStatus.Pending("Alice"))
    // printDeliveryStatus(DeliveryStatus.InTransit("2026-12-20"))
    // printDeliveryStatus(DeliveryStatus.Delivered("Bob"))
    // printDeliveryStatus(DeliveryStatus.Canceled("Address not found"))
}

// A coffee shop sells three sizes of coffee: small for 60 baht, medium for 75, large for 90.
// Declare the enum class CoffeeSize with the property price.
// TODO 30: declare the enum class CoffeeSize with the property price,
// then uncomment the code in coffeeDemo

fun coffeeDemo() {
    // println("A medium coffee costs ${CoffeeSize.MEDIUM.price} baht")
    // println("A large coffee costs ${CoffeeSize.LARGE.price} baht")
}

// Two health checks of a cloud system are slow. Make isAppServerHealthy and isDatabaseHealthy lazy,
// so that each check runs only when its value is needed.
fun checkAppServer(): Boolean {
    println("Performing application server health check...")
    return true
}

fun checkDatabase(): Boolean {
    println("Performing database health check...")
    return false
}

fun healthDemo() {
    // TODO 31: make these two values lazy
    val isAppServerHealthy = checkAppServer()
    val isDatabaseHealthy = checkDatabase()
    if (isAppServerHealthy || isDatabaseHealthy) println("The system is online")
}
