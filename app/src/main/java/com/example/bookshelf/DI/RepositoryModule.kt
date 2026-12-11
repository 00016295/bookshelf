package com.example.bookshelf.DI

import com.example.bookshelf.data.local.BookRepositoryImpl
import com.example.bookshelf.data.local.SettingRepositoryImpl
import com.example.bookshelf.domain.BookRepository
import com.example.bookshelf.domain.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingRepositoryImpl): SettingsRepository
}