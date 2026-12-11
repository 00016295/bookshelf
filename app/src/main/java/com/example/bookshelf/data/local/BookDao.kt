package com.example.bookshelf.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books")
    fun getAll(): Flow<List<BookEntity>>

    @Insert
    suspend fun insert(book: BookEntity)

    @Query("UPDATE books SET isRead = :isRead WHERE id = :id")
    suspend fun setRead ( id:Long , isRead: Boolean)

    @Query("DELETE FROM books WHERE id = :id ")
    suspend fun deleteById(id: Long)
}