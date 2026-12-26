package com.stateoftheapp.soibite.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posthog.PostHog
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.settings.data.SettingsRepository
import com.stateoftheapp.soibite.settings.data.Theme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the whole app needs to draw itself.
data class MainUiState(
    // true: the settings are not read yet.
    val loading: Boolean = true,
    val theme: Theme = Theme.DARK,
    // The market of the user; null: he did not choose a market yet.
    val market: Market? = null,
    // How many dishes the cart has.
    val inCart: Int = 0,
)

// The ViewModel of the whole app: the theme, the market and the number on the tab Cart.
class MainViewModel(
    private val settingsRepository: SettingsRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.theme,
        settingsRepository.market,
        cartRepository.lines,
    ) { theme, market, lines ->
        MainUiState(
            loading = false,
            theme = theme,
            market = market,
            inCart = lines.sumOf { it.quantity },
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(),
        )

    // The user chose a market. The dishes of another market leave the cart.
    fun choose(market: Market) {
        // TODO(step 3): Tell PostHog to add 1 property to each next event:
        //  its name is market, its value is the name of the market that the user chose.
        //  Hint: PostHog.register(key = "…", value = …)
        //  Done when: you run the app, tap the name of the market at the top of the menu,
        //  choose a market and tap Add, and after a few minutes the new event add_to_cart
        //  in Activity of your project shows market with the name of this market.

        viewModelScope.launch {
            if (market != uiState.value.market) {
                cartRepository.clear()
            }
            settingsRepository.setMarket(market)
        }
    }
}
