package com.stateoftheapp.shelf.shelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.shelf.AppContainer
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.appContainer
import com.stateoftheapp.shelf.book.ui.BookCover
import com.stateoftheapp.shelf.core.ui.BooksIcon
import com.stateoftheapp.shelf.core.ui.CookieShape
import com.stateoftheapp.shelf.core.ui.groupShape
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.SortOrder
import com.stateoftheapp.shelf.shelf.data.toBook

// The Shelf screen: the books that the reader saved.
// onBook: a tap on a book, with its id. onSearch: a tap on the button Search books.
@Composable
fun ShelfScreen(
    modifier: Modifier = Modifier,
    onBook: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    container: AppContainer = appContainer(),
    // ShelfViewModel needs 2 repositories, so we say how to make it:
    // with the repositories from the container of the app.
    viewModel: ShelfViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ShelfViewModel(
                    shelfRepository = container.shelfRepository,
                    settingsRepository = container.settingsRepository,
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

    ShelfContent(
        state = state,
        onBook = onBook,
        onSortOrder = { viewModel.setSortOrder(it) },
        onFilter = { viewModel.setFilter(it) },
        onStatus = { book, status -> viewModel.setStatus(book, status) },
        onRemove = { viewModel.remove(it) },
        onSearch = onSearch,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun ShelfContent(
    state: ShelfUiState,
    onBook: (String) -> Unit,
    onSortOrder: (SortOrder) -> Unit,
    onFilter: (ReadingStatus?) -> Unit,
    onStatus: (ShelfBook, ReadingStatus) -> Unit,
    onRemove: (ShelfBook) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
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
                .fillMaxSize(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.shelf_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                // an empty shelf has nothing to sort
                if (!state.shelfIsEmpty) {
                    SortButton(state.sortOrder, onSortOrder)
                }
            }
            if (state.shelfIsEmpty) {
                EmptyShelf(onSearch)
            } else {
                StatusFilter(state.filter, onFilter)
                val books = state.books
                if (books.isEmpty() && state.filter != null) {
                    FilterEmpty(
                        filter = state.filter,
                        onShowAll = { onFilter(null) },
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        itemsIndexed(books, key = { _, book -> book.id }) { index, book ->
                            ShelfRow(
                                book = book,
                                onClick = { onBook(book.id) },
                                onStatus = { status -> onStatus(book, status) },
                                onRemove = { onRemove(book) },
                                modifier = Modifier
                                    .animateItem()
                                    .clip(groupShape(index, books.size)),
                            )
                        }
                    }
                }
            }
        }
    }
}

// One book of the shelf: its cover, title, author and status, and the button of its menu.
@Composable
private fun ShelfRow(
    book: ShelfBook,
    onClick: () -> Unit,
    onStatus: (ReadingStatus) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BookCover(book.toBook(), Modifier.size(width = 52.dp, height = 76.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (book.author.isNotEmpty()) {
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusLabel(book.status)
        }
        // the menu opens at its button, so they stand in one Box
        Box {
            var menuOpen by remember { mutableStateOf(false) }
            IconButton(onClick = { menuOpen = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.more_for, book.title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BookMenu(
                expanded = menuOpen,
                status = book.status,
                onStatus = onStatus,
                onRemove = onRemove,
                onDismiss = { menuOpen = false },
            )
        }
    }
}

// No books on the shelf: what the screen is for, and the way to the 1st book.
@Composable
private fun EmptyShelf(onSearch: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CookieShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = BooksIcon,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.shelf_empty),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.shelf_empty_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onSearch, modifier = Modifier.height(56.dp)) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.search_books))
        }
    }
}
