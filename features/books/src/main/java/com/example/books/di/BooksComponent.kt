package com.example.books.di

import android.content.Context
import com.example.books.data.BooksRepository
import com.example.books.data.local.BooksPreferencesDataStore
import com.example.books.presentation.BooksViewModel
import dagger.BindsInstance
import dagger.Component
import dagger.Subcomponent

@Component(modules = [BooksModule::class], dependencies = [BookDependencies::class])
interface BooksComponent {
    val viewModel: BooksViewModel

    @Component.Factory
    interface Factory {
        fun create(
            @BindsInstance context: Context,
            @BindsInstance apiKey: String,
        ): BooksComponent
    }
}
