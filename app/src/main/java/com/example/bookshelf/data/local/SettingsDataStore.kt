package com.example.bookshelf.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.bookshelf.domain.Settings
import com.example.bookshelf.domain.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private companion object{
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val HIDE_READ = booleanPreferencesKey("hide_read")
    }
    val settings: Flow<Settings> = dataStore.data.map { prefs ->
        Settings(
            sortOrder = prefs[SORT_ORDER]
                ?.let{runCatching { SortOrder.valueOf(it) }.getOrNull()}
                ?: SortOrder.BY_DATE,
            hideRead = prefs[HIDE_READ]?: false,
        )
    }

    suspend fun setSortOrder(order: SortOrder){
        dataStore.edit { it [SORT_ORDER] = order.name}
    }
    suspend fun setHideRead(hide: Boolean){
        dataStore.edit {it[HIDE_READ] = hide }
    }

}