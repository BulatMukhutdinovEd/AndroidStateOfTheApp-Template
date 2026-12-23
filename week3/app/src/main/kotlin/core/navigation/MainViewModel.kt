package com.stateoftheapp.soibite.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.core.analytics.Analytics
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
    // true: the user answered the question Share usage data?
    val answered: Boolean = false,
    // The market of the user; null: he did not choose a market yet.
    val market: Market? = null,
    // How many dishes the cart has.
    val inCart: Int = 0,
)

// The ViewModel of the whole app: the theme, the market and the number on the tab Cart.
class MainViewModel(
    private val settingsRepository: SettingsRepository,
    private val cartRepository: CartRepository,
    private val analytics: Analytics,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.theme,
        settingsRepository.answered,
        settingsRepository.market,
        cartRepository.lines,
    ) { theme, answered, market, lines ->
        MainUiState(
            loading = false,
            theme = theme,
            answered = answered,
            market = market,
            inCart = lines.sumOf { it.quantity },
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(),
        )

    // The user answered the question Share usage data?
    fun answer(share: Boolean) {
        analytics.setShared(share)
        viewModelScope.launch {
            settingsRepository.setAnswered()
        }
    }

    // The user chose a market. The dishes of another market leave the cart.
    fun choose(market: Market) {
        // each next event says the market of the user
        analytics.setMarket(name = market.name)
        viewModelScope.launch {
            if (market != uiState.value.market) {
                cartRepository.clear()
            }
            settingsRepository.setMarket(market)
        }
    }
}
