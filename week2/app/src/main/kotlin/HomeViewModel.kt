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

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    // TODO(step 10): Load the 2 rows from Google Books at the same time.
    //  In loadRow, take 12 books from GoogleBooks.api.volumes(…) in place of FakeBookSource,
    //  with query = "subject:$subject", and only the books with a title, like the search.
    //  Add a catch of HttpException that also returns RowState.Failed.
    //  In load, call each loadRow(…) in an async of its own, then set both rows at once.
    //  Hint: async { … } starts a coroutine that returns a value; await() waits for that value.
    //  Done when: both rows come together, with their covers.
    fun load() {
        viewModelScope.launch {
            _uiState.value = HomeUiState()
            val fantasy = loadRow("fantasy")
            _uiState.value = _uiState.value.copy(fantasy = fantasy)
            val scienceFiction = loadRow("science_fiction")
            _uiState.value = _uiState.value.copy(scienceFiction = scienceFiction)
        }
    }

    // One row: its books, or Failed. A failure stays inside its row.
    private suspend fun loadRow(subject: String): RowState {
        return try {
            RowState.Books(FakeBookSource.subject(subject))
        } catch (e: IOException) {
            RowState.Failed
        }
    }
}
