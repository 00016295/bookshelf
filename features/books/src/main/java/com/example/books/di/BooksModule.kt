package com.example.books.di

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.books.data.BooksRepository
import com.example.books.data.local.BookDao
import com.example.books.data.local.BooksDatabase
import com.example.books.data.local.BooksPreferencesDataStore
import com.example.books.data.remote.ApiKeyInterceptor
import com.example.books.data.remote.BooksApiService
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
    private const val BASE_URL = "https://bookshelf-api-k7m4.fernycarrot17.chatgpt.site/api/"
    private const val ENABLE_REMOTE_SYNC = true

    @Provides
    fun providesDatabase(context: Context): BooksDatabase =
        Room.databaseBuilder(context, BooksDatabase::class.java, "bookshelf.db")
            .addMigrations(BooksDatabase.MIGRATION_1_2)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    val now = System.currentTimeMillis()
                    val seedBooks = listOf(
                        ContentValues().apply {
                            putNull("remoteId")
                            put("title", "Ferrari Mistakes")
                            put("author", "Lewis Hamilton")
                            put("isRead", 0)
                            put("createdAt", now)
                            put("isDirty", 1)
                            put("isDeleted", 0)
                        },
                        ContentValues().apply {
                            putNull("remoteId")
                            put("title", "RedBull Domination")
                            put("author", "Adrian Newey")
                            put("isRead", 0)
                            put("createdAt", now - 1_000L)
                            put("isDirty", 1)
                            put("isDeleted", 0)
                        },
                        ContentValues().apply {
                            putNull("remoteId")
                            put("title", "D.R.S.")
                            put("author", "Daniel Ricciardo Supermacy")
                            put("isRead", 0)
                            put("createdAt", now - 1_000L)
                            put("isDirty", 1)
                            put("isDeleted", 0)
                        },
                    )
                    seedBooks.forEach { values ->
                        db.insert("books", SQLiteDatabase.CONFLICT_IGNORE, values)
                    }
                }
            })
            .build()

    @Provides
    fun provideBookDao(db: BooksDatabase): BookDao = db.bookDao()

    @Provides
    fun providePreferences(context: Context): BooksPreferencesDataStore =
        BooksPreferencesDataStore(context)

    @Provides
    fun providesApiService(apiKey: String): BooksApiService {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(ApiKeyInterceptor(apiKey))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BooksApiService::class.java)
    }

    @Provides
    fun providesRepository(dao: BookDao, api: BooksApiService): BooksRepository =
        BooksRepository(dao, api, enableRemoteSync = ENABLE_REMOTE_SYNC)
}

