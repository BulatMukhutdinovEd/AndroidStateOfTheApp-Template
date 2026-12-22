package com.stateoftheapp.shelf.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.shelf.AppContainer
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.appContainer
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.core.ui.CopyBanner
import com.stateoftheapp.shelf.core.ui.NoConnectionMessage
import com.stateoftheapp.shelf.core.ui.ServerErrorMessage
import com.stateoftheapp.shelf.core.ui.ShelfCard

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    onBook: (String) -> Unit = {},
    onShelf: () -> Unit = {},
    container: AppContainer = appContainer(),
    // SearchViewModel gets savedState as before,
    // and the repositories and the network monitor from the container of the app.
    viewModel: SearchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SearchViewModel(
                    savedState = createSavedStateHandle(),
                    shelfRepository = container.shelfRepository,
                    bookRepository = container.bookRepository,
                    networkMonitor = container.networkMonitor,
                )
            }
        },
    ),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shelf by viewModel.shelf.collectAsStateWithLifecycle()
    val savedBook by viewModel.savedBook.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val book = savedBook
    if (book != null) {
        val message = stringResource(R.string.book_on_shelf, book.title)
        val undo = stringResource(R.string.undo)
        LaunchedEffect(book) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undo,
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undo(book)
            }
            viewModel.savedBookShown()
        }
    }

    SearchContent(
        query = query,
        state = state,
        onQueryChange = { viewModel.onQueryChange(it) },
        onClear = { viewModel.clear() },
        onRetry = { viewModel.tryAgain() },
        modifier = modifier,
        shelf = shelf,
        onSave = { viewModel.save(it) },
        onBook = onBook,
        onShelf = onShelf,
        snackbarHostState = snackbarHostState,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun SearchContent(
    query: String,
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    shelf: Set<String> = emptySet(),
    onSave: (Book) -> Unit = {},
    onBook: (String) -> Unit = {},
    onShelf: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onClear = onClear,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 6.dp),
            )
            if (state is SearchUiState.Content && state.copyInfo != null) {
                CopyBanner(info = state.copyInfo, onRetry = onRetry)
            }
            // a thin bar under the field: a request runs, and the books stay on the screen
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(10.dp)
            ) {
                if (state is SearchUiState.Content && state.updating) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
            when (state) {
                is SearchUiState.Start -> StartSuggestions(onPick = onQueryChange)
                is SearchUiState.Loading -> LoadingList()
                is SearchUiState.Content -> BookList(state.books, shelf, onSave, onBook)
                is SearchUiState.Empty -> NothingFound(state.query, onClear, onPick = onQueryChange)
                is SearchUiState.NoConnection -> NoConnectionMessage(onRetry) {
                    // the shelf is on the phone, so it still works
                    if (shelf.isNotEmpty()) {
                        Spacer(Modifier.height(24.dp))
                        ShelfCard(count = shelf.size, onClick = onShelf)
                    }
                }
                is SearchUiState.ServerError -> ServerErrorMessage(onRetry)
            }
        }
    }
}
