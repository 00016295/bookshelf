package com.example.books.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.books.data.BooksRepository
import com.example.books.data.local.BooksPreferencesDataStore
import com.example.books.model.BooksSortOrder
import com.example.books.model.BooksUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class BooksViewModel @Inject constructor(
    private val repository: BooksRepository,
    private val prefs: BooksPreferencesDataStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BooksUiState())
    val uiState: StateFlow<BooksUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                repository.observeBooks(),
                prefs.sortOrder,
                prefs.onlyUnread,
            ) { books, sort, onlyUnread ->
                val filtered = if (onlyUnread) books.filterNot { it.isRead } else books
                val sorted = when (sort) {
                    BooksSortOrder.CREATED_DESC -> filtered.sortedByDescending { it.createdAt }
                    BooksSortOrder.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
                    BooksSortOrder.AUTHOR_ASC -> filtered.sortedBy { it.author.lowercase() }
                }
                Triple(sorted, sort, onlyUnread)
            }.collect { (sorted, sort, onlyUnread) ->
                _uiState.update {
                    it.copy(
                        books = sorted,
                        sortOrder = sort,
                        onlyUnread = onlyUnread,
                    )
                }
            }
        }
        onEvent(BooksUiEvent.Refresh)
    }

    fun onEvent(event: BooksUiEvent) {
        when (event) {
            BooksUiEvent.Refresh -> runSync()
            BooksUiEvent.OpenCreateDialog ->
                _uiState.update { it.copy(editingBook = null, isEditorOpen = true) }
            is BooksUiEvent.OpenEditDialog ->
                _uiState.update { it.copy(editingBook = event.book, isEditorOpen = true) }
            BooksUiEvent.DismissDialog ->
                _uiState.update { it.copy(editingBook = null, isEditorOpen = false) }
            is BooksUiEvent.SaveBook -> mutate {
                val current = _uiState.value.editingBook
                val result = if (current == null) {
                    repository.addBook(event.title, event.author, event.isRead)
                } else {
                    repository.updateBook(current, event.title, event.author, event.isRead)
                }
                if (result.isSuccess) {
                    _uiState.update { it.copy(editingBook = null, isEditorOpen = false) }
                }
                result
            }
            is BooksUiEvent.ToggleRead -> mutate {
                repository.toggleRead(event.book)
            }
            is BooksUiEvent.DeleteBook -> mutate {
                repository.deleteBook(event.book)
            }
            is BooksUiEvent.ChangeSortOrder -> viewModelScope.launch {
                prefs.setSortOrder(event.order)
            }
            is BooksUiEvent.ToggleOnlyUnread -> viewModelScope.launch {
                prefs.setOnlyUnread(event.enabled)
            }
            BooksUiEvent.ClearError ->
                _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun mutate(block: suspend () -> Result<Unit>) {
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null) }
            val result = block()
            _uiState.update {
                it.copy(
                    isMutating = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage,
                )
            }
        }
    }

    private fun runSync() {
        if (_uiState.value.isSyncing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, errorMessage = null) }
            val result = repository.sync()
            _uiState.update {
                it.copy(
                    isSyncing = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage,
                )
            }
        }
    }

    class Factory(
        private val repository: BooksRepository,
        private val prefs: BooksPreferencesDataStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(BooksViewModel::class.java))
            return BooksViewModel(repository, prefs) as T
        }
    }
}
