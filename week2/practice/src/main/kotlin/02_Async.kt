import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

// Run this file with the green arrow next to main().
// brew() and toast() are in 01_Coroutines.kt: brew() waits 1 s, toast() 0.5 s.

suspend fun main() {
    val scope = CoroutineScope(Dispatchers.Default)
    val job = scope.launch {
        println("1. Order")
        // The time of the code in its braces, in milliseconds.
        val millis = measureTimeMillis {
            val coffee = async { brew() }
            val toast = async { toast() }
            println("2. Breakfast: ${coffee.await()} and ${toast.await()}")
        }
        println("3. It took ${millis / 1000.0} s")
    }
    job.join()
}
