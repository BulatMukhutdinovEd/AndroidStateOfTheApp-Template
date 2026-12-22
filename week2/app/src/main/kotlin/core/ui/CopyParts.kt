package com.stateoftheapp.shelf.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stateoftheapp.shelf.R

// How a screen says that its books are a copy from the phone.

// Why the screen shows a copy: what went wrong with the request.
enum class CopyReason {
    NO_CONNECTION,
    SERVER_ERROR,
}

// What the banner over a copy says. savedAt: the time of the copy.
data class CopyInfo(
    val savedAt: Long,
    val reason: CopyReason,
)

// The banner over the books of a copy: what went wrong, how old the books are, and what to do.
@Composable
fun CopyBanner(info: CopyInfo, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val ago = agoText(info.savedAt)
    ReasonBanner(
        reason = info.reason,
        text = when (info.reason) {
            CopyReason.NO_CONNECTION -> stringResource(R.string.books_from_no_connection, ago)
            CopyReason.SERVER_ERROR -> stringResource(R.string.books_from_server_error, ago)
        },
        onRetry = onRetry,
        modifier = modifier,
    )
}

// The banner at the top of the Book screen when its request failed.
@Composable
fun BookCopyBanner(reason: CopyReason, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    ReasonBanner(
        reason = reason,
        text = when (reason) {
            CopyReason.NO_CONNECTION -> stringResource(R.string.old_book_no_connection)
            CopyReason.SERVER_ERROR -> stringResource(R.string.old_book_server_error)
        },
        onRetry = onRetry,
        modifier = modifier,
    )
}

// A small label on a copy: how old it is. savedAt: the time of the copy.
@Composable
fun CopyLabel(savedAt: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(OnPhone, contentDescription = null, modifier = Modifier.size(16.dp))
        Text(
            text = stringResource(R.string.copy_from, agoText(savedAt)),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

// The way to the shelf from a screen that needs the internet. count: the books on the shelf.
@Composable
fun ShelfCard(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(BooksIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.shelf_works_offline),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = pluralStringResource(R.plurals.books_on_phone, count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
}

// reason: gives the title and the icon. text: how old the data is, and what to do.
@Composable
private fun ReasonBanner(
    reason: CopyReason,
    text: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (reason) {
                CopyReason.NO_CONNECTION -> WifiOff
                CopyReason.SERVER_ERROR -> Server
            },
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                // TalkBack reads the banner when it comes to the screen
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                text = when (reason) {
                    CopyReason.NO_CONNECTION -> stringResource(R.string.no_connection)
                    CopyReason.SERVER_ERROR -> stringResource(R.string.server_error)
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.try_again))
        }
    }
}

// How long ago this time was: "5 minutes ago", "2 days ago".
@Composable
fun agoText(time: Long): String {
    val minutes = ((System.currentTimeMillis() - time) / 60_000).toInt()
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 1 -> stringResource(R.string.moment_ago)
        hours < 1 -> pluralStringResource(R.plurals.minutes_ago, minutes, minutes)
        days < 1 -> pluralStringResource(R.plurals.hours_ago, hours, hours)
        else -> pluralStringResource(R.plurals.days_ago, days, days)
    }
}

private val OnPhone: ImageVector = ImageVector.Builder(
    name = "OnPhone",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString("M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H5z").toNodes(),
    fill = SolidColor(Color.Black),
).build()
