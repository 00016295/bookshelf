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
        val apiKey = "" // ваш ключ X-API-Key (лучше подставлять из BuildConfig / local.properties)

        setContent {
            BookshelfTheme {
                val booksComponent = remember {
                    app.appComponent.booksComponentFactory().create(applicationContext, apiKey)
                }
                val viewModel: BooksViewModel = viewModel(
                    factory = remember(booksComponent) {
                        BooksViewModel.Factory(
                            repository = booksComponent.repository(),
                            prefs = booksComponent.preferences(),
                        )
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                BooksScreen(state = uiState, onEvent = viewModel::onEvent)
            }
        }
    }
}
