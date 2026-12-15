package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// TODO(step 7): keep the query in a SavedStateHandle, so that it survives the end of the process;
//  a ViewModel made with a query searches again at once.
//  Hint: class …(savedState: SavedStateHandle) : ViewModel() gets it from viewModel();
//  savedState.getMutableStateFlow(key = …, initialValue = …) is a MutableStateFlow it keeps;
//  init { … } runs when the ViewModel is made; put it under the states that it uses.
//  Done when: with Don't keep activities on, Home,
//  then Shelf again: the query and its books are back.
class SearchViewModel : ViewModel() {

    // The text of the search field.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // The books of the last search.
    private val _books = MutableStateFlow(emptyList<Book>())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    // TODO(step 5): Replace _books and books with _uiState
    //  and uiState of type SearchUiState, Start at first.
    //  search() sets Loading, then Content, Empty or Error.
    //  clear() sets Start.
    //  Hint: MutableStateFlow<SearchUiState>(…) takes each state;
    //  with no <SearchUiState>, it takes only Start.
    //  try { … } catch (e: IOException) { … } catches the error of FakeBookSource.search.

    // TODO(step 6): Add 2 states, like uiState above:
    //  shelf: StateFlow<Set<String>> with the ids of the books on the shelf, empty at first.
    //  savedBook: StateFlow<Book?> with the book saved last, for the snackbar; null at first.
    //  Add 3 functions:
    //  save(book) adds book.id to the shelf and sets savedBook.
    //  undo(book) takes book.id away from the shelf.
    //  savedBookShown() sets savedBook back to null.
    //  Hint: a Set works with + and -: ids + id, ids - id.

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun search() {
        // TODO(step 4): Replace FakeBookSource.findNow(…) with
        //  FakeBookSource.search(…) and remove Thread.sleep.
        //  Hint: search(…) is a suspend function: call it in viewModelScope.launch { … }.
        //  Done when: Search shows the books after 1.5 seconds.

        // Waits 10 s on the main thread, like a slow response
        // from the network. Your TODO of step 4 deletes this line.
        Thread.sleep(10_000)
        _books.value = FakeBookSource.findNow(_query.value)
    }

    fun clear() {
        _query.value = ""
        _books.value = emptyList()
    }
}
