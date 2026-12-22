package com.example.books.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path


interface BooksApiService {
    @GET("books")
    suspend fun getBooks(): Response<List<BookDto>>

    @POST("books")
    suspend fun createBook(@Body body: BookUpsertRequest) : Response<BookDto>

    @PUT("books/{id}")
    suspend fun replaceBook(
        @Path("id") id: Long,
        @Body body: BookUpsertRequest,
    ): Response<BookDto>

    @PATCH("books/{id")
    suspend fun patchBook(
        @Path("id")id: Long,
        @Body body: Map<String,@JvmSuppressWildcards Any>,
    ) : Response<BookDto>

    @DELETE("books/{id}")
    suspend fun deleteBook(@Path("id") id: Long): Response<Unit>

}