package com.stateoftheapp.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// The ViewModel of the Book screen. id: the id of the book that the screen shows.
class BookViewModel(private val id: String) : ViewModel() {

    private val _uiState = MutableStateFlow<BookUiState>(BookUiState.Loading)
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = BookUiState.Loading
            _uiState.value = try {
                val book = GoogleBooks.api.volume(id).toBook()
                BookUiState.Content(
                    book = book,
                    moreByAuthor = moreBy(book),
                )
            } catch (e: IOException) {
                BookUiState.NoConnection
            } catch (e: HttpException) {
                BookUiState.ServerError
            }
        }
    }

    // Other books of the same author.
    // The search inauthor:"…" finds books by the name of their author.
    private suspend fun moreBy(book: Book): List<Book> {
        if (book.author.isEmpty()) {
            return emptyList()
        }
        val response = GoogleBooks.api.volumes(
            query = "inauthor:\"${book.author}\"",
            limit = 12,
        )
        return response.items
            .map { it.toBook() }
            .filter { it.title.isNotEmpty() && it.id != book.id }
    }
}
