package com.stateoftheapp.soibite.cart.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.core.ui.SoiBiteTheme
import com.stateoftheapp.soibite.satay
import com.stateoftheapp.soibite.somTam
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertTrue

// The tests of the Cart screen: what the user sees, and what a tap does.
// The ViewModel is not here: its tests are in CartViewModelTest, in the folder test.
class CartScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theEmptyCartOpensTheMenu() {
        var opened = false
        composeRule.setContent {
            SoiBiteTheme {
                CartContent(
                    state = CartUiState(loading = false, lines = emptyList()),
                    onMore = {},
                    onFewer = {},
                    onCheckout = {},
                    onMenu = { opened = true },
                )
            }
        }

        composeRule.onNodeWithText("No dishes yet").assertIsDisplayed()
        composeRule.onNodeWithText("Open the menu").performClick()

        assertTrue(opened)
    }

    @Test
    fun plusChangesTheTotalOnTheScreen() {
        openCart()

        composeRule.onNodeWithText("฿135").assertIsDisplayed()

        composeRule
            .onNodeWithContentDescription("Add one Som tam")
            .performClick()

        composeRule.onNodeWithText("฿195").assertIsDisplayed()
    }

    // Shows the cart with 2 dishes: 1 som tam and 1 satay, 60 + 75 = 135 baht.
    // After a tap on plus, the cart has 1 som tam more.
    private fun openCart() {
        var somTams by mutableStateOf(1)
        composeRule.setContent {
            SoiBiteTheme {
                CartContent(
                    state = CartUiState(
                        loading = false,
                        lines = listOf(
                            CartLine(dish = somTam, quantity = somTams, addedAt = 0),
                            CartLine(dish = satay, quantity = 1, addedAt = 1),
                        ),
                    ),
                    onMore = { somTams = somTams + 1 },
                    onFewer = {},
                    onCheckout = {},
                    onMenu = {},
                )
            }
        }
    }
}
