package com.stateoftheapp.shelf

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(),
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
        onSearch = { viewModel.search() },
        onClear = { viewModel.clear() },
        modifier = modifier,
        shelf = shelf,
        onSave = { viewModel.save(it) },
        snackbarHostState = snackbarHostState,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun SearchContent(
    query: String,
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    shelf: Set<String> = emptySet(),
    onSave: (Book) -> Unit = {},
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
                onSearch = onSearch,
                onClear = onClear,
                modifier = Modifier.padding(16.dp),
            )
            val onPick = { text: String ->
                onQueryChange(text)
                onSearch()
            }
            // TODO(step 8): Show NoConnectionMessage for NoConnection and ServerErrorMessage for ServerError,
            //  in place of SearchError. Both get onRetry, as SearchError does.
            //  Done when: airplane mode shows No connection, the search for error shows
            //  Google Books is not responding, and Try again searches again.
            when (state) {
                is SearchUiState.Start -> StartSuggestions(onPick)
                is SearchUiState.Loading -> LoadingList()
                is SearchUiState.Content -> BookList(state.books, shelf, onSave)
                is SearchUiState.Empty -> NothingFound(state.query, onClear, onPick)
                is SearchUiState.NoConnection -> SearchError(onRetry = onSearch)
                is SearchUiState.ServerError -> SearchError(onRetry = onSearch)
            }
        }
    }
}
