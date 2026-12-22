package com.stateoftheapp.shelf.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.BookRepository
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// The ViewModel of the Home screen: its 2 rows of books.
// bookRepository: the books of Google Books, from AppContainer.
class HomeViewModel(private val bookRepository: BookRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            // the copies come first: they are on the phone
            _uiState.value = HomeUiState(
                fantasy = savedRow("fantasy") ?: RowState.Loading,
                scienceFiction = savedRow("science_fiction") ?: RowState.Loading,
            )
            val fantasy = async { loadRow("fantasy") }
            val scienceFiction = async { loadRow("science_fiction") }
            _uiState.value = HomeUiState(
                fantasy = fantasy.await(),
                scienceFiction = scienceFiction.await(),
            )
        }
    }

    // One row: its books, or its copy when the request fails. A failure stays inside its row.
    private suspend fun loadRow(subject: String): RowState {
        return try {
            val books = bookRepository.search(
                query = "subject:$subject",
                limit = 12,
            )
            RowState.Books(books)
        } catch (e: IOException) {
            savedRow(subject) ?: RowState.Failed
        } catch (e: HttpException) {
            savedRow(subject) ?: RowState.Failed
        }
    }

    // The row from its copy on the phone; null: there is no copy.
    private suspend fun savedRow(subject: String): RowState? {
        val copy = bookRepository.searchCopy("subject:$subject")
        return if (copy == null) {
            null
        } else {
            RowState.Books(copy.books)
        }
    }
}
