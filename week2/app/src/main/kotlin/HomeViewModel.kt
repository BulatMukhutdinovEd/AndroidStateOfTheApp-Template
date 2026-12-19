package com.stateoftheapp.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// TODO(step 11): Give HomeViewModel its books through BookRepository.
//  HomeViewModel gets a private property bookRepository: BookRepository in its constructor.
//  In loadRow, replace GoogleBooks.api.volumes(…), map and filter with bookRepository.search(…).
//  In HomeScreen.kt, add the parameter container and a factory
//  that makes HomeViewModel with the bookRepository of the container.
//  Look at: ShelfViewModel and ShelfScreen.
//  Done when: Home shows its 2 rows of books as before.
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = HomeUiState()
            val fantasy = async { loadRow("fantasy") }
            val scienceFiction = async { loadRow("science_fiction") }
            _uiState.value = HomeUiState(
                fantasy = fantasy.await(),
                scienceFiction = scienceFiction.await(),
            )
        }
    }

    // One row: its books, or Failed. A failure stays inside its row.
    private suspend fun loadRow(subject: String): RowState {
        return try {
            val response = GoogleBooks.api.volumes(
                query = "subject:$subject",
                limit = 12,
            )
            val books = response.items
                .map { it.toBook() }
                .filter { it.title.isNotEmpty() }
            RowState.Books(books)
        } catch (e: IOException) {
            RowState.Failed
        } catch (e: HttpException) {
            RowState.Failed
        }
    }
}
