package com.stateoftheapp.shelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
    // TODO(step 8): Show the screens with Navigation.
    //  Replace homeTab with a back stack: a list of keys in state that starts with HomeKey.
    //  Replace NavigationBar { … } with ShelfBar(…):
    //  the open tab is the last key of the back stack,
    //  and a tap on a tab clears the back stack and adds the key of the tab.
    //  Replace if (homeTab) … else … with NavDisplay(…):
    //  it has an entry for HomeKey, for SearchKey and for ShelfKey.
    //  NavDisplay gets the modifier, the screens need none now.
    //  ShelfScreen gets onSearch: it opens the tab Search, like a tap on this tab.
    //  Hint: remember { mutableStateListOf<NavKey>(…) } makes a list in state.
    //  NavDisplay(backStack = …, modifier = …, entryProvider = entryProvider { entry<…> { … } }).
    //  Done when: the 3 tabs open their screens, and Search books on the empty shelf opens Search.

    // TODO(step 9): Open the Book screen.
    //  Add an entry for BookKey: BookScreen with the id of its key;
    //  its onBack removes the last key of the back stack, its onBook adds a BookKey with the id.
    //  HomeScreen, SearchScreen and ShelfScreen get the same onBook.
    //  NavDisplay gets onBack: it removes the last key too.
    //  Show ShelfBar only when the last key is not a BookKey.
    //  Hint: entry<BookKey> { key -> … } gets its key.
    //  removeLastOrNull() removes the last item of a list.
    //  Done when: a tap on a book opens it, and the arrow or the Back gesture leads back.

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
    var homeTab by rememberSaveable { mutableStateOf(true) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = homeTab,
                    onClick = { homeTab = true },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_home)) },
                )
                NavigationBarItem(
                    selected = !homeTab,
                    onClick = { homeTab = false },
                    icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_search)) },
                )
            }
        },
    ) { innerPadding ->
        val modifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        if (homeTab) {
            HomeScreen(modifier)
        } else {
            SearchScreen(modifier)
        }
    }
}
