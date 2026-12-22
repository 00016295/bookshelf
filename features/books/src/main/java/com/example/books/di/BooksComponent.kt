package com.example.books.di

import android.content.Context
import com.example.books.data.BooksRepository
import com.example.books.data.local.BooksPreferencesDataStore
import dagger.BindsInstance
import dagger.Subcomponent

@Subcomponent(modules = [BooksModule::class])
interface BooksComponent {
    fun repository(): BooksRepository
    fun preferences(): BooksPreferencesDataStore

    @Subcomponent.Factory
    interface Factory {
        fun create(
            @BindsInstance context: Context,
            @BindsInstance apiKey: String,
        ): BooksComponent
    }
}
