package com.stateoftheapp.soibite.core.ui

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation3.runtime.NavKey
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.navigation.CartKey
import com.stateoftheapp.soibite.core.navigation.MenuKey
import com.stateoftheapp.soibite.core.navigation.OrdersKey

// The bar of the 3 tabs of SoiBite: one item for each tab of the list tabs at the end of this file.
// selected: the key of the open tab. onSelect: a tap on a tab, with the key of this tab.
// inCart: how many dishes the cart has; the tab Cart shows this number.
@Composable
fun SoiBiteBar(
    selected: NavKey,
    inCart: Int,
    onSelect: (NavKey) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        for (tab in tabs) {
            // for TalkBack: "Cart, 3 dishes", not only the number
            val cartWords = pluralStringResource(R.plurals.cart_with_dishes, inCart, inCart)
            NavigationBarItem(
                selected = selected == tab.key,
                onClick = { onSelect(tab.key) },
                icon = {
                    if (tab.key == CartKey && inCart > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                ) {
                                    Text(
                                        text = inCart.toString(),
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            },
                            modifier = Modifier.semantics { contentDescription = cartWords },
                        ) {
                            Icon(tab.icon, contentDescription = null)
                        }
                    } else {
                        Icon(tab.icon, contentDescription = null)
                    }
                },
                label = { Text(stringResource(tab.label)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}

// A tab of the bar: the key of its screen, the id of its label in strings.xml, and its icon.
data class Tab(
    val key: NavKey,
    val label: Int,
    val icon: ImageVector,
)

// The 3 tabs of SoiBite, in the order of the bar.
val tabs = listOf(
    Tab(
        key = MenuKey,
        label = R.string.tab_menu,
        icon = BowlIcon,
    ),
    Tab(
        key = CartKey,
        label = R.string.tab_cart,
        icon = BagIcon,
    ),
    Tab(
        key = OrdersKey,
        label = R.string.tab_orders,
        icon = ReceiptIcon,
    ),
)
