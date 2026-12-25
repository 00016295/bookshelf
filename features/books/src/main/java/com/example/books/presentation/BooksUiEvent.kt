package com.example.books.presentation

import com.example.books.model.Book
import com.example.books.model.BooksSortOrder


sealed interface BooksUiEvent {
    data object Refresh : BooksUiEvent
    data object OpenCreateDialog : BooksUiEvent
    data class OpenEditDialog(val book: Book) : BooksUiEvent
    data object DismissDialog : BooksUiEvent
    data class SaveBook(val title: String, val author: String, val isRead: Boolean) : BooksUiEvent
    data class ToggleRead(val book: Book) : BooksUiEvent
    data class DeleteBook(val book: Book) : BooksUiEvent
    data class ChangeSortOrder(val order: BooksSortOrder) : BooksUiEvent
    data class ToggleOnlyUnread(val enabled: Boolean) : BooksUiEvent
    data object ClearError : BooksUiEvent
}