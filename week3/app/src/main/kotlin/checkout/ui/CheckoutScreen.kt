package com.stateoftheapp.soibite.checkout.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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
import com.stateoftheapp.soibite.cart.ui.TotalPanel
import com.stateoftheapp.soibite.core.ui.ErrorIcon
import com.stateoftheapp.soibite.core.ui.MainButton
import com.stateoftheapp.soibite.core.ui.OrderingPausedNote
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.PinIcon
import com.stateoftheapp.soibite.core.ui.SectionTitle
import com.stateoftheapp.soibite.core.ui.SmallPlate
import com.stateoftheapp.soibite.core.ui.TopRow
import com.stateoftheapp.soibite.core.ui.price
import com.stateoftheapp.soibite.market.data.Market

// The Checkout screen: where to pick the food up, a note for the kitchen, the dishes, Place order.
// onBack: a tap on Back. onPlaced: the order is placed, with its id.
@Composable
fun CheckoutScreen(
    market: Market,
    onBack: () -> Unit,
    onPlaced: (Long) -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: CheckoutViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CheckoutViewModel(
                    market = market,
                    cartRepository = container.cartRepository,
                    orderRepository = container.orderRepository,
                    analytics = container.analytics,
                    crashReports = container.crashReports,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orderingPaused by container.flags.orderingPaused.collectAsStateWithLifecycle()

    // the order is placed: the screen of the order opens
    val placedId = state.placedId
    LaunchedEffect(placedId) {
        if (placedId != null) {
            onPlaced(placedId)
        }
    }

    CheckoutContent(
        market = market,
        state = state,
        orderingPaused = orderingPaused,
        onBack = onBack,
        onNote = { viewModel.setNote(it) },
        onPlace = { viewModel.place() },
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun CheckoutContent(
    market: Market,
    state: CheckoutUiState,
    orderingPaused: Boolean,
    onBack: () -> Unit,
    onNote: (String) -> Unit,
    onPlace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            TotalPanel(
                total = state.total,
                text = stringResource(R.string.pay_at_pick_up),
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                if (state.placing) {
                    PlacingButton()
                } else if (orderingPaused) {
                    OrderingPausedNote()
                } else {
                    MainButton(
                        text = if (state.failed) {
                            stringResource(R.string.try_again)
                        } else {
                            stringResource(R.string.place_order)
                        },
                        onClick = onPlace,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            TopRow(
                title = stringResource(R.string.checkout),
                onBack = onBack,
            )
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.failed) {
                    OrderFailedBanner()
                }
                SectionTitle(stringResource(R.string.where_to_pick_up))
                PickUpCard(market = market)
                OutlinedTextField(
                    value = state.note,
                    onValueChange = onNote,
                    label = { Text(stringResource(R.string.note_label)) },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                SectionTitle(stringResource(R.string.your_dishes))
                for (line in state.lines) {
                    CheckoutRow(line = line)
                }
            }
        }
    }
}

// The banner over the screen when the order did not go through:
// what happened, what is safe, and what to do.
@Composable
fun OrderFailedBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            // for TalkBack: it reads the banner at once, when it comes
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = ErrorIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
        )
        Column {
            Text(
                text = stringResource(R.string.order_failed),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
                text = stringResource(R.string.order_failed_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

// Where the user picks up his food: the market and its counter.
@Composable
fun PickUpCard(market: Market, modifier: Modifier = Modifier) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = PinIcon,
                contentDescription = null,
            )
            Column {
                Text(
                    text = market.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = market.pickUp,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// A dish of the order: "2 × Pad thai with shrimp" and the price of the line.
@Composable
fun CheckoutRow(line: CartLine, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallPlate(dishId = line.dish.id)
        Text(
            text = stringResource(R.string.quantity_of, line.quantity, line.dish.name),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = price(line.total),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

// In the place of the button while the order is on its way: there is nothing to tap a 2nd time.
@Composable
fun PlacingButton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.5.dp,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.size(12.dp))
        Text(
            text = stringResource(R.string.placing_the_order),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
