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

    // TODO(step 5), part 2: Write a test: a tap on plus logs the event add_to_cart 1 time.
    //  Call the function more of viewModel with the ready line: 2 som tam. Plus adds 1 more.
    //  Then check that analytics.events is a list with 1 event, AppEvent.AddToCart:
    //  the id of som tam, the quantity 1 (only the new dish) and the value 60 (its price).
    //  Name the test plusLogsAddToCart. It needs no runTest.
    //  Hint: assertEquals can compare 2 lists: listOf(…) and analytics.events.
    //  Look at: AddToCart in AppEvent.kt, it has the names of the parameters.
    //  Done when: your test is green.

    @Test
    fun theStateHasTheTotal() = runTest {
        repository.add(dish = satay, quantity = 1)

        viewModel.uiState.test {
            assertEquals(expected = 75, actual = awaitItem().total)
        }
    }

    // TODO(step 6): Write a test: after a tap on plus, the total grows.
    //  Put 2 som tam into the cart with repository.restore(line).
    //  Read uiState with the function test, and check that the 1st total is 120.
    //  Then, in the same block, call more with the line and check that the next total is 180.
    //  Name the test plusChangesTheTotal.
    //  Hint: each call of awaitItem waits for the next state.
    //  Look at: the test theStateHasTheTotal above.
    //  Done when: all the tests of CartViewModelTest are green.
}
