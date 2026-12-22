package com.example.books.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [BookEntity::class],
    version = 2,
    exportSchema = false,
)


abstract class BooksDatabase : RoomDatabase(){
    abstract fun bookDao(): BookDao

    companion object{
        val  MIGRATION_1_2 = object : Migration(1,2){
            override fun migrate(db: SupportSQLiteDatabase){
                db.execSQL("ALTER TABLE books ADD COLUMN remoteId INTEGER")
                db.execSQL("ALTER TABLE books ADD COLUMN isDirty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE books ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_books_remoteId ON books(remoteId)")            }
        }
    }
}