package com.stateoftheapp.soibite.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.soibite.AppContainer
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.LoggedEvent
import com.stateoftheapp.soibite.core.ui.CheckIcon
import com.stateoftheapp.soibite.core.ui.InfoIcon
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.TopRow
import kotlinx.coroutines.flow.StateFlow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// The ViewModel of the Event inspector.
class InspectorViewModel(
    analytics: Analytics,
) : ViewModel() {

    // The events that the app logged since it started, the newest first.
    val events: StateFlow<List<LoggedEvent>> = analytics.logged

    // true: the user lets the app share his events with PostHog.
    val shared: StateFlow<Boolean> = analytics.shared
}

// The Event inspector: the events that this phone logged, the newest first.
// It is a tool for us, the developers: only the debug build has it.
// onBack: a tap on Back.
@Composable
fun InspectorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: InspectorViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                InspectorViewModel(
                    analytics = container.analytics,
                )
            }
        },
    ),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val shared by viewModel.shared.collectAsStateWithLifecycle()
    InspectorContent(
        events = events,
        shared = shared,
        onBack = onBack,
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun InspectorContent(
    events: List<LoggedEvent>,
    shared: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            TopRow(
                title = stringResource(R.string.event_inspector),
                onBack = onBack,
            )
            SharedBanner(
                shared = shared,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            if (events.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_events),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            ) {
                items(events) { line ->
                    EventRow(line = line)
                    HorizontalDivider()
                }
            }
        }
    }
}

// The banner of the Event inspector: where the events of the list go.
@Composable
fun SharedBanner(shared: Boolean, modifier: Modifier = Modifier) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (shared) {
                    CheckIcon
                } else {
                    InfoIcon
                },
                contentDescription = null,
            )
            Column {
                Text(
                    text = if (shared) {
                        stringResource(R.string.shared_title)
                    } else {
                        stringResource(R.string.not_shared_title)
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = if (shared) {
                        stringResource(R.string.shared_text)
                    } else {
                        stringResource(R.string.not_shared_text)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// A line of the Event inspector: when, the name of the event, and its properties.
@Composable
fun EventRow(line: LoggedEvent, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = clock(line.time),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column {
            Text(
                text = line.event.name,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = line.event.properties
                    .map { (name, value) -> "$name $value" }
                    .joinToString(separator = " · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// The time of the day as a text: "19:40:12".
// millis: the milliseconds since the start of 1970.
fun clock(millis: Long): String {
    val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault()).format(time)
}
