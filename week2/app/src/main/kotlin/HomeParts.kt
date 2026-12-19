package com.stateoftheapp.shelf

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// The ready parts of Home. They only show what they get and pass their events up.

@Composable
fun HomeHeader(modifier: Modifier = Modifier) {
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
fun RowTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
            .semantics { heading() },
    )
}

// The books of fantasy in a carousel: the 1st item large, the next ones smaller.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FantasyCarousel(books: List<Book>, onBook: (String) -> Unit, modifier: Modifier = Modifier) {
    HorizontalMultiBrowseCarousel(
        state = rememberCarouselState { books.size },
        preferredItemWidth = 220.dp,
        itemSpacing = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(320.dp),
    ) { index ->
        val book = books[index]
        BookCover(
            book = book,
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
                .clickable { onBook(book.id) }
                .semantics { contentDescription = book.title },
        )
    }
}

// The books of science fiction in a row: a cover and the title under it.
@Composable
fun CoverRow(books: List<Book>, onBook: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(books, key = { it.id }) { book ->
            Column(
                Modifier
                    .width(112.dp)
                    .clickable { onBook(book.id) }
            ) {
                BookCover(book, Modifier.size(width = 112.dp, height = 160.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// Grey shapes of the carousel while its books are on their way.
@Composable
fun CarouselSkeleton(title: String, modifier: Modifier = Modifier) {
    val words = stringResource(R.string.loading_row, title)
    val grey = MaterialTheme.colorScheme.surfaceContainerHigh
    val shape = MaterialTheme.shapes.extraLarge
    Row(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .semantics { contentDescription = words },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(width = 220.dp, height = 320.dp).grey(shape, grey))
        Box(Modifier.size(width = 70.dp, height = 320.dp).grey(shape, grey))
        Box(Modifier.size(width = 40.dp, height = 320.dp).grey(shape, grey))
    }
}

// Grey shapes of the row while its books are on their way.
@Composable
fun CoverRowSkeleton(title: String, modifier: Modifier = Modifier) {
    val words = stringResource(R.string.loading_row, title)
    val grey = MaterialTheme.colorScheme.surfaceContainerHigh
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .semantics { contentDescription = words },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (index in 0 until 3) {
            Column {
                Box(Modifier.size(width = 112.dp, height = 160.dp).grey(shape, grey))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.size(width = 80.dp, height = 12.dp).grey(shape, grey))
            }
        }
    }
}

// A row that did not load: what happened, and Try again.
@Composable
fun RowFailed(title: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.row_failed, title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.row_failed_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = onRetry,
            modifier = Modifier
                .align(Alignment.End)
                .height(48.dp),
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.try_again))
        }
    }
}

// A grey shape in place of a part that is on its way.
private fun Modifier.grey(shape: Shape, color: Color): Modifier = this
    .clip(shape)
    .background(color)
