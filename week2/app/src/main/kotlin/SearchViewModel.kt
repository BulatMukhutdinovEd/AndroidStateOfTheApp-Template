package com.stateoftheapp.shelf

import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchViewModel(savedState: SavedStateHandle) : ViewModel() {

    // The text of the search field; it survives the death of the process.
    private val _query = savedState.getMutableStateFlow(
        key = "query",
        initialValue = "",
    )
    val query: StateFlow<String> = _query.asStateFlow()

    // What the screen shows.
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Start)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // The ids of the books on the shelf, in memory for now.
    private val _shelf = MutableStateFlow(emptySet<String>())
    val shelf: StateFlow<Set<String>> = _shelf.asStateFlow()

    // The book saved last, for the snackbar; null: nothing to show.
    private val _savedBook = MutableStateFlow<Book?>(null)
    val savedBook: StateFlow<Book?> = _savedBook.asStateFlow()

    init {
        if (_query.value.isNotEmpty()) {
            search()
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    // TODO(step 9): Keep the Job of the search in a variable searchJob.
    //  Cancel it at the start of search() and in clear().
    //  Hint: launch { … } returns the Job of its coroutine; job.cancel() stops the coroutine.
    //  A variable that can hold no job yet: var …: Job? = null.
    //  Done when: tap tolkien, then the cross at once: the start screen stays.

    fun search() {
        val text = _query.value
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            // TODO(step 8): Set ServerError when the server responds with an error code:
            //  catch an HttpException too.
            //  Hint: a try can have several catch blocks, one for each type of exception.
            //  Done when: a search for the word error no longer closes the app.
            _uiState.value = try {
                // TODO(step 1): Ask Google Books for the books of the search, before FakeBookSource:
                //  read the response of searchAddress(text) with URL(…).readText(),
                //  then write it to Logcat with Log.d("Search", …).
                //  The books on the screen still come from FakeBookSource.
                //  Hint: URL(address).readText() sends a GET to the address and gives the whole response
                //  as one String.
                //  Done when: the project builds.

                // TODO(step 2): Read the response on a thread for the network, not on the main thread.
                //  Hint: withContext(Dispatchers.IO) { … } runs its block on a thread for the network
                //  and gives the value of its last line.
                //  Done when: Logcat no longer shows NetworkOnMainThreadException after a search.

                // TODO(step 6): Take the books from GoogleBooks.api.volumes(…): ask for 20 books,
                //  then make a Book of each Volume of its items with toBook().
                //  Keep only the books with a title.
                //  Remove the request of steps 1 and 2 with its Log.d, the call of FakeBookSource
                //  and the function searchAddress at the end of this file.
                //  Hint: filter { … } keeps the items for which its block is true.
                //  Done when: the search for tolkien shows real books of Google Books.
                val books = FakeBookSource.search(text)
                if (books.isEmpty()) {
                    SearchUiState.Empty(text)
                } else {
                    SearchUiState.Content(books)
                }
            } catch (e: IOException) {
                SearchUiState.NoConnection
            }
        }
    }

    fun clear() {
        _query.value = ""
        _uiState.value = SearchUiState.Start
    }

    fun save(book: Book) {
        _shelf.value = _shelf.value + book.id
        _savedBook.value = book
    }

    fun undo(book: Book) {
        _shelf.value = _shelf.value - book.id
    }

    fun savedBookShown() {
        _savedBook.value = null
    }
}

// The address of a search on Google Books: 20 books, and your key.
// Uri.encode makes the text safe for an address: "jane austen" becomes "jane%20austen".
fun searchAddress(text: String): String {
    val base = "https://www.googleapis.com/books/v1/volumes"
    val query = Uri.encode(text)
    val key = BuildConfig.BOOKS_API_KEY
    return "$base?q=$query&maxResults=20&key=$key"
}
