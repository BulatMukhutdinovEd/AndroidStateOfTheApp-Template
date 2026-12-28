package com.stateoftheapp.soibite.order.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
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
import com.stateoftheapp.soibite.core.ui.Message
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.ReceiptIcon
import com.stateoftheapp.soibite.core.ui.ScreenTitle
import com.stateoftheapp.soibite.core.ui.SmallPlate
import com.stateoftheapp.soibite.core.ui.price
import com.stateoftheapp.soibite.order.data.Order
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// The Orders screen: the orders that the user placed.
// onOrder: a tap on an order, with its id.
// onMenu: a tap on Open the menu, when there are no orders.
@Composable
fun OrdersScreen(
    onOrder: (Long) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: OrdersViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                OrdersViewModel(
                    orderRepository = container.orderRepository,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrdersContent(
        state = state,
        onOrder = onOrder,
        onMenu = onMenu,
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun OrdersContent(
    state: OrdersUiState,
    onOrder: (Long) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            ScreenTitle(
                text = stringResource(R.string.orders_title),
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp),
            )
            if (state.loading) {
                // the orders come in a moment: until then only the title
            } else if (state.orders.isEmpty()) {
                Message(
                    icon = ReceiptIcon,
                    color = MaterialTheme.colorScheme.outline,
                    title = stringResource(R.string.orders_empty),
                    text = stringResource(R.string.orders_empty_text),
                    button = stringResource(R.string.open_the_menu),
                    onButton = onMenu,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.orders, key = { it.order.id }) { order ->
                        OrderCard(
                            order = order,
                            onClick = { onOrder(order.order.id) },
                        )
                    }
                }
            }
        }
    }
}

// An order of the list: its number, when and where, its plates, its price and how many dishes.
@Composable
fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                NeonText(
                    text = order.order.number.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = placedAt(order.order.placedAt),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = order.order.marketName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // at most 4 plates fit in the card
                    for (line in order.lines.take(4)) {
                        SmallPlate(dishId = line.dishId)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = price(order.order.total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = pluralStringResource(R.plurals.dishes, order.dishes, order.dishes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// When an order was placed, as a text: "Today, 19:40" or "Fri 12 Feb, 20:15".
// millis: the milliseconds since the start of 1970.
@Composable
fun placedAt(millis: Long): String {
    val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).format(time)
    return if (time.toLocalDate() == LocalDate.now()) {
        stringResource(R.string.today_at, clock)
    } else {
        DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.getDefault()).format(time)
    }
}

// The screen of one order: its number as a big sign, and how to get the food.
// id: the id of the order. onMenu: a tap on Order more.
@Composable
fun OrderScreen(
    id: Long,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: OrderViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                OrderViewModel(
                    orderId = id,
                    orderRepository = container.orderRepository,
                    menuRepository = container.menuRepository,
                    cartRepository = container.cartRepository,
                    crashReports = container.crashReports,
                )
            }
        },
    ),
) {
    val order by viewModel.order.collectAsStateWithLifecycle()
    val ready by viewModel.ready.collectAsStateWithLifecycle()
    val waiting by viewModel.waiting.collectAsStateWithLifecycle()
    val again by viewModel.again.collectAsStateWithLifecycle()

    val message = again
    if (message != null) {
        AgainDialog(
            message = message,
            onClose = { viewModel.againClosed() },
        )
    }

    OrderContent(
        order = order,
        ready = ready,
        waiting = waiting,
        onNotify = { viewModel.notifyWhenReady() },
        onAgain = { viewModel.orderAgain() },
        onMenu = onMenu,
        modifier = modifier,
    )
}

// What the user sees after a tap on Order again: which dish is not in the cart, and why.
@Composable
fun AgainDialog(
    message: AgainMessage,
    onClose: () -> Unit,
) {
    when (message) {
        AgainMessage.NoConnection -> OkDialog(
            title = stringResource(R.string.menu_failed),
            text = stringResource(R.string.menu_failed_text),
            onClose = onClose,
        )

        is AgainMessage.Added -> if (message.gone.isEmpty()) {
            OkDialog(
                title = stringResource(R.string.again_added),
                text = stringResource(R.string.again_added_text),
                onClose = onClose,
            )
        } else {
            val names = message.gone.joinToString { name -> "\"$name\"" }
            OkDialog(
                title = pluralStringResource(R.plurals.again_gone, message.gone.size, names),
                text = stringResource(R.string.again_gone_text),
                onClose = onClose,
            )
        }
    }
}

// A message that the user must read: it stays on the screen until he taps OK.
@Composable
fun OkDialog(
    title: String,
    text: String,
    onClose: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(stringResource(R.string.ok))
            }
        },
    )
}
