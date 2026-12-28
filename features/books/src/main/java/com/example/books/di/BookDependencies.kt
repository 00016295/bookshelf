package com.example.books.di

import retrofit2.Retrofit
import javax.inject.Inject

class BookDependencies @Inject constructor(val retrofit: Retrofit)