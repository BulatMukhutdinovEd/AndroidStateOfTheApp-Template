package com.stateoftheapp.shelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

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
    // TODO(step 10): Give each entry its own ViewModels.
    //  Copy these lines into NavDisplay(…) and remove the // of each:
    //  entryDecorators = listOf(
    //      rememberSaveableStateHolderNavEntryDecorator(),
    //      rememberViewModelStoreNavEntryDecorator(),
    //  ),
    //  Done when: open a book, go back, open another book: the screen shows the other book.

    // TODO(step 11): Keep the back stack over a configuration change and the death of the process:
    //  make it with rememberNavBackStack(…) in place of remember { mutableStateListOf<NavKey>(…) }.
    //  Done when: open a book and turn the phone: the book stays.
    val backStack = remember { mutableStateListOf<NavKey>(HomeKey) }
    Scaffold(
        bottomBar = {
            if (backStack.last() !is BookKey) {
                ShelfBar(
                    selected = backStack.last(),
                    onSelect = { key ->
                        backStack.clear()
                        backStack.add(key)
                    },
                )
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            entryProvider = entryProvider {
                entry<HomeKey> {
                    HomeScreen(
                        onBook = { id -> backStack.add(BookKey(id)) },
                    )
                }
                entry<SearchKey> {
                    SearchScreen(
                        onBook = { id -> backStack.add(BookKey(id)) },
                    )
                }
                entry<ShelfKey> {
                    ShelfScreen(
                        onBook = { id -> backStack.add(BookKey(id)) },
                        onSearch = {
                            backStack.clear()
                            backStack.add(SearchKey)
                        },
                    )
                }
                entry<BookKey> { key ->
                    BookScreen(
                        id = key.id,
                        onBack = { backStack.removeLastOrNull() },
                        onBook = { id -> backStack.add(BookKey(id)) },
                    )
                }
            },
        )
    }
}
