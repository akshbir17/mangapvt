package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NoteEntity::class,
        ImportantPointEntity::class,
        CollectionEntity::class,
        TaskEntity::class,
        CaptureEntity::class,
        BookmarkEntity::class,
        JournalEntryEntity::class,
        CanvasBoardEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DeimosDatabase : RoomDatabase() {
    abstract fun deimosDao(): DeimosDao

    companion object {
        @Volatile
        private var INSTANCE: DeimosDatabase? = null

        fun getInstance(context: Context): DeimosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeimosDatabase::class.java,
                    "deimos_thinking_space.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
