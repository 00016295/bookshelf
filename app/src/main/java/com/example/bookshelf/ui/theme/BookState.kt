package com.example.bookshelf.ui.theme

import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.Settings

data class BookState(
    val books: List<Book> = emptyList(),
    val settings: Settings = Settings(),
)
