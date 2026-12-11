package com.example.bookshelf.domain

import kotlinx.coroutines.flow.Flow


interface SettingsRepository {
    fun observeSettings(): Flow<Settings>
    suspend fun setSortOrder(order: SortOrder)
    suspend fun setHideRead(hide: Boolean)
}