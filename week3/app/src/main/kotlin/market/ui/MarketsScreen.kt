package com.stateoftheapp.soibite.market.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.ui.BackIcon
import com.stateoftheapp.soibite.core.ui.NeonText
import com.stateoftheapp.soibite.core.ui.NextIcon
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.PinIcon
import com.stateoftheapp.soibite.core.ui.SectionTitle
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.market.data.markets

// The list of the markets: the 1st screen of a new user, and the screen where he changes it.
// onMarket: a tap on a market. onScan: open the scanner.
// onBack: a tap on Back; null: the screen has no button Back.
@Composable
fun MarketsScreen(
    onMarket: (Market) -> Unit,
    onScan: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = BackIcon,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                }
                NeonText(
                    text = stringResource(R.string.app_name),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            Spacer(Modifier.height(40.dp))
            NeonText(
                text = stringResource(R.string.markets_title),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.displaySmall,
                heading = true,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.markets_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            ScanCode(
                openScanner = onScan,
                onMarket = onMarket,
            )
            Spacer(Modifier.height(28.dp))
            SectionTitle(text = stringResource(R.string.or_choose_your_market))
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (market in markets) {
                    MarketRow(
                        market = market,
                        onClick = { onMarket(market) },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// A market of the list: its name and how many stalls it has.
@Composable
fun MarketRow(
    market: Market,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = PinIcon,
                contentDescription = null,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = market.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.stalls,
                        market.stalls.size,
                        market.stalls.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = NextIcon,
                contentDescription = null,
            )
        }
    }
}
