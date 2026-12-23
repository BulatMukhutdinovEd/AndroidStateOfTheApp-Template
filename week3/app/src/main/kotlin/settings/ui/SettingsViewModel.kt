package com.stateoftheapp.soibite.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.settings.data.SettingsRepository
import com.stateoftheapp.soibite.settings.data.Theme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the Settings screen shows.
data class SettingsUiState(
    val theme: Theme = Theme.DARK,
    // true: the user lets the app share his events with PostHog.
    val shared: Boolean = false,
)

// The ViewModel of the Settings screen.
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val analytics: Analytics,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.theme,
        analytics.shared,
    ) { theme, shared ->
        SettingsUiState(
            theme = theme,
            shared = shared,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    // The user moved the switch Share usage data.
    fun setShared(shared: Boolean) {
        analytics.setShared(shared)
    }

    // A tap on a button of the theme.
    fun setTheme(theme: Theme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }
}
