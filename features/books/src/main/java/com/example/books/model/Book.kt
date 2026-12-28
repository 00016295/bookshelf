package com.example.books.model

data class Book(
    val localId: Long,
    val remoteId:Long?,
    val title: String,
    val author: String,
    val isRead: Boolean,
    val createdAt: Long,
    val isPendingSync: Boolean = false
)
