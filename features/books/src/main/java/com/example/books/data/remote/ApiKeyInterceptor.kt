package com.example.books.data.remote

import okhttp3.Interceptor
import okhttp3.Response
class ApiKeyInterceptor(
    private val apiKey: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain) : Response{
        val cleanKey = apiKey.trim()
        val original = chain.request()
        val builder = original.newBuilder()
        if(cleanKey.isNotEmpty()){
            builder.header("X-API-Key" , cleanKey)
        }
        return chain.proceed(builder.build())
    }
}