package com.example.books.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookDto(
    @SerialName("id") val id:Long? = null,
    @SerialName("title") val title: String,
    @SerialName("author") val author: String,
    @SerialName("isRead") val isRead: Boolean = false,
    @SerialName("createdAt") val createdAt: Long = 0L,
)

@Serializable
data class BookUpsertRequest(
    @SerialName("title") val title: String,
    @SerialName("author") val author: String,
    @SerialName("isRead") val isRead: Boolean,
    @SerialName("createdAt") val createdAt: Long,
)
