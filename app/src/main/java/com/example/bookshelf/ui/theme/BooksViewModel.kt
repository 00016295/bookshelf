package com.example.bookshelf.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.domain.BookRepository
import com.example.bookshelf.domain.SettingsRepository
import com.example.bookshelf.domain.SortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val booksRepository: BookRepository,
    private val settingRepository: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<BookState> = combine(
        booksRepository.observeBooks(),
        settingRepository.observeSettings(),
    ) { books, settings ->
        val visible = if(settings.hideRead) books.filterNot { it.isRead } else books
        val sorted = when (settings.sortOrder){
            SortOrder.BY_DATE -> visible.sortedByDescending { it.createdAt }
            SortOrder.BY_TITLE -> visible.sortedBy { it.title.lowercase() }
        }
        BookState(books = sorted,settings = settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookState())

    fun onIntent(intent: BooksIntent){
        viewModelScope.launch {
            when(intent){
                is BooksIntent.AddBook ->{
                    val title = intent.title.trim()
                    if(title.isNotEmpty()) booksRepository.addBook(title,intent.author.trim())
                }
                is BooksIntent.DeleteBook -> booksRepository.deleteBook(intent.id)
                is BooksIntent.ChangeSort -> settingRepository.setSortOrder(intent.order)
                is BooksIntent.ToggleHideRead -> settingRepository.setHideRead(intent.hide)
                is BooksIntent.ToggleRead -> booksRepository.setRead(intent.id , intent.isRead)
            }
        }
    }

}