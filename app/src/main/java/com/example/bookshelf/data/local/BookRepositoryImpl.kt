package com.example.bookshelf.data.local

import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val dao: BookDao,
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addBook(title: String, author: String) {
        dao.insert(
            BookEntity(
                title = title,
                author = author,
                isRead = false,
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    override suspend fun setRead(id: Long, isRead: Boolean) = dao.setRead(id, isRead)

    override suspend fun deleteBook(id: Long) = dao.deleteById(id)
}

private fun BookEntity.toDomain()= Book(
    id =id , title = title,author = author,
    isRead=isRead ,createdAt
)