package com.example.books.di

import android.content.Context
import androidx.room.Room
import com.example.books.data.BooksRepository
import com.example.books.data.local.BookEntity
import com.example.books.data.local.BookDao
import com.example.books.data.local.BooksDatabase
import com.example.books.data.local.BooksPreferencesDataStore
import com.example.books.data.remote.BooksApiService
import com.example.books.data.remote.ApiKeyInterceptor
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
object BooksModule {
    private const val BASE_URl = "https://bookshelf-api-k7m4.fernycarrot17.chatgpt.site/api/"

    @Provides
    fun providesDatabase(context: Context): BooksDatabase =
        Room.databaseBuilder(context, BooksDatabase::class.java, "bookshelf.db")
            .addMigrations(BooksDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideBookDao(db: BooksDatabase): BookDao = db.bookDao()

    @Provides
    fun providePreferences(context: Context): BooksPreferencesDataStore =
        BooksPreferencesDataStore(context)

    @Provides
    fun providesApiService(apiKey: String): BooksApiService{
        val json = Json {ignoreUnknownKeys = true}
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(ApiKeyInterceptor(apiKey))
            .addInterceptor(logging)
            .build()


        return Retrofit.Builder()
            .baseUrl(BASE_URl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BooksApiService::class.java)
    }

    @Provides
    fun providesRepository(dao: BookDao,api: BooksApiService): BooksRepository =
        BooksRepository(dao, api)
}