package com.stateoftheapp.shelf.core.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.core.navigation.HomeKey
import com.stateoftheapp.shelf.core.navigation.SearchKey
import com.stateoftheapp.shelf.core.navigation.ShelfKey

// The bar of the 3 tabs of Shelf: one item for each tab of the list tabs at the end of this file.
// selected: the key of the open tab. onSelect: a tap on a tab, with the key of this tab.
@Composable
fun ShelfBar(selected: NavKey, onSelect: (NavKey) -> Unit) {
    NavigationBar {
        for (tab in tabs) {
            NavigationBarItem(
                selected = selected == tab.key,
                onClick = { onSelect(tab.key) },
                icon = {
                    // the icon of the open tab is filled, the other icons are outlined
                    val icon = if (selected == tab.key) tab.filledIcon else tab.outlinedIcon
                    Icon(icon, contentDescription = null)
                },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

// 3 books on a shelf, filled.
val BooksIcon: ImageVector = ImageVector.Builder(
    name = "Books",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M4,4h3.5v16H4z" +
            "M9,4h3.5v16H9z" +
            "M14.3,5.6l3.4,-0.9 3.9,14.5 -3.4,0.9z"
    ).toNodes(),
    fill = SolidColor(Color.Black),
).build()

// 3 books on a shelf, outlined.
val BooksOutlinedIcon: ImageVector = ImageVector.Builder(
    name = "BooksOutlined",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M4,4h3.5v16H4zM5.3,5.3v13.4h0.9V5.3z" +
            "M9,4h3.5v16H9zM10.3,5.3v13.4h0.9V5.3z" +
            "M14.3,5.6l3.4,-0.9 3.9,14.5 -3.4,0.9zM15.9,6.5l3.2,12 0.9,-0.2 -3.2,-12z"
    ).toNodes(),
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.EvenOdd,
).build()

// A tab of the bar: the key of its screen, the id of its label in strings.xml, and its 2 icons.
data class Tab(
    val key: NavKey,
    val label: Int,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
)

// The 3 tabs of Shelf, in the order of the bar.
val tabs = listOf(
    Tab(
        key = HomeKey,
        label = R.string.tab_home,
        filledIcon = Icons.Filled.Home,
        outlinedIcon = Icons.Outlined.Home,
    ),
    Tab(
        key = SearchKey,
        label = R.string.tab_search,
        filledIcon = Icons.Filled.Search,
        outlinedIcon = Icons.Outlined.Search,
    ),
    Tab(
        key = ShelfKey,
        label = R.string.tab_shelf,
        filledIcon = BooksIcon,
        outlinedIcon = BooksOutlinedIcon,
    ),
)
