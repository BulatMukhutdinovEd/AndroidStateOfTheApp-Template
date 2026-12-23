package com.stateoftheapp.soibite.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stateoftheapp.soibite.AppContainer
import com.stateoftheapp.soibite.BuildConfig
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.core.ui.NextIcon
import com.stateoftheapp.soibite.core.ui.Panel
import com.stateoftheapp.soibite.core.ui.SectionTitle
import com.stateoftheapp.soibite.core.ui.TopRow
import com.stateoftheapp.soibite.settings.data.Theme

// The Settings screen.
// onBack: a tap on Back. onInspector: a tap on Event inspector.
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onInspector: () -> Unit,
    modifier: Modifier = Modifier,
    container: AppContainer = appContainer(),
    viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    settingsRepository = container.settingsRepository,
                    analytics = container.analytics,
                )
            }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onBack = onBack,
        onTheme = { viewModel.setTheme(it) },
        onShared = { viewModel.setShared(it) },
        onInspector = onInspector,
        modifier = modifier,
    )
}

// The screen as it looks: it shows what it gets and passes its events up.
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onTheme: (Theme) -> Unit,
    onShared: (Boolean) -> Unit,
    onInspector: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            TopRow(
                title = stringResource(R.string.settings),
                onBack = onBack,
            )
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionTitle(stringResource(R.string.theme))
                ThemeGroup(
                    theme = state.theme,
                    onTheme = onTheme,
                )
                Spacer(Modifier.height(12.dp))
                SectionTitle(stringResource(R.string.privacy))
                ShareRow(
                    shared = state.shared,
                    onShared = onShared,
                )
                // the tools of the developers are not in the build for the users
                if (BuildConfig.DEBUG) {
                    Spacer(Modifier.height(12.dp))
                    SectionTitle(stringResource(R.string.debug_build))
                    InspectorRow(onClick = onInspector)
                }
            }
        }
    }
}

// The switch Share usage data: what the app sends, what the data is for, and what we never send.
// The whole row is the switch: a tap anywhere on it changes the choice.
@Composable
fun ShareRow(
    shared: Boolean,
    onShared: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .toggleable(
                    value = shared,
                    role = Role.Switch,
                    onValueChange = onShared,
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.share_usage_data),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.share_usage_data_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // the row takes the taps, so the switch itself has no onCheckedChange
            Switch(
                checked = shared,
                onCheckedChange = null,
            )
        }
    }
}

// The row that opens the Event inspector.
@Composable
fun InspectorRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Panel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.event_inspector),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.event_inspector_text),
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

// The 3 buttons of the theme: a connected button group, 1 of the 3 is chosen.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeGroup(
    theme: Theme,
    onTheme: (Theme) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // for TalkBack: these buttons are one group of options
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        for (item in Theme.entries) {
            ToggleButton(
                checked = item == theme,
                onCheckedChange = { onTheme(item) },
                shapes = themeShapes(item),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    // for TalkBack: 1 choice of a few, not a check box
                    .semantics { role = Role.RadioButton },
            ) {
                Text(
                    text = themeName(item),
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

// The shapes of the buttons of a connected group:
// round at the ends of the row, small corners inside.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun themeShapes(theme: Theme): ToggleButtonShapes {
    return when (theme) {
        Theme.SYSTEM -> ButtonGroupDefaults.connectedLeadingButtonShapes()
        Theme.LIGHT -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        Theme.DARK -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    }
}

// The name of a theme, from strings.xml.
@Composable
fun themeName(theme: Theme): String {
    return when (theme) {
        Theme.SYSTEM -> stringResource(R.string.theme_system)
        Theme.LIGHT -> stringResource(R.string.theme_light)
        Theme.DARK -> stringResource(R.string.theme_dark)
    }
}
