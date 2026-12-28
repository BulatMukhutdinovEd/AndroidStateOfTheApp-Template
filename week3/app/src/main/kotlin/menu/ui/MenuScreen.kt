package com.stateoftheapp.soibite.menu.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.soibite.AppContainer
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.core.ui.CheckIcon
import com.stateoftheapp.soibite.core.ui.DishPlate
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.Message
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.OfflineIcon
import com.stateoftheapp.soibite.core.ui.OrderingPausedNote
import com.stateoftheapp.soibite.core.ui.PinIcon
import com.stateoftheapp.soibite.core.ui.SlidersIcon
import com.stateoftheapp.soibite.core.ui.isNight
import com.stateoftheapp.soibite.core.ui.price
import com.stateoftheapp.soibite.core.ui.stallColors
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.menu.data.Category
import com.stateoftheapp.soibite.menu.data.Dish

// The Menu screen: the dishes of the market.
// onDish: a tap on a dish, with its id. onMarkets: a tap on the name of the market.
// onSettings: a tap on the button Settings.
@Composable
fun MenuScreen(
    market: Market,
    onDish: (String) -> Unit,
    onMarkets: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    // key: each market has its own MenuViewModel, so another market loads its own menu
    viewModel: MenuViewModel = viewModel(
        key = market.id,
        factory = viewModelFactory {
            initializer {
                MenuViewModel(
                    marketId = market.id,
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
    val added by viewModel.added.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    AddedMessage(
        dish = added,
        snackbarHostState = snackbarHostState,
        onUndo = { viewModel.undoAdd(it) },
        onShown = { viewModel.addedShown() },
    )

    MenuContent(
        market = market,
        state = state,
        orderingPaused = orderingPaused,
        onDish = onDish,
        onAdd = { viewModel.add(it) },
        onFilter = { viewModel.setFilter(it) },
        onRetry = { viewModel.load() },
        onMarkets = onMarkets,
        onSettings = onSettings,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

// The message "Som tam is in your cart" with the action Undo.
// dish: the dish that just went into the cart; null: no message.
@Composable
fun AddedMessage(
    dish: Dish?,
    snackbarHostState: SnackbarHostState,
    onUndo: (Dish) -> Unit,
    onShown: () -> Unit,
) {
    val text = stringResource(R.string.in_your_cart, dish?.name ?: "")
    val undo = stringResource(R.string.undo)
    LaunchedEffect(dish) {
        if (dish != null) {
            val result = snackbarHostState.showSnackbar(
                message = text,
                actionLabel = undo,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo(dish)
            }
            onShown()
        }
    }
    // the user left the menu: the message does not wait for him
    DisposableEffect(Unit) {
        onDispose { onShown() }
    }
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun MenuContent(
    market: Market,
    state: MenuUiState,
    orderingPaused: Boolean,
    onDish: (String) -> Unit,
    onAdd: (Dish) -> Unit,
    onFilter: (Category?) -> Unit,
    onRetry: () -> Unit,
    onMarkets: () -> Unit,
    onSettings: () -> Unit,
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
            MenuTop(
                market = market,
                onMarkets = onMarkets,
                onSettings = onSettings,
            )
            when (state) {
                MenuUiState.Loading -> MenuPlaceholder()

                MenuUiState.Failed -> Message(
                    icon = OfflineIcon,
                    color = MaterialTheme.colorScheme.error,
                    title = stringResource(R.string.menu_failed),
                    text = stringResource(R.string.menu_failed_text),
                    button = stringResource(R.string.try_again),
                    onButton = onRetry,
                )

                is MenuUiState.Menu -> DishList(
                    state = state,
                    orderingPaused = orderingPaused,
                    onDish = onDish,
                    onAdd = onAdd,
                    onFilter = onFilter,
                )
            }
        }
    }
}

// The top of the Menu screen: the sign of the app, the market and the button Settings.
@Composable
fun MenuTop(
    market: Market,
    onMarkets: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NeonText(
            text = stringResource(R.string.app_name),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.weight(1f))
        val change = stringResource(R.string.change_market, market.name)
        TextButton(
            onClick = onMarkets,
            modifier = Modifier.semantics { contentDescription = change },
        ) {
            Icon(
                imageVector = PinIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = market.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onSettings) {
            Icon(
                imageVector = SlidersIcon,
                contentDescription = stringResource(R.string.settings),
            )
        }
    }
}

// The menu: the 1st dish big (only with the chip All), the chips of the filter,
// and the other dishes as rows.
@Composable
fun DishList(
    state: MenuUiState.Menu,
    orderingPaused: Boolean,
    onDish: (String) -> Unit,
    onAdd: (Dish) -> Unit,
    onFilter: (Category?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = state.shown
    // the big dish: the 1st of the menu, when the user sees all the kinds
    val big = if (state.filter == null) {
        shown.firstOrNull()
    } else {
        null
    }
    val rows = if (big == null) {
        shown
    } else {
        shown.drop(1)
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (big != null) {
            item(key = "big") {
                BigDish(
                    dish = big,
                    orderingPaused = orderingPaused,
                    onClick = { onDish(big.id) },
                    onAdd = { onAdd(big) },
                )
            }
        }
        if (orderingPaused) {
            item(key = "paused") {
                OrderingPausedNote(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                )
            }
        }
        item(key = "filter") {
            CategoryFilter(
                categories = state.categories,
                filter = state.filter,
                onFilter = onFilter,
            )
        }
        items(rows, key = { it.id }) { dish ->
            DishRow(
                dish = dish,
                orderingPaused = orderingPaused,
                onClick = { onDish(dish.id) },
                onAdd = { onAdd(dish) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

// The dish of the day: its name as a sign in the color of its stall, and a big plate.
@Composable
fun BigDish(
    dish: Dish,
    orderingPaused: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = stallColors(dish.stall)
    // by day the name is dark: a yellow sign that is off would look brown
    val nameColor = if (isNight()) {
        colors.text
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 4.dp, bottom = 20.dp),
    ) {
        // the plate is bigger than its place: its right side is cut by the edge of the screen
        DishPlate(
            dishId = dish.id,
            stall = dish.stall,
            size = 244.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 62.dp),
        )
        Column(
            modifier = Modifier
                .padding(start = 20.dp, top = 12.dp)
                .width(190.dp),
        ) {
            NeonText(
                text = dish.name,
                color = nameColor,
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = dish.stall.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = price(dish.price),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (!orderingPaused) {
                    AddButton(
                        dish = dish,
                        onClick = onAdd,
                    )
                }
            }
        }
    }
}

// The chips of the filter: All, then a chip for each kind of dish of the menu.
@Composable
fun CategoryFilter(
    categories: List<Category>,
    filter: Category?,
    onFilter: (Category?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryChip(
            text = stringResource(R.string.all),
            selected = filter == null,
            onClick = { onFilter(null) },
        )
        for (category in categories) {
            CategoryChip(
                text = categoryName(category),
                selected = filter == category,
                onClick = { onFilter(category) },
            )
        }
    }
}

@Composable
fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = CheckIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
        modifier = modifier,
    )
}

// The name of a kind of dish, from strings.xml.
@Composable
fun categoryName(category: Category): String {
    return when (category) {
        Category.NOODLES -> stringResource(R.string.noodles)
        Category.GRILL -> stringResource(R.string.grill)
        Category.SALADS -> stringResource(R.string.salads)
        Category.SWEETS -> stringResource(R.string.sweets)
        Category.RICE -> stringResource(R.string.rice)
    }
}

// A dish of the menu as a row: its plate, its name, its stall, its price and the button Add.
@Composable
fun DishRow(
    dish: Dish,
    orderingPaused: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = stallColors(dish.stall)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        DishPlate(
            dishId = dish.id,
            stall = dish.stall,
            size = 76.dp,
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = dish.stall.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = price(dish.price),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.text,
            )
        }
        if (!orderingPaused) {
            AddButton(
                dish = dish,
                onClick = onAdd,
            )
        }
    }
}

// The button Add of a dish, in the color of its stall.
// For TalkBack it says which dish it adds: "Add Som tam to the cart".
@Composable
fun AddButton(
    dish: Dish,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val words = stringResource(R.string.add_to_the_cart, dish.name)
    LineButton(
        text = stringResource(R.string.add),
        onClick = onClick,
        color = stallColors(dish.stall).text,
        modifier = modifier.clearAndSetSemantics { contentDescription = words },
    )
}

// The menu that is on its way: grey shapes in the places of the content.
@Composable
fun MenuPlaceholder(modifier: Modifier = Modifier) {
    val grey = MaterialTheme.colorScheme.surfaceContainerHigh
    val loading = stringResource(R.string.menu_loading)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            // for TalkBack: one thing that says "The menu is loading"
            .clearAndSetSemantics { contentDescription = loading },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GreyBar(width = 140.dp, height = 28.dp)
                GreyBar(width = 80.dp, height = 28.dp)
                GreyBar(width = 120.dp, height = 28.dp)
                GreyBar(width = 110.dp, height = 14.dp)
                GreyBar(width = 130.dp, height = 44.dp)
            }
            Box(
                Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(grey)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GreyBar(width = 68.dp, height = 36.dp)
            GreyBar(width = 84.dp, height = 36.dp)
            GreyBar(width = 60.dp, height = 36.dp)
            GreyBar(width = 74.dp, height = 36.dp)
        }
        for (row in 1..4) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(grey)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GreyBar(width = 130.dp, height = 14.dp)
                    GreyBar(width = 96.dp, height = 12.dp)
                    GreyBar(width = 44.dp, height = 12.dp)
                }
                GreyBar(width = 72.dp, height = 48.dp)
            }
        }
    }
}

// A grey bar of a placeholder.
@Composable
fun GreyBar(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
    )
}
