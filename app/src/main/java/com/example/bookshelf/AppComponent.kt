package com.example.bookshelf

import android.app.Application
import android.content.Context
import com.example.books.di.BookDependencies
import com.example.books.di.BooksComponent
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component
interface AppComponent {
    val booksDependencies: BookDependencies

    @Component.Factory
    interface Factory {
        fun create(
            @BindsInstance application: Application
        ): AppComponent
    }
}
