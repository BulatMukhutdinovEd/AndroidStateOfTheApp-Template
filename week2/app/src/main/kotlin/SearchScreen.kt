package com.stateoftheapp.shelf

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    // TODO(step 1): take the query and the books from the SearchViewModel in place
    //  of these 2 states, and send it the events: a new text, Search and Clear.
    //  Hint: a parameter viewModel: SearchViewModel = viewModel() gets the ViewModel of the screen;
    //  val … by flow.collectAsStateWithLifecycle() reads a flow.
    //  Done when: search tolkien, turn the phone: the books stay.
    var query by remember { mutableStateOf("") }
    var books by remember { mutableStateOf(emptyList<Book>()) }

    // TODO(step 6): Read shelf and savedBook from the ViewModel.
    //  Pass to SearchContent: shelf, a SnackbarHostState, and onSave that calls viewModel.save.
    //  When savedBook is not null, show a snackbar "… is on your shelf" with Undo.
    //  A tap on Undo calls viewModel.undo.
    //  After the snackbar, call viewModel.savedBookShown().
    //  Look at: SnackbarSample at the end of this file.
    //  Hint: the texts: R.string.book_on_shelf, R.string.undo.
    //  Done when: + marks the book, Undo takes the mark away.

    SearchContent(
        query = query,
        books = books,
        onQueryChange = { query = it },
        onSearch = { books = FakeBookSource.findNow(query) },
        onClear = {
            query = ""
            books = emptyList()
        },
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun SearchContent(
    query: String,
    books: List<Book>,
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
            // TODO(step 5): a state in place of the books: for each state its composable,
            //  StartSuggestions, LoadingList, BookList, NothingFound or SearchError.
            //  Hint: when (state) { is SearchUiState.Content -> … }
            //  Done when: each state shows; error gives SearchError.
            if (books.isEmpty()) {
                StartSuggestions(
                    onPick = { text ->
                        onQueryChange(text)
                        onSearch()
                    },
                )
            } else {
                BookList(books, shelf, onSave)
            }
        }
    }
}

// A sample for TODO(step 6), not used in the app:
// a snackbar for a message that is null when there is nothing to show.
@Composable
fun SnackbarSample() {
    // One host for the snackbars of a screen, kept between drawings.
    val snackbarHostState = remember { SnackbarHostState() }
    var error by remember { mutableStateOf<String?>(null) }

    // A copy in a val: the check for null does not work on a property with by.
    val text = error
    if (text != null) {
        // stringResource works here, but not inside LaunchedEffect.
        val tryAgain = stringResource(R.string.try_again)
        LaunchedEffect(text) {
            val result = snackbarHostState.showSnackbar(
                message = text,
                actionLabel = tryAgain,
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) {
                // a tap on Try again
            }
            error = null
        }
    }

    val failed = stringResource(R.string.search_failed)
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Button(
            onClick = { error = failed },
            modifier = Modifier.padding(innerPadding),
        ) {
            Text(stringResource(R.string.try_title))
        }
    }
}
