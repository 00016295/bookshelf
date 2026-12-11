package com.example.bookshelf.ui.theme

import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.SortOrder

sealed interface BooksIntent {
    data class AddBook(val title: String , val author: String) : BooksIntent
    data class ToggleRead(val id : Long, val isRead: Boolean) : BooksIntent
    data class DeleteBook(val id: Long): BooksIntent
    data class ChangeSort(val order: SortOrder): BooksIntent
    data class ToggleHideRead(val hide: Boolean): BooksIntent
}