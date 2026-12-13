import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Run this file with the green arrow next to main().

suspend fun main() {
    val scope = CoroutineScope(Dispatchers.Default)
    println("1. Order")
    // TODO 1: Make the coffee and the toast at the same time:
    //  brew() in one coroutine and toast() in another one.
    //  Then wait until both coroutines end.
    //  Hint: scope.launch { … } gives a Job; job.join() waits.
    //  Done when: the output shows 1. Order, then toast is ready, then coffee is ready.
    println("${brew()} is ready")
    println("${toast()} is ready")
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
