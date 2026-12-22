package com.stateoftheapp.shelf.core.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.stateoftheapp.shelf.book.ui.BookScreen
import com.stateoftheapp.shelf.core.ui.ShelfBar
import com.stateoftheapp.shelf.core.ui.ShelfTheme
import com.stateoftheapp.shelf.home.ui.HomeScreen
import com.stateoftheapp.shelf.search.ui.SearchScreen
import com.stateoftheapp.shelf.shelf.ui.ShelfScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShelfTheme {
                ShelfApp()
            }
        }
    }
}

// The screens of Shelf and the way between them.
@Composable
fun ShelfApp() {
    val navigationState = rememberNavigationState(
        startTab = HomeKey,
        tabs = setOf(HomeKey, SearchKey, ShelfKey),
    )
    val navigator = remember { Navigator(navigationState) }
    Scaffold(
        bottomBar = {
            if (navigationState.current() !is BookKey) {
                ShelfBar(
                    selected = navigationState.tab,
                    onSelect = { key -> navigator.navigate(key) },
                )
            }
        },
    ) { innerPadding ->
        NavDisplay(
            entries = navigationState.toEntries(
                entryProvider = entryProvider {
                    entry<HomeKey> {
                        HomeScreen(
                            onBook = { id -> navigator.navigate(BookKey(id)) },
                        )
                    }
                    entry<SearchKey> {
                        SearchScreen(
                            onBook = { id -> navigator.navigate(BookKey(id)) },
                            onShelf = { navigator.navigate(ShelfKey) },
                        )
                    }
                    entry<ShelfKey> {
                        ShelfScreen(
                            onBook = { id -> navigator.navigate(BookKey(id)) },
                            onSearch = { navigator.navigate(SearchKey) },
                        )
                    }
                    entry<BookKey> { key ->
                        BookScreen(
                            id = key.id,
                            onBack = { navigator.goBack() },
                            onBook = { id -> navigator.navigate(BookKey(id)) },
                        )
                    }
                },
            ),
            onBack = { navigator.goBack() },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}
