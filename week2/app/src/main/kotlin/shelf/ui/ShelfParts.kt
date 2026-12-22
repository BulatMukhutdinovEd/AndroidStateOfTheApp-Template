package com.stateoftheapp.shelf.shelf.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.core.ui.Message
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.SortOrder

// The ready parts of the Shelf screen. They only show what they get and pass their events up.

// The name of a sort order on the screen.
@Composable
fun sortOrderName(sortOrder: SortOrder): String {
    return when (sortOrder) {
        SortOrder.DATE_ADDED -> stringResource(R.string.sort_date_added)
        SortOrder.TITLE -> stringResource(R.string.sort_title)
        SortOrder.AUTHOR -> stringResource(R.string.sort_author)
    }
}

// The button that says how the list is sorted. A tap opens the menu Sort by.
@Composable
fun SortButton(
    sortOrder: SortOrder,
    onSortOrder: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    // the menu opens at its button, so they stand in one Box
    Box(modifier) {
        var menuOpen by remember { mutableStateOf(false) }
        TextButton(
            onClick = { menuOpen = true },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(SortIcon, contentDescription = stringResource(R.string.sort_by))
            Spacer(Modifier.width(8.dp))
            Text(
                text = sortOrderName(sortOrder),
                fontWeight = FontWeight.Bold,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            Text(
                text = stringResource(R.string.sort_by),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { heading() },
            )
            for (item in SortOrder.entries) {
                DropdownMenuItem(
                    text = { Text(sortOrderName(item)) },
                    onClick = {
                        menuOpen = false
                        onSortOrder(item)
                    },
                    trailingIcon = {
                        if (item == sortOrder) {
                            Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.chosen))
                        } else {
                            Box(Modifier.size(24.dp))
                        }
                    },
                )
            }
        }
    }
}

// The filter of the list as filter chips: All and the 3 statuses. The reader picks one.
// filter: the chosen status; null: All.
@Composable
fun StatusFilter(
    filter: ReadingStatus?,
    onFilter: (ReadingStatus?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            // a row that is wider than the screen scrolls: with a big font it is
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
            // for TalkBack: these chips are one group of options
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // null stands for All
        val items = listOf(null) + ReadingStatus.entries
        for (item in items) {
            val selected = item == filter
            val name = if (item == null) stringResource(R.string.filter_all) else statusName(item)
            FilterChip(
                selected = selected,
                onClick = { onFilter(item) },
                label = { Text(name) },
                // the chosen chip also shows a check mark
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                // primary colors: the secondary color of our theme means Done
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

// The filter found no books: why the list is empty, and the way back to all the books.
@Composable
fun FilterEmpty(
    filter: ReadingStatus,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (filter) {
        ReadingStatus.WANT -> stringResource(R.string.no_want_title)
        ReadingStatus.READING -> stringResource(R.string.no_reading_title)
        ReadingStatus.DONE -> stringResource(R.string.no_done_title)
    }
    val text = when (filter) {
        ReadingStatus.WANT -> stringResource(R.string.no_want_text)
        ReadingStatus.READING -> stringResource(R.string.no_reading_text)
        ReadingStatus.DONE -> stringResource(R.string.no_done_text)
    }
    Message(
        icon = statusIcon(filter),
        title = title,
        text = text,
        modifier = modifier,
    ) {
        FilledTonalButton(onClick = onShowAll, modifier = Modifier.height(48.dp)) {
            Text(stringResource(R.string.show_all_books))
        }
    }
}

// 3 lines, each one shorter, and an arrow down.
val SortIcon: ImageVector = ImageVector.Builder(
    name = "Sort",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M3,6h11v2H3z" +
            "M3,11h8v2H3z" +
            "M3,16h5v2H3z" +
            "M17,6h2v9.2l2.1,-2.1 1.4,1.4L18,19l-4.5,-4.5 1.4,-1.4L17,15.2z"
    ).toNodes(),
    fill = SolidColor(Color.Black),
).build()
