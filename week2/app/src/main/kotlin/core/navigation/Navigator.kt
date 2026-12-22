package com.stateoftheapp.shelf.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer

// A back stack for each tab, so each tab keeps its place.
// From the recipe "Multiple back stacks" of Google for Navigation, for our 3 tabs.

// Makes the state of the navigation.
// It keeps the state over a configuration change and the death of the process.
@Composable
fun rememberNavigationState(
    startTab: NavKey,
    tabs: Set<NavKey>,
): NavigationState {
    val tab = rememberSerializable(stateSerializer = NavKeySerializer()) {
        mutableStateOf(startTab)
    }
    // a back stack for each tab: it starts with the key of the tab
    val backStacks = tabs.associateWith { key -> rememberNavBackStack(key) }
    return remember(startTab, tabs) {
        NavigationState(
            startTab = startTab,
            tab = tab,
            backStacks = backStacks,
        )
    }
}

class NavigationState(
    val startTab: NavKey,
    tab: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    // The tab that is open.
    var tab: NavKey by tab

    // The key of the screen that the reader sees: the last key of the back stack of the open tab.
    fun current(): NavKey {
        return backStacks.getValue(tab).last()
    }

    // The entries that NavDisplay shows: the back stack of the start tab,
    // then the back stack of the open tab.
    // So Back from another tab leads to the start tab, and the app closes only from there.
    @Composable
    fun toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        // each back stack has its own decorators: the saved state and the ViewModels of its entries
        val entries = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider,
            )
        }
        val tabsInUse = if (tab == startTab) {
            listOf(startTab)
        } else {
            listOf(startTab, tab)
        }
        return tabsInUse.flatMap { entries.getValue(it) }
    }
}

// The actions of the navigation: open a screen, go back.
class Navigator(private val state: NavigationState) {

    // Opens the screen of the key: a tab becomes the open tab,
    // any other screen goes on top of the open tab.
    fun navigate(key: NavKey) {
        if (key in state.backStacks.keys) {
            state.tab = key
        } else {
            state.backStacks.getValue(state.tab).add(key)
        }
    }

    // Back: removes the last screen of the open tab.
    // From the 1st screen of a tab it leads to the start tab.
    fun goBack() {
        val stack = state.backStacks.getValue(state.tab)
        if (stack.last() == state.tab) {
            state.tab = state.startTab
        } else {
            stack.removeLastOrNull()
        }
    }
}
