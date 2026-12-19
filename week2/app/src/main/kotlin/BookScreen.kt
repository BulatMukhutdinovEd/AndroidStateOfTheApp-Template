package com.stateoftheapp.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

// The screen of one book. id: the id of the book.
// onBack: a tap on the arrow. onBook: a tap on a book of More by, with the id of this book.
@Composable
fun BookScreen(
    id: String,
    onBack: () -> Unit,
    onBook: (String) -> Unit,
    modifier: Modifier = Modifier,
    // BookViewModel needs the id, so we say how to make it:
    // Android calls the code of initializer when it needs a new BookViewModel.
    viewModel: BookViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                BookViewModel(id)
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BookContent(
        state = state,
        onBack = onBack,
        onBook = onBook,
        onRetry = { viewModel.load() },
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun BookContent(
    state: BookUiState,
    onBack: () -> Unit,
    onBook: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            // its own background: during the Back gesture the screen under this one shows around it
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        BackButton(onBack)
        when (state) {
            is BookUiState.Loading -> BookSkeleton()
            is BookUiState.Content -> {
                BookHero(state.book)
                About(state.book)
                MoreBy(state.book.author, state.moreByAuthor, onBook)
            }
            is BookUiState.NoConnection -> NoConnectionMessage(onRetry)
            is BookUiState.ServerError -> ServerErrorMessage(onRetry)
        }
    }
}
