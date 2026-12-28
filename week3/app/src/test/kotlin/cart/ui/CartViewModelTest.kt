package com.stateoftheapp.soibite.cart.ui

import app.cash.turbine.test
import com.stateoftheapp.soibite.FakeAnalytics
import com.stateoftheapp.soibite.FakeCartDao
import com.stateoftheapp.soibite.MainDispatcherRule
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.satay
import com.stateoftheapp.soibite.somTam
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

class CartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = CartRepository(dao = FakeCartDao())
    private val analytics = FakeAnalytics()

    // A line of the cart: 2 som tam.
    private val line = CartLine(dish = somTam, quantity = 2, addedAt = 0)

    // A new ViewModel for each test. JUnit makes a new CartViewModelTest for each test.
    // lazy: it is made at its 1st use, after the rule made the main thread.
    private val viewModel by lazy {
        CartViewModel(
            cartRepository = repository,
            analytics = analytics,
        )
    }

    @Test
    fun plusLogsAddToCart() {
        viewModel.more(line)

        val expected = listOf(
            AppEvent.AddToCart(
                itemId = line.dish.id,
                quantity = 1,
                value = line.dish.price,
            )
        )

        assertEquals(expected, analytics.events)
    }

    @Test
    fun theStateHasTheTotal() = runTest {
        repository.add(dish = satay, quantity = 1)

        viewModel.uiState.test {
            assertEquals(expected = 75, actual = awaitItem().total)
        }
    }

    @Test
    fun plusChangesTheTotal() = runTest {
        repository.restore(line)

        viewModel.uiState.test {
            assertEquals(expected = 120, actual = awaitItem().total)

            viewModel.more(line)

            assertEquals(expected = 180, actual = awaitItem().total)
        }
    }
}
