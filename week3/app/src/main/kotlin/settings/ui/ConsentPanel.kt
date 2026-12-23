package com.stateoftheapp.soibite.settings.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.NeonText

// The question to a new user, in a panel over the menu: may the app share his usage data?
// It says what the app sends, what the data is for, and what we never send.
// onAnswer: a tap on Share (true) or on Don't share (false).
@OptIn(ExperimentalMaterial3Api::class) // the bottom sheet of Material needs it
@Composable
fun ConsentPanel(
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalActivity.current
    ModalBottomSheet(
        // Back is not an answer: it closes the app, and the next start asks again
        onDismissRequest = { activity?.finish() },
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = false,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = null,
        properties = ModalBottomSheetProperties(shouldDismissOnClickOutside = false),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            NeonText(
                text = stringResource(R.string.consent_title),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.headlineLarge,
                heading = true,
            )
            Text(
                text = stringResource(R.string.share_usage_data_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // 2 buttons of the same size and the same look: no is as easy as yes
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LineButton(
                    text = stringResource(R.string.dont_share),
                    onClick = { onAnswer(false) },
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .fillMaxHeight(),
                )
                LineButton(
                    text = stringResource(R.string.share),
                    onClick = { onAnswer(true) },
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .fillMaxHeight(),
                )
            }
            Text(
                text = stringResource(R.string.consent_later),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
