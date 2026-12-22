package com.example.books.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "books",
    indices = [Index(value = ["remoteId"], unique = false)],
)
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val localId:Long = 0L,
    val remoteId: Long? = null,
    val title: String,
    val author: String,
    val isRead: Boolean = false,
    val createdAt: Long,
    val isDirty: Boolean = false,
    val isDeleted: Boolean = false,
)
