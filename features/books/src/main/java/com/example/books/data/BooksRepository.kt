package com.example.books.data

import com.example.books.data.local.BookDao
import com.example.books.data.local.BookEntity
import com.example.books.data.remote.BookUpsertRequest
import com.example.books.data.remote.BooksApiService
import com.example.books.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BooksRepository(
    private val dao: BookDao,
    private val api: BooksApiService,
    private val enableRemoteSync: Boolean = false,
) {
    fun observeBooks(): Flow<List<Book>> =
        dao.observeActiveBooks().map { list -> list.map { it.toDomain() } }

    suspend fun addBook(title: String, author: String, isRead: Boolean): Result<String> {
       return try {
            val result = api.createBook(BookUpsertRequest(title, author, isRead = isRead))
            if(result.isSuccessful) Result.success(result.body()?.id)
        }
        catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addBook(title: String, author: String, isRead: Boolean): Result<Unit> =
        runCatching {
            val localId = dao.upsert(
                BookEntity(
                    title = title.trim(),
                    author = author.trim(),
                    isRead = isRead,
                    createdAt = System.currentTimeMillis(),
                    isDirty = true,
                )
            )
            if (!enableRemoteSync) return@runCatching
            val saved = dao.findByLocalId(localId) ?: return@runCatching
            val res = api.createBook(saved.toRequest())
            check(res.isSuccessful) { "Create failed: HTTP ${res.code()}" }
            val dto = res.body()
            dao.upsert(
                saved.copy(
                    remoteId = dto?.id ?: saved.remoteId,
                    title = dto?.title ?: saved.title,
                    author = dto?.author ?: saved.author,
                    isRead = dto?.isRead ?: saved.isRead,
                    createdAt = dto?.createdAt?.takeIf { it != 0L } ?: saved.createdAt,
                    isDirty = false,
                )
            )
        }

    suspend fun updateBook(
        book: Book,
        title: String,
        author: String,
        isRead: Boolean
    ): Result<Unit> = runCatching {
        val updated = BookEntity(
            localId = book.localId,
            remoteId = book.remoteId,
            title = title.trim(),
            author = author.trim(),
            isRead = isRead,
            createdAt = book.createdAt,
            isDirty = true,
        )
        dao.upsert(updated)
        if (!enableRemoteSync) return@runCatching
        val remoteId = book.remoteId ?: return@runCatching
        val res = api.replaceBook(remoteId, updated.toRequest())
        check(res.isSuccessful) { "Update failed: HTTP ${res.code()}" }
        val dto = res.body()
        dao.upsert(
            updated.copy(
                title = dto?.title ?: updated.title,
                author = dto?.author ?: updated.author,
                isRead = dto?.isRead ?: updated.isRead,
                createdAt = dto?.createdAt?.takeIf { it != 0L } ?: updated.createdAt,
                isDirty = false,
            )
        )
    }

    suspend fun toggleRead(book: Book): Result<Unit> = runCatching {
        val nextRead = !book.isRead
        val updated = BookEntity(
            localId = book.localId,
            remoteId = book.remoteId,
            title = book.title,
            author = book.author,
            isRead = nextRead,
            createdAt = book.createdAt,
            isDirty = true,
        )
        dao.upsert(updated)
        if (!enableRemoteSync) return@runCatching
        val remoteId = book.remoteId ?: return@runCatching
        val res = api.patchBook(remoteId, mapOf("isRead" to nextRead))
        check(res.isSuccessful) { "Patch failed: HTTP ${res.code()}" }
        dao.upsert(updated.copy(isRead = res.body()?.isRead ?: nextRead, isDirty = false))
    }

    suspend fun deleteBook(book: Book): Result<Unit> = runCatching {
        val remoteId = book.remoteId
        if (remoteId == null || !enableRemoteSync) {
            dao.deleteHard(book.localId)
            return@runCatching
        }
        dao.markDeleted(book.localId)
        val res = api.deleteBook(remoteId)
        check(res.isSuccessful || res.code() == 404) { "Delete failed: HTTP ${res.code()}" }
        dao.deleteHard(book.localId)
    }

    suspend fun sync(): Result<Unit> = runCatching {
        if (!enableRemoteSync) return@runCatching
        for (pending in dao.getPendingMutations()) {
            when {
                pending.isDeleted && pending.remoteId != null -> {
                    val res = api.deleteBook(pending.remoteId)
                    if (res.isSuccessful || res.code() == 404) {
                        dao.deleteHard(pending.localId)
                    } else if (res.code() !in setOf(401, 403)) {
                        check(false) { "Delete sync failed: HTTP ${res.code()}" }
                    }
                }

                pending.remoteId == null -> {
                    val res = api.createBook(pending.toRequest())
                    if (res.isSuccessful) {
                        val dto = res.body()
                        dao.upsert(pending.copy(remoteId = dto?.id, isDirty = false))
                    } else if (res.code() !in setOf(401, 403)) {
                        check(false) { "Create sync failed: HTTP ${res.code()}" }
                    }
                }

                else -> {
                    val res = api.replaceBook(pending.remoteId, pending.toRequest())
                    if (res.isSuccessful) {
                        dao.upsert(pending.copy(isDirty = false))
                    } else if (res.code() !in setOf(401, 403)) {
                        check(false) { "Update sync failed: HTTP ${res.code()}" }
                    }
                }
            }
        }

        val response = api.getBooks()
        check(response.isSuccessful) { "Sync failed: HTTP ${response.code()}" }
        val now = System.currentTimeMillis()
        val snapshot = response.body().orEmpty().mapNotNull { dto ->
            val remoteId = dto.id ?: return@mapNotNull null
            Triple(
                remoteId,
                BookEntity(
                    remoteId = remoteId,
                    title = dto.title,
                    author = dto.author,
                    isRead = dto.isRead,
                    createdAt = dto.createdAt,
                ),
                now,
            )
        }
        dao.replaceServerSnapshot(snapshot)
    }


    private fun BookEntity.toRequest() = BookUpsertRequest(title, author, isRead, createdAt)
    private fun BookEntity.toDomain() =
        Book(localId, remoteId, title, author, isRead, createdAt, isDirty || isDeleted)
}
