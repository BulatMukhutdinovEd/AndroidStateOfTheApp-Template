import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Run this file with the green arrow next to main().

suspend fun main() {
    val scope = CoroutineScope(Dispatchers.Default)
    println("1. Order")
    val coffeeJob = scope.launch {
        println("${brew()} is ready")
    }
    val toastJob = scope.launch {
        println("${toast()} is ready")
    }
    coffeeJob.join()
    toastJob.join()
}

// Waits 1 s like a coffee machine, then gives the coffee.
suspend fun brew(): String {
    delay(1000)
    return "coffee"
}

// Waits 0.5 s like a toaster, then gives the toast.
suspend fun toast(): String {
    delay(500)
    return "toast"
}
