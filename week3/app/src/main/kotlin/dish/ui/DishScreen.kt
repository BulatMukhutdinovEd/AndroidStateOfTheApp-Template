package com.stateoftheapp.soibite.dish.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.stateoftheapp.soibite.core.ui.BackIcon
import com.stateoftheapp.soibite.core.ui.DishPlate
import com.stateoftheapp.soibite.core.ui.InfoIcon
import com.stateoftheapp.soibite.core.ui.MainButton
import com.stateoftheapp.soibite.core.ui.Message
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.OfflineIcon
import com.stateoftheapp.soibite.core.ui.OrderingPausedNote
import com.stateoftheapp.soibite.core.ui.Stepper
import com.stateoftheapp.soibite.core.ui.isNight
import com.stateoftheapp.soibite.core.ui.price
import com.stateoftheapp.soibite.core.ui.stallColors
import com.stateoftheapp.soibite.menu.data.Dish

// The Dish screen: one dish, a few words about it, and how many to add to the cart.
// id: the id of the dish. onBack: a tap on Back, and the moment when the dishes are in the cart.
@Composable
fun DishScreen(
    id: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: DishViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                DishViewModel(
                    dishId = id,
                    menuRepository = container.menuRepository,
                    cartRepository = container.cartRepository,
                    analytics = container.analytics,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orderingPaused by container.flags.orderingPaused.collectAsStateWithLifecycle()

    // the dishes are in the cart: the screen closes
    LaunchedEffect(state.added) {
        if (state.added) {
            onBack()
        }
    }

    DishContent(
        state = state,
        orderingPaused = orderingPaused,
        onBack = onBack,
        onMore = { viewModel.more() },
        onFewer = { viewModel.fewer() },
        onAdd = { viewModel.add() },
        onRetry = { viewModel.load() },
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun DishContent(
    state: DishUiState,
    orderingPaused: Boolean,
    onBack: () -> Unit,
    onMore: () -> Unit,
    onFewer: () -> Unit,
    onAdd: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dish = state.dish
    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (orderingPaused) {
                OrderingPausedNote(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(20.dp),
                )
            } else if (dish != null) {
                AddBar(
                    dish = dish,
                    quantity = state.quantity,
                    onMore = onMore,
                    onFewer = onFewer,
                    onAdd = onAdd,
                )
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            if (dish != null) {
                DishAbout(dish = dish)
            } else if (state.failed) {
                Message(
                    icon = OfflineIcon,
                    color = MaterialTheme.colorScheme.error,
                    title = stringResource(R.string.dish_failed),
                    text = stringResource(R.string.menu_failed_text),
                    button = stringResource(R.string.try_again),
                    onButton = onRetry,
                )
            }
            FilledTonalIconButton(
                onClick = onBack,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp),
            ) {
                Icon(
                    imageVector = BackIcon,
                    contentDescription = stringResource(R.string.back),
                )
            }
        }
    }
}

// The dish: its big plate, its name, its stall and price, and what it is made of.
@Composable
fun DishAbout(dish: Dish, modifier: Modifier = Modifier) {
    val colors = stallColors(dish.stall)
    val nameColor = if (isNight()) {
        colors.text
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(36.dp))
        DishPlate(
            dishId = dish.id,
            stall = dish.stall,
            size = 320.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(28.dp))
        NeonText(
            text = dish.name,
            color = nameColor,
            style = MaterialTheme.typography.displaySmall,
            heading = true,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = dish.stall.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = price(dish.price),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = dish.about,
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = InfoIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.contains, dish.contains),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

// The bar at the bottom: how many, and the button that adds them, with the price of all of them.
@Composable
fun AddBar(
    dish: Dish,
    quantity: Int,
    onMore: () -> Unit,
    onFewer: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Stepper(
            quantity = quantity,
            dish = dish.name,
            onMinus = onFewer,
            onPlus = onMore,
            minusEnabled = quantity > 1,
        )
        MainButton(
            text = stringResource(R.string.add_to_cart_for, price(dish.price * quantity)),
            onClick = onAdd,
            modifier = Modifier.weight(1f),
        )
    }
}
