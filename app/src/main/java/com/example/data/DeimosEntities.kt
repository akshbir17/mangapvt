package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val collectionId: String = "col_ideas",
    val tagsCsv: String = "",
    val blocksJson: String = "[]",
    val previewText: String = "",
    val wordCount: Int = 0,
    val pinned: Boolean = false,
    val bookmarked: Boolean = false,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun tags(): List<String> = tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    fun blocks(): List<NoteBlock> = DeimosJsonCodec.decodeBlocks(blocksJson)
}

@Entity(tableName = "important_points")
data class ImportantPointEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val text: String,
    val level: String = ImportanceLevel.IMPORTANT.name,
    val noteId: String = "",
    val noteTitle: String = "",
    val blockId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun importanceLevel(): ImportanceLevel = ImportanceLevel.fromNameSafe(level)
}

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val glyph: String = "■",
    val tagsCsv: String = "",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun tags(): List<String> = tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val details: String = "",
    val completed: Boolean = false,
    val priority: String = TaskPriority.MEDIUM.name,
    val collectionId: String = "",
    val dueLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun taskPriority(): TaskPriority = TaskPriority.fromNameSafe(priority)
}

@Entity(tableName = "captures")
data class CaptureEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val kind: String = CaptureKind.THOUGHT.name,
    val content: String,
    val promoted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun captureKind(): CaptureKind = CaptureKind.fromNameSafe(kind)
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val sourceUrl: String = "",
    val excerpt: String = "",
    val tagsCsv: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun tags(): List<String> = tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
}

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val dateKey: String,
    val prompt: String = "",
    val content: String = "",
    val focusStamp: String = "DEEP WORK",
    val highlightsCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun highlights(): List<String> =
        highlightsCsv.split("|").map { it.trim() }.filter { it.isNotBlank() }
}

@Entity(tableName = "canvas_boards")
data class CanvasBoardEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val nodesJson: String = "[]",
    val edgesJson: String = "[]",
    val strokesJson: String = "[]",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun nodes(): List<CanvasNode> = DeimosJsonCodec.decodeNodes(nodesJson)
    fun edges(): List<CanvasEdge> = DeimosJsonCodec.decodeEdges(edgesJson)
    fun strokes(): List<InkStroke> = DeimosJsonCodec.decodeStrokes(strokesJson)
}
