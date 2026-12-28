package com.example.books.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActiveBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE localId = :localId LIMIT 1")
    suspend fun findByLocalId(localId: Long): BookEntity?

    @Query("SELECT * FROM books WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findByRemoteId(remoteId: Long): BookEntity?

    @Query("SELECT * FROM books WHERE isDirty = 1 OR isDeleted = 1")
    suspend fun getPendingMutations(): List<BookEntity>

    @Query("SELECT * FROM books WHERE remoteId IS NOT NULL")
    suspend fun getAllRemoteBooks(): List<BookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BookEntity): Long

    @Query("DELETE FROM books WHERE localId = :localId")
    suspend fun deleteHard(localId: Long)

    @Query("UPDATE books SET isDeleted = 1, isDirty = 1 WHERE localId = :localId")
    suspend fun markDeleted(localId: Long)

    @Transaction
    suspend fun replaceServerSnapshot(
        remoteItems: List<Triple<Long, BookEntity, Long>>,
    ) {
        val remoteIds = remoteItems.map { it.first }.toSet()
        for (existing in getAllRemoteBooks()) {
            val rId = existing.remoteId ?: continue
            if (rId !in remoteIds && !existing.isDirty && !existing.isDeleted) {
                deleteHard(existing.localId)
            }
        }
        for ((remoteId, incoming, fallbackCreatedAt) in remoteItems) {
            val existing = findByRemoteId(remoteId)
            if (existing?.isDirty == true || existing?.isDeleted == true) continue
            upsert(
                incoming.copy(
                    localId = existing?.localId ?: 0L,
                    remoteId = remoteId,
                    createdAt = if (incoming.createdAt != 0L) incoming.createdAt else existing?.createdAt ?: fallbackCreatedAt,
                    isDirty = false,
                    isDeleted = false,
                )
            )
        }
    }
}