package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.books.presentation.BooksScreen
import com.example.books.presentation.BooksViewModel
import com.example.bookshelf.ui.theme.BookshelfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as BookShelfApp
        val apiKey = BuildConfig.BOOKS_API_KEY.ifBlank { "" }

        setContent {
            BookshelfTheme {
                val appComponent =
                    app.appComponent
                val booksDependencies = appComponent.booksDependencies
                val booksComponent = DaggerBookssComponent.factory.create(booksDependencies)
                val viewModel: BooksViewModel = daggerViewModel { booksComponent.viewModel }
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                BooksScreen(state = uiState, onEvent = viewModel::onEvent)
            }
        }
    }
}
