package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BlockType
import com.example.data.CaptureEntity
import com.example.data.CaptureKind
import com.example.data.DeimosDatabase
import com.example.data.DeimosPreferences
import com.example.data.DeimosRepository
import com.example.data.DeimosSection
import com.example.data.DeimosSettingsState
import com.example.data.ImportanceLevel
import com.example.data.ImportantPointEntity
import com.example.data.NoteBlock
import com.example.data.NoteEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeimosViewModel(
    private val repository: DeimosRepository,
    private val preferences: DeimosPreferences
) : ViewModel() {

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val importantPoints: StateFlow<List<ImportantPointEntity>> = repository.importantPoints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val captures: StateFlow<List<CaptureEntity>> = repository.captures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<DeimosSettingsState> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeimosSettingsState())

    private val _currentSection = MutableStateFlow(DeimosSection.HOME)
    val currentSection: StateFlow<DeimosSection> = _currentSection.asStateFlow()

    private val _sectionBackStack = MutableStateFlow<List<DeimosSection>>(emptyList())

    private val _activeNoteId = MutableStateFlow<String?>(null)
    val activeNoteId: StateFlow<String?> = _activeNoteId.asStateFlow()

    private val _isGlobalSearchOpen = MutableStateFlow(false)
    val isGlobalSearchOpen: StateFlow<Boolean> = _isGlobalSearchOpen.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private fun postStatus(message: String) {
        _statusBanner.value = message
    }

    fun navigateTo(section: DeimosSection) {
        if (section != _currentSection.value) {
            _sectionBackStack.value = (_sectionBackStack.value + _currentSection.value).takeLast(10)
        }
        _activeNoteId.value = null
        _currentSection.value = section
    }

    fun openNote(noteId: String) {
        _activeNoteId.value = noteId
    }

    fun closeNoteEditor() {
        _activeNoteId.value = null
    }

    fun popBack(): Boolean {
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

    // --- Notes CRUD ---
    fun createAndOpenNewNote(title: String = "") {
        viewModelScope.launch {
            val created = repository.createNote(
                title = title.ifBlank { "Untitled Note" },
                collectionId = "col_ideas",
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
        tagsCsv: String,
        blocks: List<NoteBlock>
    ) {
        viewModelScope.launch {
            repository.saveNote(existing, title, existing.collectionId, tagsCsv, blocks)
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch { repository.toggleNotePin(note) }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            if (_activeNoteId.value == noteId) {
                _activeNoteId.value = null
            }
            repository.deleteNotePermanently(noteId)
            postStatus("Note deleted")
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
            val destination = if (kind == CaptureKind.IMPORTANT_POINT) "Important Points" else "Quick Capture"
            postStatus("Inked to $destination")
        }
    }

    fun promoteCaptureToNote(capture: CaptureEntity) {
        viewModelScope.launch {
            val created = repository.promoteCaptureToNote(capture)
            openNote(created.id)
            postStatus("Promoted capture to note")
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

    // --- Settings ---
    fun setDarkMonochrome(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkMonochrome(enabled) }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            _activeNoteId.value = null
            repository.clearAllLocalData()
            postStatus("All local data cleared")
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                val db = DeimosDatabase.getInstance(appContext)
                return DeimosViewModel(
                    repository = DeimosRepository(db.deimosDao()),
                    preferences = DeimosPreferences(appContext)
                ) as T
            }
        }
    }
}
