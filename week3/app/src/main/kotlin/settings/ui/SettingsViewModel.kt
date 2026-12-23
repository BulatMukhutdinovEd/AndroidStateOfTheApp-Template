package com.stateoftheapp.soibite.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.settings.data.SettingsRepository
import com.stateoftheapp.soibite.settings.data.Theme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the Settings screen shows.
data class SettingsUiState(
    val theme: Theme = Theme.SYSTEM,
)

// The ViewModel of the Settings screen.
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.theme
        .map { theme -> SettingsUiState(theme = theme) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    // A tap on a button of the theme.
    fun setTheme(theme: Theme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }
}
