package com.example.a6apta.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Note::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "notes_db"
                )
                    .addMigrations(MIGRATION_1_2) // подключаем миграцию
                    // .fallbackToDestructiveMigration() // если хочешь удалить старые данные
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Миграция с версии 1 → 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Добавляем новое поле isDone с дефолтным значением 0 (false)
                database.execSQL("ALTER TABLE Note ADD COLUMN isDone INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}