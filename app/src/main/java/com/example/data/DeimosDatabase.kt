package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    version = 1,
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

object DeimosStarterSeed {
    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun seedIfEmpty(dao: DeimosDao) {
        if (dao.countCollections() > 0 || dao.countNotes() > 0) return
        forceSeedSampleData(dao)
    }

    suspend fun forceSeedSampleData(dao: DeimosDao) {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val collections = listOf(
            CollectionEntity("col_college", "College", "Lecture distillations, seminar proofs, and exam frameworks.", "I", "lectures,study,exams", 1, now - 7 * hour),
            CollectionEntity("col_projects", "Projects", "Active builds, architecture specs, and milestone logs.", "II", "shipping,specs,design", 2, now - 6 * hour),
            CollectionEntity("col_programming", "Programming", "Kotlin patterns, systems internals, and algorithm sketches.", "III", "kotlin,compose,systems", 3, now - 5 * hour),
            CollectionEntity("col_research", "Research", "Deep reading dossiers, citations, and hypothesis notes.", "IV", "papers,analysis,references", 4, now - 4 * hour),
            CollectionEntity("col_personal", "Personal", "Mental models, routines, and quiet reflections.", "V", "clarity,habits,life", 5, now - 3 * hour),
            CollectionEntity("col_ideas", "Ideas", "Raw sparks, product theses, and experimental sketches.", "VI", "concepts,drafts,sparks", 6, now - 2 * hour),
            CollectionEntity("col_books", "Books", "Marginalia, chapter summaries, and favorite passages.", "VII", "reading,quotes,marginalia", 7, now - 1 * hour)
        )
        dao.upsertCollections(collections)

        val note1Blocks = listOf(
            NoteBlock("b1_1", BlockType.HEADING_1, "Swiss Grid Meets Manga Paneling"),
            NoteBlock("b1_2", BlockType.PARAGRAPH, "Great editorial interfaces guide the eye with **contrast**, *negative space*, and deliberate rhythm rather than noisy color palettes."),
            NoteBlock("b1_3", BlockType.PARAGRAPH, "Every primary container should communicate hierarchy through **border weight** and **typographic scale** before adding any decorative accent.", importance = ImportanceLevel.VERY_IMPORTANT),
            NoteBlock("b1_4", BlockType.HEADING_2, "Core Principles"),
            NoteBlock("b1_5", BlockType.BULLET, "Pure black ink (#000000) on pure white paper (#FFFFFF) maximizes reading endurance."),
            NoteBlock("b1_6", BlockType.BULLET, "Use halftone dot textures strictly as focal anchors—never behind dense body copy."),
            NoteBlock("b1_7", BlockType.CHECKLIST, "Audit touch targets to guarantee 48dp minimum interactive bounds", checked = true),
            NoteBlock("b1_8", BlockType.CHECKLIST, "Finalize monochrome callout markers for all five importance tiers", checked = false),
            NoteBlock("b1_9", BlockType.PARAGRAPH, "Ship interactive prototype of the Sketchbook Canvas by Friday evening.", importance = ImportanceLevel.ACTION_REQUIRED)
        )

        val note2Blocks = listOf(
            NoteBlock("b2_1", BlockType.HEADING_1, "Kotlin Coroutines & Structured Concurrency"),
            NoteBlock("b2_2", BlockType.PARAGRAPH, "StateFlow combined with `WhileSubscribed(5000)` prevents unnecessary upstream collection during configuration changes."),
            NoteBlock("b2_3", BlockType.CODE, "val notesState = repository.observeNotes()\n    .stateIn(\n        scope = viewModelScope,\n        started = SharingStarted.WhileSubscribed(5000),\n        initialValue = emptyList()\n    )"),
            NoteBlock("b2_4", BlockType.PARAGRAPH, "Always re-throw `CancellationException` inside generic `try/catch` blocks so structured cancellation stays intact.", importance = ImportanceLevel.IMPORTANT),
            NoteBlock("b2_5", BlockType.NUMBERED, "Keep DAO queries reactive with Flow<List<T>>."),
            NoteBlock("b2_6", BlockType.NUMBERED, "Debounce editor autosave by 600ms to keep typing instantaneous.")
        )

        val note3Blocks = listOf(
            NoteBlock("b3_1", BlockType.HEADING_1, "Distributed Systems — Raft Consensus Notes"),
            NoteBlock("b3_2", BlockType.PARAGRAPH, "Raft decomposes consensus into **Leader Election**, **Log Replication**, and **Safety** so engineers can reason about failure states independently."),
            NoteBlock("b3_3", BlockType.PARAGRAPH, "Ongaro & Ousterhout (2014): In Search of an Understandable Consensus Algorithm — USENIX ATC.", importance = ImportanceLevel.REFERENCE),
            NoteBlock("b3_4", BlockType.BULLET, "Randomized election timeouts (150ms–300ms) resolve split votes without central coordination."),
            NoteBlock("b3_5", BlockType.BULLET, "A leader never overwrites or deletes entries in its own log; it only appends new entries.")
        )

        val note4Blocks = listOf(
            NoteBlock("b4_1", BlockType.HEADING_1, "Reading Notes: Understanding Comics"),
            NoteBlock("b4_2", BlockType.PARAGRAPH, "Scott McCloud explains how *closure* happens in the **gutter**—the blank strip between two comic panels where the reader's mind invents motion and time."),
            NoteBlock("b4_3", BlockType.PARAGRAPH, "What if a knowledge tool used intentional white-space gutters between thoughts so ideas feel like connected scenes rather than endless bullet lists?", importance = ImportanceLevel.IDEA),
            NoteBlock("b4_4", BlockType.PARAGRAPH, "Simpler, iconic visual symbols invite deeper projection and faster cognitive scanning.")
        )

        val note5Blocks = listOf(
            NoteBlock("b5_1", BlockType.HEADING_1, "Archived: Q3 Reading Backlog"),
            NoteBlock("b5_2", BlockType.BULLET, "The Timeless Way of Building — Christopher Alexander"),
            NoteBlock("b5_3", BlockType.BULLET, "Grid Systems in Graphic Design — Josef Müller-Brockmann")
        )

        val notes = listOf(
            NoteEntity(
                id = "note_deimos_manifesto",
                title = "DEIMOS Visual Manifesto",
                collectionId = "col_projects",
                tagsCsv = "design,manga,editorial",
                blocksJson = DeimosJsonCodec.encodeBlocks(note1Blocks),
                previewText = note1Blocks.buildPreviewText(),
                wordCount = note1Blocks.computeWordCount(),
                pinned = true,
                bookmarked = true,
                archived = false,
                createdAt = now - 5 * hour,
                updatedAt = now - 20 * 60_000L
            ),
            NoteEntity(
                id = "note_coroutines",
                title = "Structured Concurrency Field Guide",
                collectionId = "col_programming",
                tagsCsv = "kotlin,coroutines,architecture",
                blocksJson = DeimosJsonCodec.encodeBlocks(note2Blocks),
                previewText = note2Blocks.buildPreviewText(),
                wordCount = note2Blocks.computeWordCount(),
                pinned = true,
                bookmarked = false,
                archived = false,
                createdAt = now - 10 * hour,
                updatedAt = now - 45 * 60_000L
            ),
            NoteEntity(
                id = "note_raft_seminar",
                title = "Raft Consensus — Lecture 07",
                collectionId = "col_college",
                tagsCsv = "systems,distributed,cs",
                blocksJson = DeimosJsonCodec.encodeBlocks(note3Blocks),
                previewText = note3Blocks.buildPreviewText(),
                wordCount = note3Blocks.computeWordCount(),
                pinned = false,
                bookmarked = true,
                archived = false,
                createdAt = now - 22 * hour,
                updatedAt = now - 3 * hour
            ),
            NoteEntity(
                id = "note_mccloud_gutter",
                title = "The Gutter & Visual Thinking",
                collectionId = "col_books",
                tagsCsv = "comics,ux,reading",
                blocksJson = DeimosJsonCodec.encodeBlocks(note4Blocks),
                previewText = note4Blocks.buildPreviewText(),
                wordCount = note4Blocks.computeWordCount(),
                pinned = false,
                bookmarked = true,
                archived = false,
                createdAt = now - 36 * hour,
                updatedAt = now - 6 * hour
            ),
            NoteEntity(
                id = "note_archived_backlog",
                title = "Q3 Reading Backlog",
                collectionId = "col_books",
                tagsCsv = "books,archive",
                blocksJson = DeimosJsonCodec.encodeBlocks(note5Blocks),
                previewText = note5Blocks.buildPreviewText(),
                wordCount = note5Blocks.computeWordCount(),
                pinned = false,
                bookmarked = false,
                archived = true,
                createdAt = now - 96 * hour,
                updatedAt = now - 48 * hour
            )
        )
        dao.upsertNotes(notes)

        val points = listOf(
            ImportantPointEntity(
                id = "pt_1",
                text = "Every primary container should communicate hierarchy through border weight and typographic scale before adding any decorative accent.",
                level = ImportanceLevel.VERY_IMPORTANT.name,
                noteId = "note_deimos_manifesto",
                noteTitle = "DEIMOS Visual Manifesto",
                blockId = "b1_3",
                createdAt = now - 4 * hour,
                updatedAt = now - 20 * 60_000L
            ),
            ImportantPointEntity(
                id = "pt_2",
                text = "Ship interactive prototype of the Sketchbook Canvas by Friday evening.",
                level = ImportanceLevel.ACTION_REQUIRED.name,
                noteId = "note_deimos_manifesto",
                noteTitle = "DEIMOS Visual Manifesto",
                blockId = "b1_9",
                createdAt = now - 3 * hour,
                updatedAt = now - 25 * 60_000L
            ),
            ImportantPointEntity(
                id = "pt_3",
                text = "Always re-throw CancellationException inside generic try/catch blocks so structured cancellation stays intact.",
                level = ImportanceLevel.IMPORTANT.name,
                noteId = "note_coroutines",
                noteTitle = "Structured Concurrency Field Guide",
                blockId = "b2_4",
                createdAt = now - 8 * hour,
                updatedAt = now - 45 * 60_000L
            ),
            ImportantPointEntity(
                id = "pt_4",
                text = "Ongaro & Ousterhout (2014): In Search of an Understandable Consensus Algorithm — USENIX ATC.",
                level = ImportanceLevel.REFERENCE.name,
                noteId = "note_raft_seminar",
                noteTitle = "Raft Consensus — Lecture 07",
                blockId = "b3_3",
                createdAt = now - 20 * hour,
                updatedAt = now - 3 * hour
            ),
            ImportantPointEntity(
                id = "pt_5",
                text = "What if a knowledge tool used intentional white-space gutters between thoughts so ideas feel like connected scenes rather than endless bullet lists?",
                level = ImportanceLevel.IDEA.name,
                noteId = "note_mccloud_gutter",
                noteTitle = "The Gutter & Visual Thinking",
                blockId = "b4_3",
                createdAt = now - 30 * hour,
                updatedAt = now - 6 * hour
            )
        )
        dao.upsertPoints(points)

        val tasks = listOf(
            TaskEntity("task_1", "Review Distributed Systems Raft paper before seminar", "Focus on Section 5.4 leader completeness proof.", false, TaskPriority.HIGH.name, "col_college", "TODAY", now - 2 * hour),
            TaskEntity("task_2", "Sketch mobile panel layout on DEIMOS Canvas", "Compare 2-column asymmetric dashboard vs single strip.", false, TaskPriority.MEDIUM.name, "col_projects", "TOMORROW", now - 3 * hour),
            TaskEntity("task_3", "Synthesize chapter 3 marginalia from Understanding Comics", "Extract 3 key takeaways into Important Points.", false, TaskPriority.MEDIUM.name, "col_books", "THIS WEEK", now - 5 * hour),
            TaskEntity("task_4", "Configure Room persistence & autosave debounce", "Completed with 600ms debounced flow.", true, TaskPriority.LOW.name, "col_programming", "DONE", now - 12 * hour)
        )
        dao.upsertTasks(tasks)

        val captures = listOf(
            CaptureEntity("cap_1", CaptureKind.QUOTE.name, "\"Less, but better — because it concentrates on the essential aspects.\" — Dieter Rams", false, now - 40 * 60_000L),
            CaptureEntity("cap_2", CaptureKind.IDEA.name, "Manga issue numbers on every collection cover (VOL. 01, VOL. 02) make personal archives feel curated and permanent.", false, now - 2 * hour),
            CaptureEntity("cap_3", CaptureKind.THOUGHT.name, "Writing notes in monochrome immediately removes the urge to waste time color-coding folders.", false, now - 5 * hour)
        )
        dao.upsertCaptures(captures)

        val bookmarks = listOf(
            BookmarkEntity("bm_1", "Grid Systems in Graphic Design — Study Index", "https://typographica.org", "Core mathematical proportions for Swiss editorial typography and modular column spacing.", "typography,swiss,design", now - 6 * hour),
            BookmarkEntity("bm_2", "In Search of an Understandable Consensus Algorithm", "https://raft.github.io/raft.pdf", "Canonical Raft paper covering leader election, log safety, and cluster membership changes.", "distributed,systems,paper", now - 14 * hour)
        )
        dao.upsertBookmarks(bookmarks)

        val today = todayKey()
        dao.upsertJournalEntry(
            JournalEntryEntity(
                dateKey = today,
                prompt = "What single idea today deserves a permanent ink panel?",
                content = "Spent the morning trimming noise from my project notes. Distilling three pages down to five marked points made the real next step obvious. Clarity comes from subtraction.",
                focusStamp = "DEEP WORK",
                highlightsCsv = "Finished DEIMOS visual manifesto|Sketched Raft state transitions|Read 30 pages of McCloud",
                updatedAt = now - 30 * 60_000L
            )
        )

        val starterNodes = listOf(
            CanvasNode("node_core", "DEIMOS\nSECOND BRAIN", 80f, 120f, isSticky = true),
            CanvasNode("node_capture", "01. QUICK CAPTURE\nZero-friction inbox", 420f, 60f, isSticky = false),
            CanvasNode("node_points", "02. MARKED POINTS\n5 Monochrome Tiers", 420f, 250f, isSticky = true),
            CanvasNode("node_canvas", "03. SKETCHBOOK\nVisual Synthesis", 140f, 380f, isSticky = false)
        )
        val starterEdges = listOf(
            CanvasEdge("edge_1", "node_core", "node_capture"),
            CanvasEdge("edge_2", "node_core", "node_points"),
            CanvasEdge("edge_3", "node_points", "node_canvas")
        )
        dao.upsertCanvas(
            CanvasBoardEntity(
                id = "canvas_main",
                title = "System Architecture Sketch",
                nodesJson = DeimosJsonCodec.encodeNodes(starterNodes),
                edgesJson = DeimosJsonCodec.encodeEdges(starterEdges),
                strokesJson = "[]",
                updatedAt = now - 1 * hour
            )
        )
    }
}
