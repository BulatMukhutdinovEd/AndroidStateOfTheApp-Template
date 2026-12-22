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

    // TODO(step 13): Keep the sort order in DataStore.
    //  Add a private property sortOrderKey: a key of a String value with the name "sort_order".
    //  sortOrder reads the value of this key from dataStore.data:
    //  no value gives SortOrder.DATE_ADDED, a name gives the SortOrder with this name.
    //  setSortOrder writes the name of its sortOrder under this key.
    //  Hint: stringPreferencesKey("…") makes a key.
    //  dataStore.data.map { preferences -> … preferences[key] … } reads a value; null: no value.
    //  dataStore.edit { preferences -> preferences[key] = … } writes a value.
    //  SortOrder.TITLE.name is "TITLE", and SortOrder.valueOf("TITLE") is SortOrder.TITLE.
    //  Done when: pick Title in the menu Sort by: the button says Title,
    //  and it still says Title after you close the app in Overview and open it again.
    //  The list is not sorted yet: step 14 sorts it.
    val sortOrder: Flow<SortOrder> = flowOf(SortOrder.DATE_ADDED)

    suspend fun setSortOrder(sortOrder: SortOrder) {
    }
}
