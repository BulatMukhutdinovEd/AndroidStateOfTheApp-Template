package com.stateoftheapp.shelf.book.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.core.ui.CookieShape
import com.stateoftheapp.shelf.core.ui.CopyLabel

// The ready parts of the Book screen. They only show what they get and pass their events up.

@Composable
fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(
        onClick = onBack,
        modifier = modifier
            .padding(start = 12.dp, top = 8.dp)
            .size(48.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back),
        )
    }
}

// The button that takes the book off the shelf.
@Composable
fun RemoveButton(title: String, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(
        onClick = onRemove,
        modifier = modifier
            .padding(end = 12.dp, top = 8.dp)
            .size(48.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = stringResource(R.string.remove_from_shelf, title),
        )
    }
}

// The cover on a soft shape, the title, the author and the year.
@Composable
fun BookHero(book: Book, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(220.dp)
                    .clip(CookieShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            BookCover(book, Modifier.size(width = 136.dp, height = 200.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = listOfNotNull(book.author.ifEmpty { null }, book.year).joinToString(" · "),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// What the book is about. Google Books sends this text as HTML, and fromHtml reads its tags.
// savedAt: the text is a copy from this time; null: the text is new.
@Composable
fun About(book: Book, savedAt: Long?, modifier: Modifier = Modifier) {
    if (book.description.isEmpty()) {
        return
    }
    Column(
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(20.dp),
    ) {
        Text(
            text = stringResource(R.string.about),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        if (savedAt != null) {
            Spacer(Modifier.height(8.dp))
            CopyLabel(savedAt)
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = AnnotatedString.fromHtml(book.description),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

// Other books of the author, in a row.
@Composable
fun MoreBy(
    author: String,
    books: List<Book>,
    onBook: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (books.isEmpty()) {
        return
    }
    Column(modifier.padding(bottom = 24.dp)) {
        RowTitle(stringResource(R.string.more_by, author))
        CoverRow(books, onBook)
    }
}

// In the place of More by when the phone has no network and no copy of these books.
@Composable
fun MoreByOffline(author: String, modifier: Modifier = Modifier) {
    if (author.isEmpty()) {
        return
    }
    Text(
        text = stringResource(R.string.more_by_offline, author),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 24.dp),
    )
}

// Grey shapes of the book while it is on its way.
@Composable
fun BookSkeleton(modifier: Modifier = Modifier) {
    val words = stringResource(R.string.loading_book)
    val grey = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .semantics {
                contentDescription = words
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(vertical = 10.dp)
                .size(width = 136.dp, height = 200.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(grey)
        )
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .size(width = 220.dp, height = 28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(grey)
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .size(width = 150.dp, height = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(grey)
        )
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(grey)
        )
    }
}
