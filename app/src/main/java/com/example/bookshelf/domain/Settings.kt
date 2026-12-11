package com.example.bookshelf.domain
enum class SortOrder {BY_TITLE,BY_DATE}

data class Settings(
    val sortOrder: SortOrder = SortOrder.BY_DATE,
    val hideRead: Boolean = false,
)
