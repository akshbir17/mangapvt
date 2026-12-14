package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeimosDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: String): NoteEntity?

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun countNotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotes(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    // Important Points
    @Query("SELECT * FROM important_points ORDER BY updatedAt DESC")
    fun observeAllPoints(): Flow<List<ImportantPointEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoint(point: ImportantPointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoints(points: List<ImportantPointEntity>)

    @Query("DELETE FROM important_points WHERE id = :id")
    suspend fun deletePointById(id: String)

    @Query("DELETE FROM important_points WHERE noteId = :noteId AND blockId != ''")
    suspend fun deleteBlockPointsForNote(noteId: String)

    // Collections
    @Query("SELECT * FROM collections ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT COUNT(*) FROM collections")
    suspend fun countCollections(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollection(collection: CollectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollections(collections: List<CollectionEntity>)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollectionById(id: String)

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY completed ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    // Quick Captures
    @Query("SELECT * FROM captures ORDER BY createdAt DESC")
    fun observeAllCaptures(): Flow<List<CaptureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCapture(capture: CaptureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCaptures(captures: List<CaptureEntity>)

    @Query("DELETE FROM captures WHERE id = :id")
    suspend fun deleteCaptureById(id: String)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmarks(bookmarks: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    // Daily Journal
    @Query("SELECT * FROM journal_entries ORDER BY dateKey DESC")
    fun observeAllJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntries(entries: List<JournalEntryEntity>)

    // Canvas Boards
    @Query("SELECT * FROM canvas_boards ORDER BY updatedAt DESC")
    fun observeAllCanvases(): Flow<List<CanvasBoardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCanvas(canvas: CanvasBoardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCanvases(canvases: List<CanvasBoardEntity>)

    @Query("DELETE FROM canvas_boards WHERE id = :id")
    suspend fun deleteCanvasById(id: String)

    // Clear All Local Data
    @Query("DELETE FROM notes")
    suspend fun clearAllNotes()

    @Query("DELETE FROM important_points")
    suspend fun clearAllPoints()

    @Query("DELETE FROM captures")
    suspend fun clearAllCaptures()

    @Query("DELETE FROM collections")
    suspend fun clearAllCollections()

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()

    @Query("DELETE FROM bookmarks")
    suspend fun clearAllBookmarks()

    @Query("DELETE FROM journal_entries")
    suspend fun clearAllJournalEntries()

    @Query("DELETE FROM canvas_boards")
    suspend fun clearAllCanvases()
}
