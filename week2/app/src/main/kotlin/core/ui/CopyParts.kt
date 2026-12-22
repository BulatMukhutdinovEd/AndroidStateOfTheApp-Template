package com.stateoftheapp.shelf.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
