package com.stateoftheapp.shelf.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.ui.BookCover
import com.stateoftheapp.shelf.core.ui.CookieShape
import com.stateoftheapp.shelf.core.ui.Message
import com.stateoftheapp.shelf.core.ui.RetryButton
import com.stateoftheapp.shelf.core.ui.groupShape

// The ready parts of the Search screen. They only show what they get and pass their events up.

private val suggestions = listOf("tolkien", "jane austen", "space")

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.search_label)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            // the books come as the reader types, so the Search key only hides the keyboard
            onSearch = { keyboard?.hide() },
        ),
    )
}

@Composable
fun StartSuggestions(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.try_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(12.dp))
        Suggestions(onPick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Suggestions(onPick: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (text in suggestions) {
            SuggestionChip(
                onClick = { onPick(text) },
                label = { Text(text, fontWeight = FontWeight.Bold) },
                shape = RoundedCornerShape(16.dp),
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                border = null,
                modifier = Modifier.height(48.dp),
            )
        }
    }
}

@Composable
private fun ResultsHeader(count: Int?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = stringResource(R.string.books),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.semantics { heading() },
        )
        if (count != null) {
            Text(
                text = pluralStringResource(R.plurals.books_found, count, count),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun BookList(
    books: List<Book>,
    shelf: Set<String>,
    onSave: (Book) -> Unit,
    onBook: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        item {
            ResultsHeader(books.size)
        }
        itemsIndexed(books, key = { _, book -> book.id }) { index, book ->
            BookRow(
                book = book,
                saved = book.id in shelf,
                onSave = { onSave(book) },
                onClick = { onBook(book.id) },
                shape = groupShape(index, books.size),
            )
        }
    }
}

@Composable
fun BookRow(
    book: Book,
    saved: Boolean,
    onSave: () -> Unit,
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, top = 10.dp, end = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BookCover(book, Modifier.size(width = 52.dp, height = 76.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(book.author.ifEmpty { null }, book.year).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (saved) {
            SavedMark(book)
        } else {
            FilledTonalIconButton(
                onClick = onSave,
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_to_shelf, book.title))
            }
        }
    }
}

// The mark of a book on the shelf: a bookmark on the cookie shape of the design.
@Composable
private fun SavedMark(book: Book) {
    val words = stringResource(R.string.on_your_shelf, book.title)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CookieShape)
            .background(MaterialTheme.colorScheme.primary)
            .semantics { contentDescription = words },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
    }
}

// Rows in the shape of the content, while the search runs.
@Composable
fun LoadingList(modifier: Modifier = Modifier) {
    val words = stringResource(R.string.searching)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .semantics {
                contentDescription = words
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        ResultsHeader(count = null)
        for (index in 0 until 6) {
            SkeletonRow(groupShape(index, 6))
        }
    }
}

@Composable
private fun SkeletonRow(shape: Shape) {
    val bar = MaterialTheme.colorScheme.surfaceContainerHigh
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(width = 52.dp, height = 76.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bar)
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .size(width = 180.dp, height = 14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(bar)
            )
            Box(
                Modifier
                    .size(width = 110.dp, height = 12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(bar)
            )
        }
    }
}

@Composable
fun NothingFound(
    query: String,
    onClear: () -> Unit,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Message(
        icon = Icons.Filled.Search,
        title = stringResource(R.string.nothing_found),
        text = stringResource(R.string.nothing_found_text, query),
        modifier = modifier,
    ) {
        FilledTonalButton(onClick = onClear, modifier = Modifier.height(48.dp)) {
            Icon(Icons.Filled.Clear, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.clear_search))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.or_try),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Suggestions(onPick)
    }
}

@Composable
fun SearchError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Message(
        icon = Icons.Filled.Warning,
        title = stringResource(R.string.search_failed),
        text = stringResource(R.string.search_failed_text),
        modifier = modifier,
    ) {
        RetryButton(onRetry)
    }
}

private val Bookmark: ImageVector = ImageVector.Builder(
    name = "Bookmark",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString("M17,3H7c-1.1,0 -2,0.9 -2,2v16l7,-3 7,3V5c0,-1.1 -0.9,-2 -2,-2z").toNodes(),
    fill = SolidColor(Color.Black),
).build()
