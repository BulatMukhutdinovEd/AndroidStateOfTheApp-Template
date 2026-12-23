package com.stateoftheapp.soibite.cart.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.soibite.AppContainer
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.core.ui.BagIcon
import com.stateoftheapp.soibite.core.ui.DishPlate
import com.stateoftheapp.soibite.core.ui.MainButton
import com.stateoftheapp.soibite.core.ui.Message
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.ScreenTitle
import com.stateoftheapp.soibite.core.ui.Stepper
import com.stateoftheapp.soibite.core.ui.price

// The Cart screen: the dishes that the user is going to order, and their price.
// onCheckout: a tap on Checkout. onMenu: a tap on Open the menu, when the cart is empty.
@Composable
fun CartScreen(
    onCheckout: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: CartViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CartViewModel(
                    cartRepository = container.cartRepository,
                    analytics = container.analytics,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val removed by viewModel.removed.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    RemovedMessage(
        line = removed,
        snackbarHostState = snackbarHostState,
        onUndo = { viewModel.undoRemove(it) },
        onShown = { viewModel.removedShown() },
    )

    CartContent(
        state = state,
        onMore = { viewModel.more(it) },
        onFewer = { viewModel.fewer(it) },
        onCheckout = {
            viewModel.checkout()
            onCheckout()
        },
        onMenu = onMenu,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

// The message "Som tam removed" with the action Undo.
// line: the line that just left the cart; null: no message.
@Composable
fun RemovedMessage(
    line: CartLine?,
    snackbarHostState: SnackbarHostState,
    onUndo: (CartLine) -> Unit,
    onShown: () -> Unit,
) {
    val text = stringResource(R.string.removed, line?.dish?.name ?: "")
    val undo = stringResource(R.string.undo)
    LaunchedEffect(line) {
        if (line != null) {
            val result = snackbarHostState.showSnackbar(
                message = text,
                actionLabel = undo,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo(line)
            }
            onShown()
        }
    }
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun CartContent(
    state: CartUiState,
    onMore: (CartLine) -> Unit,
    onFewer: (CartLine) -> Unit,
    onCheckout: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            ScreenTitle(
                text = stringResource(R.string.cart_title),
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp),
            )
            if (state.loading) {
                // the cart comes in a moment: until then only the title
            } else if (state.lines.isEmpty()) {
                Message(
                    icon = BagIcon,
                    color = MaterialTheme.colorScheme.outline,
                    title = stringResource(R.string.cart_empty),
                    text = stringResource(R.string.cart_empty_text),
                    button = stringResource(R.string.open_the_menu),
                    onButton = onMenu,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    items(state.lines, key = { it.dish.id }) { line ->
                        CartRow(
                            line = line,
                            onMore = { onMore(line) },
                            onFewer = { onFewer(line) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
                TotalPanel(
                    total = state.total,
                    text = stringResource(R.string.vat_inside, state.vat / 100, state.vat % 100),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    MainButton(
                        text = stringResource(R.string.checkout),
                        onClick = onCheckout,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

// A line of the cart: the plate, the dish, the price of the line, and how many.
@Composable
fun CartRow(
    line: CartLine,
    onMore: () -> Unit,
    onFewer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        DishPlate(
            dishId = line.dish.id,
            stall = line.dish.stall,
            size = 84.dp,
        )
        Column(Modifier.weight(1f)) {
            Row {
                Text(
                    text = line.dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = price(line.total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = line.dish.stall.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Stepper(
                    quantity = line.quantity,
                    dish = line.dish.name,
                    onMinus = onFewer,
                    onPlus = onMore,
                )
            }
        }
    }
}

// The total of the cart or of the order: the price as a cyan sign, a line of text, and the button.
// text: the line under the word Total. button: the main button of the screen.
@Composable
fun TotalPanel(
    total: Int,
    text: String,
    modifier: Modifier = Modifier,
    button: @Composable () -> Unit,
) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(R.string.total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                NeonText(
                    text = price(total),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.displaySmall,
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            button()
        }
    }
}
