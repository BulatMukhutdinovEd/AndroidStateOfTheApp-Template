package com.stateoftheapp.shelf.shelf.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook

// The ready parts that show the status of a book.
// They only show what they get and pass their events up.

// The name of a status on the screen.
@Composable
fun statusName(status: ReadingStatus): String {
    return when (status) {
        ReadingStatus.WANT -> stringResource(R.string.status_want)
        ReadingStatus.READING -> stringResource(R.string.status_reading)
        ReadingStatus.DONE -> stringResource(R.string.status_done)
    }
}

// Each status has its own color of the theme.
@Composable
fun statusColor(status: ReadingStatus): Color {
    return when (status) {
        ReadingStatus.WANT -> MaterialTheme.colorScheme.tertiary
        ReadingStatus.READING -> MaterialTheme.colorScheme.primary
        ReadingStatus.DONE -> MaterialTheme.colorScheme.secondary
    }
}

fun statusIcon(status: ReadingStatus): ImageVector {
    return when (status) {
        ReadingStatus.WANT -> FlagIcon
        ReadingStatus.READING -> OpenBookIcon
        ReadingStatus.DONE -> Icons.Outlined.CheckCircle
    }
}

// The 3 statuses on the Book screen, as one connected button group: the reader picks one.
// status: the status of the book; null: the book is not on the shelf, and no button is chosen.
@Composable
fun StatusGroup(
    status: ReadingStatus?,
    onStatus: (ReadingStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 16.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            // for TalkBack: these buttons are one group of options
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        for (item in ReadingStatus.entries) {
            ToggleButton(
                checked = item == status,
                onCheckedChange = { onStatus(item) },
                shapes = statusShapes(item),
                // the buttons share the width of the row
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    // for TalkBack: 1 choice of a few, not a check box
                    .semantics { role = Role.RadioButton },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Text(
                    text = statusName(item),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// The shapes of the buttons of a connected group: round at the ends of the row, small corners inside.
// The chosen button is fully round: ToggleButton does it by itself.
@Composable
fun statusShapes(status: ReadingStatus): ToggleButtonShapes {
    return when (status) {
        ReadingStatus.WANT -> ButtonGroupDefaults.connectedLeadingButtonShapes()
        ReadingStatus.READING -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        ReadingStatus.DONE -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    }
}

// The status of a book in a row of the shelf: its icon and its name, in its color.
@Composable
fun StatusLabel(status: ReadingStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = statusIcon(status),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = statusColor(status),
        )
        Text(
            text = statusName(status),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = statusColor(status),
        )
    }
}

// The menu of a book of the shelf: the 3 statuses, a check mark at its status, and Remove.
@Composable
fun BookMenu(
    expanded: Boolean,
    status: ReadingStatus,
    onStatus: (ReadingStatus) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        for (item in ReadingStatus.entries) {
            DropdownMenuItem(
                text = { Text(statusName(item)) },
                onClick = {
                    onDismiss()
                    onStatus(item)
                },
                leadingIcon = {
                    Icon(statusIcon(item), contentDescription = null, tint = statusColor(item))
                },
                trailingIcon = {
                    if (item == status) {
                        Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.chosen))
                    } else {
                        Box(Modifier.size(24.dp))
                    }
                },
            )
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text(stringResource(R.string.remove)) },
            onClick = {
                onDismiss()
                onRemove()
            },
            leadingIcon = {
                Icon(Icons.Filled.Delete, contentDescription = null)
            },
        )
    }
}

// The message that a book left the shelf, with Undo.
// book: the removed book; null: no message. onUndo: a tap on Undo. onShown: the message is gone.
@Composable
fun RemovedBookMessage(
    book: ShelfBook?,
    snackbarHostState: SnackbarHostState,
    onUndo: (ShelfBook) -> Unit,
    onShown: () -> Unit,
) {
    if (book != null) {
        val message = stringResource(R.string.book_removed, book.title)
        val undo = stringResource(R.string.undo)
        LaunchedEffect(book) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undo,
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo(book)
            }
            onShown()
        }
    }
}

// A flag on a pole.
val FlagIcon: ImageVector = ImageVector.Builder(
    name = "Flag",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M12.36,6l0.4,2H18v6h-3.36l-0.4,-2H7V6h5.36M14,4H5v17h2v-7h5.6l0.4,2h7V6h-5.6L14,4z"
    ).toNodes(),
    fill = SolidColor(Color.Black),
).build()

// An open book.
val OpenBookIcon: ImageVector = ImageVector.Builder(
    name = "OpenBook",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M21,5c-1.11,-0.35 -2.33,-0.5 -3.5,-0.5c-1.95,0 -4.05,0.4 -5.5,1.5c-1.45,-1.1 -3.55,-1.5 -5.5,-1.5" +
            "S2.45,4.9 1,6v14.65c0,0.25 0.25,0.5 0.5,0.5c0.1,0 0.15,-0.05 0.25,-0.05" +
            "C3.1,20.45 5.05,20 6.5,20c1.95,0 4.05,0.4 5.5,1.5c1.35,-0.85 3.8,-1.5 5.5,-1.5" +
            "c1.65,0 3.35,0.3 4.75,1.05c0.1,0.05 0.15,0.05 0.25,0.05c0.25,0 0.5,-0.25 0.5,-0.5V6" +
            "C22.4,5.55 21.75,5.25 21,5zM21,18.5c-1.1,-0.35 -2.3,-0.5 -3.5,-0.5c-1.7,0 -4.15,0.65 -5.5,1.5V8" +
            "c1.35,-0.85 3.8,-1.5 5.5,-1.5c1.2,0 2.4,0.15 3.5,0.5V18.5z"
    ).toNodes(),
    fill = SolidColor(Color.Black),
).build()
