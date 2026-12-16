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
            // TODO 2: Make the coffee and the toast at the same time: brew() in one async
            //  and toast() in another one. Then print the breakfast from their 2 results.
            //  Hint: val x = async { … } starts a coroutine that returns a value;
            //  x.await() waits for it.
            //  Done when: the last line of the output shows about 1 s, not about 1.5 s.
            val coffee = brew()
            val toast = toast()
            println("2. Breakfast: $coffee and $toast")
        }
        println("3. It took ${millis / 1000.0} s")
    }
    job.join()
}
