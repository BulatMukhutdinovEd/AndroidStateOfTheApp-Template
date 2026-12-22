package com.stateoftheapp.shelf.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.shelf.AppContainer
import com.stateoftheapp.shelf.R
import com.stateoftheapp.shelf.appContainer
import com.stateoftheapp.shelf.book.ui.CoverRow
import com.stateoftheapp.shelf.book.ui.RowTitle
import com.stateoftheapp.shelf.core.ui.CopyBanner

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onBook: (String) -> Unit = {},
    container: AppContainer = appContainer(),
    // HomeViewModel gets the books of Google Books and the network monitor from the container.
    viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    bookRepository = container.bookRepository,
                    networkMonitor = container.networkMonitor,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onRetry = { viewModel.load() },
        onBook = onBook,
        modifier = modifier,
    )
}

// Home as it looks: a carousel of fantasy and a row of science fiction.
@Composable
fun HomeContent(
    state: HomeUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onBook: (String) -> Unit = {},
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        HomeHeader()
        val copyInfo = state.copyInfo
        if (copyInfo != null) {
            CopyBanner(info = copyInfo, onRetry = onRetry)
        }
        val fantasy = stringResource(R.string.fantasy)
        RowTitle(fantasy)
        when (val row = state.fantasy) {
            is RowState.Loading -> CarouselSkeleton(fantasy)
            is RowState.Books -> FantasyCarousel(row.books, onBook)
            is RowState.Failed -> RowFailed(fantasy, onRetry)
        }
        val scienceFiction = stringResource(R.string.science_fiction)
        RowTitle(scienceFiction)
        when (val row = state.scienceFiction) {
            is RowState.Loading -> CoverRowSkeleton(scienceFiction)
            is RowState.Books -> CoverRow(row.books, onBook)
            is RowState.Failed -> RowFailed(scienceFiction, onRetry)
        }
    }
}
