package com.stateoftheapp.soibite.order.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.NeonRing
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.ScreenTitle
import com.stateoftheapp.soibite.core.ui.price
import com.stateoftheapp.soibite.order.data.Order

// The screen of one order as it looks.
// order: the order of the screen; null: it is not read yet, and the screen shows only its title.
// ready: the kitchen finished it, so the sign is on. waiting: the user wants a notification.
@Composable
fun OrderContent(
    order: Order?,
    ready: Boolean,
    waiting: Boolean,
    onNotify: () -> Unit,
    onAgain: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTitle(
                text = if (ready) {
                    stringResource(R.string.food_is_ready)
                } else {
                    stringResource(R.string.order_placed)
                },
            )
            if (order != null) {
                Spacer(Modifier.height(16.dp))
                val words = if (ready) {
                    stringResource(R.string.order_number_ready, order.order.number)
                } else {
                    stringResource(R.string.order_number_preparing, order.order.number)
                }
                NeonRing(
                    color = if (ready) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    size = 228.dp,
                    // for TalkBack: the 3 texts of the ring as one sentence
                    modifier = Modifier.clearAndSetSemantics { contentDescription = words },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.order),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        NeonText(
                            text = order.order.number.toString(),
                            color = if (ready) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 92.sp),
                        )
                        Text(
                            text = if (ready) {
                                stringResource(R.string.ready)
                            } else {
                                stringResource(R.string.preparing)
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.pay_at_the_counter, price(order.order.total)),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                if (!ready) {
                    Spacer(Modifier.height(20.dp))
                    NotifyMe(
                        number = order.order.number,
                        waiting = waiting,
                        notifyWhenReady = onNotify,
                    )
                }
                if (ready) {
                    Spacer(Modifier.height(20.dp))
                    LineButton(
                        text = stringResource(R.string.order_again),
                        onClick = onAgain,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Spacer(Modifier.height(20.dp))
                LineButton(
                    text = stringResource(R.string.order_more),
                    onClick = onMenu,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
