package com.example.books.data.remote

import okhttp3.Interceptor
import okhttp3.Response
class ApiKeyInterceptor(
    private val apiKey: String,
    private val useBearer: Boolean = false,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val cleanKey = apiKey.trim()
        val request = chain.request().newBuilder().apply {
            if (cleanKey.isNotEmpty()) {
                if (useBearer) {
                    header("Authorization", "Bearer $cleanKey")
                } else {
                    header("X-API-Key", cleanKey)
                }
            }
        }.build()
        return chain.proceed(request)
    }
}
