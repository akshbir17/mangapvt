package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiAction
import com.example.data.AiAssistantOutput
import com.example.data.BlockType
import com.example.data.BookmarkEntity
import com.example.data.CanvasBoardEntity
import com.example.data.CaptureEntity
import com.example.data.CaptureKind
import com.example.data.CollectionEntity
import com.example.data.DeimosAiRepository
import com.example.data.DeimosDatabase
import com.example.data.DeimosPreferences
import com.example.data.DeimosRepository
import com.example.data.DeimosSection
import com.example.data.DeimosSettingsState
import com.example.data.DeimosStarterSeed
import com.example.data.ImportanceLevel
import com.example.data.ImportantPointEntity
import com.example.data.JournalEntryEntity
import com.example.data.NoteBlock
import com.example.data.NoteEntity
import com.example.data.PlaceholderDeimosAiRepository
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiUiState {
    data object Idle : AiUiState
    data class Loading(val action: AiAction) : AiUiState
    data class Success(val output: AiAssistantOutput) : AiUiState
    data class Error(val message: String) : AiUiState
}

class DeimosViewModel(
    private val repository: DeimosRepository,
    private val preferences: DeimosPreferences,
    private val aiRepository: DeimosAiRepository
) : ViewModel() {

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val importantPoints: StateFlow<List<ImportantPointEntity>> = repository.importantPoints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<CollectionEntity>> = repository.collections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val captures: StateFlow<List<CaptureEntity>> = repository.captures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntryEntity>> = repository.journalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val canvases: StateFlow<List<CanvasBoardEntity>> = repository.canvases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<DeimosSettingsState> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeimosSettingsState())

    private val _currentSection = MutableStateFlow(DeimosSection.HOME)
    val currentSection: StateFlow<DeimosSection> = _currentSection.asStateFlow()

    private val _sectionBackStack = MutableStateFlow<List<DeimosSection>>(emptyList())

    private val _activeNoteId = MutableStateFlow<String?>(null)
    val activeNoteId: StateFlow<String?> = _activeNoteId.asStateFlow()

    private val _selectedCollectionFilter = MutableStateFlow<String?>(null)
    val selectedCollectionFilter: StateFlow<String?> = _selectedCollectionFilter.asStateFlow()

    private val _isGlobalSearchOpen = MutableStateFlow(false)
    val isGlobalSearchOpen: StateFlow<Boolean> = _isGlobalSearchOpen.asStateFlow()

    private val _isAiSheetOpen = MutableStateFlow(false)
    val isAiSheetOpen: StateFlow<Boolean> = _isAiSheetOpen.asStateFlow()

    private val _aiContextTitle = MutableStateFlow("")
    val aiContextTitle: StateFlow<String> = _aiContextTitle.asStateFlow()

    private val _aiContextText = MutableStateFlow("")
    val aiContextText: StateFlow<String> = _aiContextText.asStateFlow()

    private val _aiContextNoteId = MutableStateFlow<String?>(null)
    val aiContextNoteId: StateFlow<String?> = _aiContextNoteId.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private fun postStatus(message: String) {
        _statusBanner.value = message
    }

    fun navigateTo(section: DeimosSection, collectionFilter: String? = null) {
        if (section != _currentSection.value) {
            _sectionBackStack.value = (_sectionBackStack.value + _currentSection.value).takeLast(12)
        }
        _activeNoteId.value = null
        _selectedCollectionFilter.value = collectionFilter
        _currentSection.value = section
    }

    fun openNote(noteId: String) {
        _activeNoteId.value = noteId
    }

    fun closeNoteEditor() {
        _activeNoteId.value = null
    }

    fun popBack(): Boolean {
        if (_isAiSheetOpen.value) {
            closeAiSheet()
            return true
        }
        if (_isGlobalSearchOpen.value) {
            closeGlobalSearch()
            return true
        }
        if (_activeNoteId.value != null) {
            _activeNoteId.value = null
            return true
        }
        val stack = _sectionBackStack.value
        if (stack.isNotEmpty()) {
            _currentSection.value = stack.last()
            _sectionBackStack.value = stack.dropLast(1)
            return true
        }
        if (_currentSection.value != DeimosSection.HOME) {
            _currentSection.value = DeimosSection.HOME
            return true
        }
        return false
    }

    fun openGlobalSearch() {
        _isGlobalSearchOpen.value = true
    }

    fun closeGlobalSearch() {
        _isGlobalSearchOpen.value = false
    }

    fun openAiSheet(title: String = "", text: String = "", noteId: String? = null) {
        if (!settings.value.isAiEnabled) return
        _aiContextTitle.value = title
        _aiContextText.value = text
        _aiContextNoteId.value = noteId
        _aiUiState.value = AiUiState.Idle
        _isAiSheetOpen.value = true
    }

    fun closeAiSheet() {
        _isAiSheetOpen.value = false
    }

    fun runAiAction(action: AiAction, customInput: String? = null) {
        val promptInput = (customInput ?: _aiContextText.value).ifBlank { _aiContextTitle.value }
        viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading(action)
            val result = aiRepository.runAction(
                action = action,
                inputText = promptInput,
                noteTitle = _aiContextTitle.value,
                contextNotes = notes.value
            )
            _aiUiState.value = result.fold(
                onSuccess = { AiUiState.Success(it) },
                onFailure = { AiUiState.Error(it.message ?: "AI action failed") }
            )
        }
    }

    fun insertAiOutputIntoActiveNote(output: AiAssistantOutput) {
        val targetId = _aiContextNoteId.value ?: _activeNoteId.value
        viewModelScope.launch {
            if (targetId != null) {
                val existing = notes.value.firstOrNull { it.id == targetId }
                if (existing != null) {
                    val blocks = existing.blocks().toMutableList()
                    blocks.add(NoteBlock(type = BlockType.HEADING_2, text = output.headline))
                    blocks.add(NoteBlock(type = BlockType.PARAGRAPH, text = output.body))
                    repository.saveNote(
                        existing = existing,
                        title = existing.title,
                        collectionId = existing.collectionId,
                        tagsCsv = existing.tagsCsv,
                        blocks = blocks
                    )
                    postStatus("Inserted sample AI block into note")
                    closeAiSheet()
                    return@launch
                }
            }
            val created = repository.createNote(
                title = output.headline.take(60),
                collectionId = "col_ideas",
                tagsCsv = "ai-draft",
                initialBlocks = listOf(
                    NoteBlock(type = BlockType.HEADING_1, text = output.headline),
                    NoteBlock(type = BlockType.PARAGRAPH, text = output.body)
                )
            )
            closeAiSheet()
            openNote(created.id)
            postStatus("Created note from sample AI draft")
        }
    }

    fun saveAiSuggestedPoints(points: List<String>) {
        viewModelScope.launch {
            val title = _aiContextTitle.value.ifBlank { "Ink AI Extract" }
            val noteId = _aiContextNoteId.value.orEmpty()
            points.forEach { text ->
                repository.upsertImportantPoint(
                    ImportantPointEntity(
                        text = text,
                        level = ImportanceLevel.IMPORTANT.name,
                        noteId = noteId,
                        noteTitle = title
                    )
                )
            }
            postStatus("Saved ${points.size} important points")
            closeAiSheet()
        }
    }

    fun saveAiSuggestedTasks(taskTitles: List<String>) {
        viewModelScope.launch {
            taskTitles.forEach { title ->
                repository.addTask(
                    title = title,
                    details = "Generated from ${_aiContextTitle.value.ifBlank { "DEIMOS" }}",
                    priority = TaskPriority.MEDIUM,
                    collectionId = "col_projects",
                    dueLabel = "NEXT"
                )
            }
            postStatus("Added ${taskTitles.size} tasks to Tasks")
            closeAiSheet()
        }
    }

    // --- Notes CRUD ---
    fun createAndOpenNewNote(
        title: String = "",
        collectionId: String = _selectedCollectionFilter.value ?: "col_ideas"
    ) {
        viewModelScope.launch {
            val created = repository.createNote(
                title = title.ifBlank { "Untitled Note" },
                collectionId = collectionId,
                initialBlocks = listOf(
                    NoteBlock(type = BlockType.HEADING_1, text = title.ifBlank { "" }),
                    NoteBlock(type = BlockType.PARAGRAPH, text = "")
                )
            )
            _activeNoteId.value = created.id
        }
    }

    fun saveNoteChanges(
        existing: NoteEntity,
        title: String,
        collectionId: String,
        tagsCsv: String,
        blocks: List<NoteBlock>
    ) {
        viewModelScope.launch {
            repository.saveNote(existing, title, collectionId, tagsCsv, blocks)
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch { repository.toggleNotePin(note) }
    }

    fun toggleNoteBookmark(note: NoteEntity) {
        viewModelScope.launch { repository.toggleNoteBookmark(note) }
    }

    fun toggleNoteArchive(note: NoteEntity) {
        viewModelScope.launch {
            repository.toggleNoteArchive(note)
            if (!note.archived && _activeNoteId.value == note.id) {
                _activeNoteId.value = null
            }
            postStatus(if (note.archived) "Restored note from Archive" else "Moved note to Archive")
        }
    }

    fun deleteNotePermanently(noteId: String) {
        viewModelScope.launch {
            repository.deleteNotePermanently(noteId)
            if (_activeNoteId.value == noteId) _activeNoteId.value = null
            postStatus("Note permanently deleted")
        }
    }

    // --- Quick Capture ---
    fun submitQuickCapture(
        kind: CaptureKind,
        content: String,
        importance: ImportanceLevel = ImportanceLevel.IMPORTANT
    ) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.quickCapture(kind, content, importance)
            val destination = when (kind) {
                CaptureKind.TASK -> "Tasks"
                CaptureKind.IMPORTANT_POINT -> "Important Points"
                else -> "Quick Capture Inbox"
            }
            postStatus("Inked to $destination")
        }
    }

    fun promoteCaptureToNote(capture: CaptureEntity, collectionId: String = "col_ideas") {
        viewModelScope.launch {
            val created = repository.promoteCaptureToNote(capture, collectionId)
            openNote(created.id)
            postStatus("Promoted capture to full note")
        }
    }

    fun deleteCapture(id: String) {
        viewModelScope.launch { repository.deleteCapture(id) }
    }

    // --- Important Points ---
    fun addStandalonePoint(text: String, level: ImportanceLevel) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.upsertImportantPoint(
                ImportantPointEntity(
                    text = text.trim(),
                    level = level.name,
                    noteTitle = "Standalone Point"
                )
            )
            postStatus("Marked new ${level.displayName} point")
        }
    }

    fun updateImportantPoint(point: ImportantPointEntity, newText: String, newLevel: ImportanceLevel) {
        if (newText.isBlank()) return
        viewModelScope.launch {
            repository.upsertImportantPoint(point.copy(text = newText.trim(), level = newLevel.name))
            postStatus("Updated marked point")
        }
    }

    fun deleteImportantPoint(point: ImportantPointEntity) {
        viewModelScope.launch {
            repository.deleteImportantPoint(point)
            postStatus("Removed importance marker")
        }
    }

    // --- Collections ---
    fun createCollection(name: String, description: String, glyph: String, tagsCsv: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCollection(name, description, glyph, tagsCsv)
            postStatus("Created collection \"$name\"")
        }
    }

    fun deleteCollection(id: String) {
        viewModelScope.launch {
            repository.deleteCollection(id)
            postStatus("Deleted collection")
        }
    }

    // --- Tasks ---
    fun addTask(
        title: String,
        details: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        collectionId: String = "",
        dueLabel: String = "TODAY"
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(title, details, priority, collectionId, dueLabel)
            postStatus("Task added")
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch { repository.deleteTask(id) }
    }

    // --- Bookmarks ---
    fun addBookmark(title: String, sourceUrl: String, excerpt: String, tagsCsv: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addBookmark(title, sourceUrl, excerpt, tagsCsv)
            postStatus("Bookmark saved")
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch { repository.deleteBookmark(id) }
    }

    // --- Daily Journal ---
    fun saveJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repository.saveJournalEntry(entry)
        }
    }

    // --- Canvas ---
    fun saveCanvas(board: CanvasBoardEntity) {
        viewModelScope.launch { repository.saveCanvas(board) }
    }

    fun createCanvas(title: String) {
        viewModelScope.launch {
            repository.createCanvas(title)
            postStatus("Created new canvas board")
        }
    }

    fun deleteCanvas(id: String) {
        viewModelScope.launch { repository.deleteCanvas(id) }
    }

    // --- Settings ---
    fun setDarkMonochrome(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkMonochrome(enabled) }
    }

    fun setAiEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAiEnabled(enabled)
            if (!enabled) _isAiSheetOpen.value = false
        }
    }

    fun reloadStarterNotebook() {
        viewModelScope.launch {
            repository.reloadSampleWorkspace()
            postStatus("Starter manga notebook restored")
        }
    }

    fun todayJournalKey(): String = DeimosStarterSeed.todayKey()

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                val db = DeimosDatabase.getInstance(appContext)
                return DeimosViewModel(
                    repository = DeimosRepository(db.deimosDao()),
                    preferences = DeimosPreferences(appContext),
                    aiRepository = PlaceholderDeimosAiRepository()
                ) as T
            }
        }
    }
}
