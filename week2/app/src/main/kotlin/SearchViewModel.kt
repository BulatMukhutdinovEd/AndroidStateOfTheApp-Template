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
    val query = MutableStateFlow("")

    // The books of the last search.
    val books = MutableStateFlow(emptyList<Book>())

    // TODO(step 2): only this ViewModel may change the query and the books:
    //  keep each MutableStateFlow private, and give the screen a read-only StateFlow of it.
    //  Hint: private val _x = MutableStateFlow(…) is the one you change;
    //  val x: StateFlow<…> = _x.asStateFlow() is the one the screen reads.
    //  Done when: the project builds, and Search and Clear work as before.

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
        query.value = text
    }

    fun search() {
        // TODO(step 4): Replace FakeBookSource.findNow(…) with
        //  FakeBookSource.search(…) and remove Thread.sleep.
        //  Hint: search(…) is a suspend function: call it in viewModelScope.launch { … }.
        //  Done when: Search shows the books after 1.5 seconds.
        books.value = FakeBookSource.findNow(query.value)
    }

    fun clear() {
        query.value = ""
        books.value = emptyList()
    }
}
