package com.stateoftheapp.shelf.book.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.shelf.AppContainer
import com.stateoftheapp.shelf.appContainer
import com.stateoftheapp.shelf.core.ui.BookCopyBanner
import com.stateoftheapp.shelf.core.ui.CopyReason
import com.stateoftheapp.shelf.core.ui.NoConnectionMessage
import com.stateoftheapp.shelf.core.ui.ServerErrorMessage
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.ui.RemovedBookMessage
import com.stateoftheapp.shelf.shelf.ui.StatusGroup

// The screen of one book. id: the id of the book.
// onBack: a tap on the arrow. onBook: a tap on a book of More by, with the id of this book.
@Composable
fun BookScreen(
    id: String,
    onBack: () -> Unit,
    onBook: (String) -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    // BookViewModel needs the id and 3 objects of the container, so we say how to make it:
    // Android calls the code of initializer when it needs a new BookViewModel.
    viewModel: BookViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                BookViewModel(
                    id = id,
                    shelfRepository = container.shelfRepository,
                    bookRepository = container.bookRepository,
                    networkMonitor = container.networkMonitor,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val removedBook by viewModel.removedBook.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    RemovedBookMessage(
        book = removedBook,
        snackbarHostState = snackbarHostState,
        onUndo = { viewModel.undoRemove(it) },
        onShown = { viewModel.removedBookShown() },
    )

    BookContent(
        state = state,
        onBack = onBack,
        onBook = onBook,
        onRetry = { viewModel.load() },
        modifier = modifier,
        onStatus = { viewModel.setStatus(it) },
        onRemove = { viewModel.remove() },
        snackbarHostState = snackbarHostState,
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
    onStatus: (ReadingStatus) -> Unit = {},
    onRemove: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    // Scaffold has its own background:
    // during the Back gesture the screen under this one shows around it
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BackButton(onBack)
                // only a book of the shelf has the button that removes it
                if (state is BookUiState.Content && state.status != null) {
                    RemoveButton(state.book.title, onRemove)
                }
            }
            if (state is BookUiState.Content && state.reason != null) {
                BookCopyBanner(
                    reason = state.reason,
                    onRetry = onRetry,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            when (state) {
                is BookUiState.Loading -> BookSkeleton()
                is BookUiState.Content -> {
                    BookHero(state.book)
                    StatusGroup(state.status, onStatus)
                    About(state.book, state.savedAt)
                    MoreBy(state.book.author, state.moreByAuthor, onBook)
                    if (state.reason == CopyReason.NO_CONNECTION && state.moreByAuthor.isEmpty()) {
                        MoreByOffline(state.book.author)
                    }
                }
                is BookUiState.NoConnection -> NoConnectionMessage(onRetry)
                is BookUiState.ServerError -> ServerErrorMessage(onRetry)
            }
        }
    }
}
