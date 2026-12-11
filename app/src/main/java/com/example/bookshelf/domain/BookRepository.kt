package com.example.bookshelf.domain
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
    suspend fun addBook(title: String,author: String)
    suspend fun setRead(id: Long,isRead:Boolean)
    suspend fun deleteBook(id: Long)
}