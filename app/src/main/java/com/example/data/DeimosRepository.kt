package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class DeimosRepository(
    private val dao: DeimosDao
) {
    val notes: Flow<List<NoteEntity>> = dao.observeAllNotes()
    val importantPoints: Flow<List<ImportantPointEntity>> = dao.observeAllPoints()
    val collections: Flow<List<CollectionEntity>> = dao.observeAllCollections()
    val tasks: Flow<List<TaskEntity>> = dao.observeAllTasks()
    val captures: Flow<List<CaptureEntity>> = dao.observeAllCaptures()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeAllBookmarks()
    val journalEntries: Flow<List<JournalEntryEntity>> = dao.observeAllJournalEntries()
    val canvases: Flow<List<CanvasBoardEntity>> = dao.observeAllCanvases()

    suspend fun clearAllLocalData() {
        dao.clearAllNotes()
        dao.clearAllPoints()
        dao.clearAllCaptures()
        dao.clearAllCollections()
        dao.clearAllTasks()
        dao.clearAllBookmarks()
        dao.clearAllJournalEntries()
        dao.clearAllCanvases()
    }

    suspend fun createNote(
        title: String = "Untitled Note",
        collectionId: String = "col_ideas",
        tagsCsv: String = "",
        initialBlocks: List<NoteBlock> = listOf(NoteBlock(type = BlockType.PARAGRAPH, text = ""))
    ): NoteEntity {
        val now = System.currentTimeMillis()
        val note = NoteEntity(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "Untitled Note" },
            collectionId = collectionId,
            tagsCsv = tagsCsv,
            blocksJson = DeimosJsonCodec.encodeBlocks(initialBlocks),
            previewText = initialBlocks.buildPreviewText(),
            wordCount = initialBlocks.computeWordCount(),
            pinned = false,
            bookmarked = false,
            archived = false,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertNote(note)
        syncNoteMarkedPoints(note, initialBlocks)
        return note
    }

    suspend fun saveNote(
        existing: NoteEntity,
        title: String,
        collectionId: String,
        tagsCsv: String,
        blocks: List<NoteBlock>,
        pinned: Boolean = existing.pinned,
        bookmarked: Boolean = existing.bookmarked,
        archived: Boolean = existing.archived
    ): NoteEntity {
        val updated = existing.copy(
            title = title.ifBlank { "Untitled Note" },
            collectionId = collectionId,
            tagsCsv = tagsCsv,
            blocksJson = DeimosJsonCodec.encodeBlocks(blocks),
            previewText = blocks.buildPreviewText(),
            wordCount = blocks.computeWordCount(),
            pinned = pinned,
            bookmarked = bookmarked,
            archived = archived,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertNote(updated)
        syncNoteMarkedPoints(updated, blocks)
        return updated
    }

    private suspend fun syncNoteMarkedPoints(note: NoteEntity, blocks: List<NoteBlock>) {
        dao.deleteBlockPointsForNote(note.id)
        if (note.archived) return
        val now = System.currentTimeMillis()
        val points = blocks.mapNotNull { block ->
            val level = block.importance ?: return@mapNotNull null
            val cleanText = block.text.trim()
            if (cleanText.isBlank()) return@mapNotNull null
            ImportantPointEntity(
                id = "pt_${note.id}_${block.id}",
                text = cleanText,
                level = level.name,
                noteId = note.id,
                noteTitle = note.title,
                blockId = block.id,
                createdAt = now,
                updatedAt = now
            )
        }
        if (points.isNotEmpty()) {
            dao.upsertPoints(points)
        }
    }

    suspend fun toggleNotePin(note: NoteEntity) {
        dao.upsertNote(note.copy(pinned = !note.pinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleNoteBookmark(note: NoteEntity) {
        dao.upsertNote(note.copy(bookmarked = !note.bookmarked, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleNoteArchive(note: NoteEntity) {
        val toggled = note.copy(archived = !note.archived, pinned = if (!note.archived) false else note.pinned, updatedAt = System.currentTimeMillis())
        dao.upsertNote(toggled)
        syncNoteMarkedPoints(toggled, toggled.blocks())
    }

    suspend fun deleteNotePermanently(noteId: String) {
        dao.deleteBlockPointsForNote(noteId)
        dao.deleteNoteById(noteId)
    }

    suspend fun upsertImportantPoint(point: ImportantPointEntity) {
        dao.upsertPoint(point.copy(updatedAt = System.currentTimeMillis()))
        if (point.noteId.isNotBlank() && point.blockId.isNotBlank()) {
            val note = dao.getNoteById(point.noteId) ?: return
            val updatedBlocks = note.blocks().map { block ->
                if (block.id == point.blockId) {
                    block.copy(text = point.text, importance = point.importanceLevel())
                } else block
            }
            dao.upsertNote(
                note.copy(
                    blocksJson = DeimosJsonCodec.encodeBlocks(updatedBlocks),
                    previewText = updatedBlocks.buildPreviewText(),
                    wordCount = updatedBlocks.computeWordCount(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteImportantPoint(point: ImportantPointEntity) {
        dao.deletePointById(point.id)
        if (point.noteId.isNotBlank() && point.blockId.isNotBlank()) {
            val note = dao.getNoteById(point.noteId) ?: return
            val updatedBlocks = note.blocks().map { block ->
                if (block.id == point.blockId) block.copy(importance = null) else block
            }
            dao.upsertNote(
                note.copy(
                    blocksJson = DeimosJsonCodec.encodeBlocks(updatedBlocks),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun quickCapture(kind: CaptureKind, content: String, importance: ImportanceLevel = ImportanceLevel.IMPORTANT) {
        val trimmed = content.trim()
        if (trimmed.isBlank()) return
        val now = System.currentTimeMillis()
        when (kind) {
            CaptureKind.TASK -> {
                dao.upsertTask(
                    TaskEntity(
                        id = UUID.randomUUID().toString(),
                        title = trimmed,
                        priority = TaskPriority.MEDIUM.name,
                        dueLabel = "INBOX",
                        createdAt = now
                    )
                )
            }
            CaptureKind.IMPORTANT_POINT -> {
                dao.upsertPoint(
                    ImportantPointEntity(
                        id = UUID.randomUUID().toString(),
                        text = trimmed,
                        level = importance.name,
                        noteId = "",
                        noteTitle = "Quick Capture",
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
            else -> {
                dao.upsertCapture(
                    CaptureEntity(
                        id = UUID.randomUUID().toString(),
                        kind = kind.name,
                        content = trimmed,
                        promoted = false,
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun promoteCaptureToNote(capture: CaptureEntity, collectionId: String = "col_ideas"): NoteEntity {
        val title = capture.content.lines().firstOrNull()?.take(48)?.ifBlank { "Captured ${capture.captureKind().label}" }
            ?: "Captured Note"
        val note = createNote(
            title = title,
            collectionId = collectionId,
            tagsCsv = capture.captureKind().label.lowercase(),
            initialBlocks = listOf(
                NoteBlock(type = BlockType.HEADING_1, text = title),
                NoteBlock(type = BlockType.PARAGRAPH, text = capture.content)
            )
        )
        dao.upsertCapture(capture.copy(promoted = true))
        return note
    }

    suspend fun deleteCapture(id: String) = dao.deleteCaptureById(id)

    suspend fun addCollection(name: String, description: String, glyph: String, tagsCsv: String) {
        if (name.isBlank()) return
        dao.upsertCollection(
            CollectionEntity(
                id = "col_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                description = description.trim(),
                glyph = glyph.ifBlank { "■" }.take(3),
                tagsCsv = tagsCsv.trim(),
                sortOrder = 99,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCollection(id: String) = dao.deleteCollectionById(id)

    suspend fun addTask(title: String, details: String, priority: TaskPriority, collectionId: String, dueLabel: String) {
        if (title.isBlank()) return
        dao.upsertTask(
            TaskEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                details = details.trim(),
                completed = false,
                priority = priority.name,
                collectionId = collectionId,
                dueLabel = dueLabel.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTask(task: TaskEntity) {
        dao.upsertTask(task.copy(completed = !task.completed))
    }

    suspend fun deleteTask(id: String) = dao.deleteTaskById(id)

    suspend fun addBookmark(title: String, sourceUrl: String, excerpt: String, tagsCsv: String) {
        if (title.isBlank()) return
        dao.upsertBookmark(
            BookmarkEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                sourceUrl = sourceUrl.trim(),
                excerpt = excerpt.trim(),
                tagsCsv = tagsCsv.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBookmark(id: String) = dao.deleteBookmarkById(id)

    suspend fun saveJournalEntry(entry: JournalEntryEntity) {
        dao.upsertJournalEntry(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveCanvas(board: CanvasBoardEntity) {
        dao.upsertCanvas(board.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun createCanvas(title: String): CanvasBoardEntity {
        val board = CanvasBoardEntity(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "Untitled Sketch" },
            nodesJson = DeimosJsonCodec.encodeNodes(
                listOf(CanvasNode(text = title.ifBlank { "Central Idea" }, x = 120f, y = 140f, isSticky = true))
            ),
            edgesJson = "[]",
            strokesJson = "[]",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertCanvas(board)
        return board
    }

    suspend fun deleteCanvas(id: String) = dao.deleteCanvasById(id)
}
