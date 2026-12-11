package com.example.bookshelf.domain

data class Book(
    val id: Long,
    val title: String,
    val author: String,
    val isRead: Boolean,
    val createdAt: Long,
)
