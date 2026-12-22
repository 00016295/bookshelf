package com.example.bookshelf

import com.example.books.di.BooksComponent
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component
interface AppComponent {
    fun booksComponentFactory(): BooksComponent.Factory
}
