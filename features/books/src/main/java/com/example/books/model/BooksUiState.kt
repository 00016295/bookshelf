package com.example.books.model

data class BooksUiState(
    val books:List<Book> = emptyList(),
    val sortOrder: BooksSortOrder = BooksSortOrder.CREATED_DESC,
    val onlyUnread: Boolean = false,
    val isSyncing: Boolean = false,
    val isMutating: Boolean = false,
    val errorMessage:String? = null,
    val editingBook: Book? = null,
    val isEditorOpen: Boolean = false,
)
