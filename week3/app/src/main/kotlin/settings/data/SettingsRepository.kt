package com.stateoftheapp.soibite.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.market.data.markets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// The theme of the app: as the phone says, or always light, or always dark.
enum class Theme {
    SYSTEM,
    LIGHT,
    DARK,
}

// The settings of the app, saved on the phone.
// dataStore: the file of the settings, as keys and values.
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    // The keys of the settings in the file: the value of each is a String.
    private val themeKey = stringPreferencesKey("theme")
    private val marketKey = stringPreferencesKey("market")

    // The theme that the user chose, and dark until he chooses;
    // the flow emits a new value after each change.
    val theme: Flow<Theme> = dataStore.data
        .map { preferences ->
            val name = preferences[themeKey]
            if (name == null) {
                Theme.DARK
            } else {
                Theme.valueOf(name)
            }
        }

    // The market where the user eats; null: he did not choose a market yet.
    val market: Flow<Market?> = dataStore.data
        .map { preferences ->
            val id = preferences[marketKey]
            markets.find { it.id == id }
        }

    suspend fun setTheme(theme: Theme) {
        dataStore.edit { preferences ->
            preferences[themeKey] = theme.name
        }
    }

    suspend fun setMarket(market: Market) {
        dataStore.edit { preferences ->
            preferences[marketKey] = market.id
        }
    }
}
