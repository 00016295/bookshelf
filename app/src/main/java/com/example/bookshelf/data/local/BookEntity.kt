package com.example.bookshelf.data.local

import android.icu.text.CaseMap
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bookshelf.domain.Book

@Entity("books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val isRead: Boolean,
    val createdAt: Long,
)
