import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

// Run this file with the green arrow next to main().

// debounce is still a preview in Kotlin: @OptIn allows it.
@OptIn(FlowPreview::class)
suspend fun main() {
    // TODO 1: For each text of typing() that has 3 letters or more,
    //  print a line like Search for hob.
    //  Hint: filter { … } keeps the values for which its block is true;
    //  map { … } makes a new value from each value.
    //  Done when: the output has 6 lines, and the 1st line is Search for hob.

    // TODO 2: Search only when the reader stops typing: wait for 300 ms with no new text,
    //  then skip a text that is the same as the text before it.
    //  Hint: debounce(…) lets a value pass only after a pause of this many milliseconds;
    //  distinctUntilChanged() skips a value that is equal to the value before it.
    //  Done when: the output has 2 lines: Search for hob, then Search for hobbit.
    typing().collect { text ->
        println(text)
    }
}

// A reader types hobbit: the text of the field after each key.
// The reader stops 2 times for 0.5 s, and one time types a wrong letter and deletes it.
fun typing(): Flow<String> = flow {
    emit("h")
    delay(100)
    emit("ho")
    delay(100)
    emit("hob")
    delay(500)
    emit("hobx")
    delay(100)
    emit("hob")
    delay(500)
    emit("hobb")
    delay(100)
    emit("hobbi")
    delay(100)
    emit("hobbit")
}
