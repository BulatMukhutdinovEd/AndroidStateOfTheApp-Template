package com.stateoftheapp.soibite.core.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import com.stateoftheapp.soibite.menu.ui.MenuScreen
import com.stateoftheapp.soibite.order.ui.OrderScreen
import com.stateoftheapp.soibite.order.ui.OrdersScreen
import com.stateoftheapp.soibite.settings.ui.InspectorScreen
import com.stateoftheapp.soibite.settings.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoiBiteApp()
        }
    }
}

// The whole app: its theme, then the list of the markets or the screens of the chosen market.
@Composable
fun SoiBiteApp(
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
    SoiBiteTheme(theme = state.theme) {
        if (state.loading) {
            // the settings come in a moment: until then only the background
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
        } else {
            Screens(
                market = state.market,
                inCart = state.inCart,
                onMarket = { viewModel.choose(it) },
            )
        }
    }
}

// The screens of SoiBite and the way between them.
// market: the market of the user; null: he did not choose one yet, so he sees the list of markets.
// inCart: how many dishes the cart has. onMarket: the user chose a market.
// analytics: the analytics of the app, from its container.
@Composable
fun Screens(
    market: Market?,
    inCart: Int,
    onMarket: (Market) -> Unit,
    analytics: Analytics = appContainer().analytics,
) {
    val navigationState = rememberNavigationState(
        startTab = MenuKey,
        tabs = setOf(MenuKey, CartKey, OrdersKey),
    )
    val navigator = remember { Navigator(navigationState) }
    // the key of the screen that the user sees now
    val key = if (market == null) {
        MarketsKey
    } else {
        navigationState.current()
    }

    // TODO(step 8): Log the event AppEvent.ScreenView each time the user sees another screen.
    //  Use LaunchedEffect with the key of the screen as its key.
    //  The name of the screen is screenName(key).
    //  Then, in SoiBiteApplication.kt, set captureScreenViews of the config to false.
    //  Done when: you run the app, open Settings, then the Event inspector,
    //  and it has 3 lines screen_view, the newest first: Event inspector, Settings, Menu.

    // TODO(step 9): After a configuration change, the same screen must not be logged again.
    //  Keep the key of the screen that was logged last in rememberSaveable, as a String.
    //  It starts as an empty String, and the String of a key is key.toString().
    //  Change the LaunchedEffect of step 8: log the event only when the key of the screen
    //  is not the saved one, and then save the key.
    //  Done when: you open the Event inspector and turn the phone to its side:
    //  the list gets no new line.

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
        if (market == null) {
            MarketsScreen(
                onMarket = onMarket,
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
