package com.example.bookshelf.data.local

import com.example.bookshelf.domain.Settings
import com.example.bookshelf.domain.SettingsRepository
import com.example.bookshelf.domain.SortOrder
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingRepositoryImpl @Inject constructor(
    private val dataSource: SettingsDataSource,
): SettingsRepository{
    override fun observeSettings(): Flow<Settings> = dataSource.settings
    override suspend fun setSortOrder(order: SortOrder) = dataSource.setSortOrder(order)
    override suspend fun setHideRead(hide: Boolean) = dataSource.setHideRead(hide)

}