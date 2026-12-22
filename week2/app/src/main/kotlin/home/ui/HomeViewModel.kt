package com.stateoftheapp.shelf.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.core.network.NetworkMonitor
import com.stateoftheapp.shelf.core.ui.CopyInfo
import com.stateoftheapp.shelf.core.ui.CopyReason
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import retrofit2.HttpException

// The ViewModel of the Home screen: its 2 rows of books.
// bookRepository: the books of Google Books. networkMonitor: whether the phone has a network.
// Both come from AppContainer.
class HomeViewModel(
    private val bookRepository: BookRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // loads the rows at the start, and again each time the network goes or comes back
            networkMonitor.isOnline.collectLatest {
                loadRows()
            }
        }
    }

    // Try again of a row.
    fun load() {
        viewModelScope.launch {
            loadRows()
        }
    }

    private suspend fun loadRows() = coroutineScope {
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

    // One row: its books, or its copy when the request fails. A failure stays inside its row.
    private suspend fun loadRow(subject: String): RowState {
        return try {
            val books = bookRepository.search(
                query = "subject:$subject",
                limit = 12,
            )
            RowState.Books(books)
        } catch (e: IOException) {
            savedRow(subject, reason = CopyReason.NO_CONNECTION) ?: RowState.Failed
        } catch (e: HttpException) {
            savedRow(subject, reason = CopyReason.SERVER_ERROR) ?: RowState.Failed
        }
    }

    // The row from its copy on the phone; null: there is no copy.
    // reason: why the request failed, for the banner; null: it did not fail.
    private suspend fun savedRow(subject: String, reason: CopyReason? = null): RowState? {
        val copy = bookRepository.searchCopy("subject:$subject") ?: return null
        return RowState.Books(
            books = copy.books,
            copyInfo = reason?.let { CopyInfo(savedAt = copy.savedAt, reason = it) },
        )
    }
}
