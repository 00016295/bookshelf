package com.example.books.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.books.model.BooksSortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.booksDataStore by preferencesDataStore(name = "books_prefs")

class BooksPreferencesDataStore(private val context: Context) {
    private object Keys {
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val ONLY_UNREAD = booleanPreferencesKey("only_unread")
    }

    val sortOrder: Flow<BooksSortOrder> = context.booksDataStore.data.map { prefs ->
        prefs[Keys.SORT_ORDER]?.let { runCatching { BooksSortOrder.valueOf(it) }.getOrNull() }
            ?: BooksSortOrder.CREATED_DESC
    }

    val onlyUnread: Flow<Boolean> = context.booksDataStore.data.map { prefs ->
        prefs[Keys.ONLY_UNREAD] ?: false
    }

    suspend fun setSortOrder(order: BooksSortOrder) {
        context.booksDataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setOnlyUnread(enabled: Boolean) {
        context.booksDataStore.edit { it[Keys.ONLY_UNREAD] = enabled }
    }
}
