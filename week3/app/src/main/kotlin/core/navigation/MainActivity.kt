package com.stateoftheapp.soibite.core.navigation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.stateoftheapp.soibite.AppContainer
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.cart.ui.CartScreen
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.checkout.ui.CheckoutScreen
import com.stateoftheapp.soibite.core.ui.SoiBiteBar
import com.stateoftheapp.soibite.core.ui.SoiBiteTheme
import com.stateoftheapp.soibite.dish.ui.DishScreen
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.market.ui.MarketsScreen
import com.stateoftheapp.soibite.market.ui.ScanScreen
import com.stateoftheapp.soibite.menu.ui.MenuScreen
import com.stateoftheapp.soibite.order.ui.OrderScreen
import com.stateoftheapp.soibite.order.ui.OrdersScreen
import com.stateoftheapp.soibite.settings.ui.ConsentPanel
import com.stateoftheapp.soibite.settings.ui.InspectorScreen
import com.stateoftheapp.soibite.settings.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    // The order of the notification that the user tapped; null: there is none.
    private var orderToOpen by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoiBiteApp(
                orderToOpen = orderToOpen,
                onOrderOpened = { orderToOpen = null },
            )
        }
        // after a configuration change the order is open already
        if (savedInstanceState == null) {
            readOrder(intent)
        }
    }

    // Android calls this when the app is open and the user taps a notification.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readOrder(intent)
    }

    private fun readOrder(intent: Intent) {
        if (intent.hasExtra(ORDER_ID)) {
            orderToOpen = intent.getLongExtra(ORDER_ID, 0)
        }
    }

    companion object {
        // The name of the id of the order in the intent of a notification.
        const val ORDER_ID = "order_id"
    }
}

// The whole app: its theme, then the list of the markets or the screens of the chosen market.
// Over the 1st menu of a new user, the panel Share usage data? stays until he answers it.
@Composable
fun SoiBiteApp(
    orderToOpen: Long?,
    onOrderOpened: () -> Unit,
    container: AppContainer = appContainer(),
    viewModel: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    settingsRepository = container.settingsRepository,
                    cartRepository = container.cartRepository,
                    analytics = container.analytics,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val market = state.market
    // each time the user comes back to the app, it asks PostHog for the flags again
    LifecycleStartEffect(Unit) {
        container.flags.reload()
        onStopOrDispose { }
    }
    SoiBiteTheme(theme = state.theme) {
        if (state.loading) {
            // the settings come in a moment: until then only the background
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
        } else {
            // true: the user is on the menu, but he did not answer the question yet
            val asking = market != null && !state.answered
            Screens(
                market = state.market,
                inCart = state.inCart,
                asking = asking,
                orderToOpen = orderToOpen,
                onOrderOpened = onOrderOpened,
                onMarket = { viewModel.choose(it) },
            )
            if (asking) {
                ConsentPanel(
                    onAnswer = { share -> viewModel.answer(share) },
                )
            }
        }
    }
}

// The screens of SoiBite and the way between them.
// market: the market of the user; null: he did not choose one yet, so he sees the list of markets.
// inCart: how many dishes the cart has. onMarket: the user chose a market.
// asking: the panel Share usage data? is over the menu.
// analytics: the analytics of the app, from its container.
@Composable
fun Screens(
    market: Market?,
    inCart: Int,
    asking: Boolean,
    orderToOpen: Long?,
    onOrderOpened: () -> Unit,
    onMarket: (Market) -> Unit,
    analytics: Analytics = appContainer().analytics,
) {
    val navigationState = rememberNavigationState(
        startTab = MenuKey,
        tabs = setOf(MenuKey, CartKey, OrdersKey),
    )
    val navigator = remember { Navigator(navigationState) }
    // true: a new user, who has no market yet, opened the scanner
    var scanning by rememberSaveable { mutableStateOf(false) }

    // a tap on a notification opens its order
    LaunchedEffect(orderToOpen) {
        if (orderToOpen != null && market != null) {
            navigator.navigate(OrdersKey)
            if (navigationState.current() != OrderKey(orderToOpen)) {
                navigator.navigate(OrderKey(orderToOpen))
            }
            onOrderOpened()
        }
    }

    // the key of the screen that the user sees now
    val key = if (market == null && scanning) {
        ScanKey
    } else if (market == null) {
        MarketsKey
    } else {
        navigationState.current()
    }

    // The key of the screen that is logged. rememberSaveable keeps it over a configuration change.
    var loggedKey by rememberSaveable { mutableStateOf("") }
    // a new key: the user sees another screen. The menu under the panel is logged after his answer.
    LaunchedEffect(key, asking) {
        if (!asking && key.toString() != loggedKey) {
            analytics.log(
                AppEvent.ScreenView(screenName = screenName(key))
            )
            loggedKey = key.toString()
        }
    }

    Scaffold(
        bottomBar = {
            // the bar is on the 3 tabs and on the screen of an order
            if (key == navigationState.tab || key is OrderKey) {
                SoiBiteBar(
                    selected = navigationState.tab,
                    inCart = inCart,
                    onSelect = { tab -> navigator.navigate(tab) },
                )
            }
        },
    ) { innerPadding ->
        if (market == null && scanning) {
            BackHandler { scanning = false }
            ScanScreen(
                onMarket = onMarket,
                onBack = { scanning = false },
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        } else if (market == null) {
            MarketsScreen(
                onMarket = onMarket,
                onScan = { scanning = true },
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        } else {
            NavDisplay(
                entries = navigationState.toEntries(
                    entryProvider = entryProvider {
                        entry<MenuKey> {
                            MenuScreen(
                                market = market,
                                onDish = { id -> navigator.navigate(DishKey(id)) },
                                onMarkets = { navigator.navigate(MarketsKey) },
                                onSettings = { navigator.navigate(SettingsKey) },
                            )
                        }
                        entry<CartKey> {
                            CartScreen(
                                onCheckout = { navigator.navigate(CheckoutKey) },
                                onMenu = { navigator.navigate(MenuKey) },
                            )
                        }
                        entry<OrdersKey> {
                            OrdersScreen(
                                onOrder = { id -> navigator.navigate(OrderKey(id)) },
                                onMenu = { navigator.navigate(MenuKey) },
                            )
                        }
                        entry<DishKey> { key ->
                            DishScreen(
                                id = key.id,
                                onBack = { navigator.goBack() },
                            )
                        }
                        entry<CheckoutKey> {
                            CheckoutScreen(
                                market = market,
                                onBack = { navigator.goBack() },
                                onPlaced = { id ->
                                    // Checkout closes, and the new order opens on the tab Orders
                                    navigator.goBack()
                                    navigator.navigate(OrdersKey)
                                    navigator.navigate(OrderKey(id))
                                },
                            )
                        }
                        entry<OrderKey> { key ->
                            OrderScreen(
                                id = key.id,
                                onMenu = {
                                    navigator.goBack()
                                    navigator.navigate(MenuKey)
                                },
                            )
                        }
                        entry<MarketsKey> {
                            MarketsScreen(
                                onMarket = { chosen ->
                                    onMarket(chosen)
                                    navigator.goBack()
                                },
                                onScan = { navigator.navigate(ScanKey) },
                                onBack = { navigator.goBack() },
                            )
                        }
                        entry<ScanKey> {
                            ScanScreen(
                                onMarket = { chosen ->
                                    onMarket(chosen)
                                    // the scanner closes, and the list of the markets under it
                                    navigator.goBack()
                                    navigator.goBack()
                                },
                                onBack = { navigator.goBack() },
                            )
                        }
                        entry<SettingsKey> {
                            SettingsScreen(
                                onBack = { navigator.goBack() },
                                onInspector = { navigator.navigate(InspectorKey) },
                            )
                        }
                        entry<InspectorKey> {
                            InspectorScreen(
                                onBack = { navigator.goBack() },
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
}
