package com.stateoftheapp.shelf.shelf.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// How the Shelf screen sorts its books.
enum class SortOrder {
    DATE_ADDED,
    TITLE,
    AUTHOR,
}

// The settings of the app, saved on the phone.
// dataStore: the file of the settings, as keys and values.
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    // The key of the sort order in the file: its value is a String.
    private val sortOrderKey = stringPreferencesKey("sort_order")

    // The sort order that the reader chose; the flow emits a new value after each change.
    val sortOrder: Flow<SortOrder> = dataStore.data
        .map { preferences ->
            val name = preferences[sortOrderKey]
            if (name == null) {
                SortOrder.DATE_ADDED
            } else {
                SortOrder.valueOf(name)
            }
        }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[sortOrderKey] = sortOrder.name
        }
    }
}
