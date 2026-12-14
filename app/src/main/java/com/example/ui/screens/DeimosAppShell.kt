package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiAction
import com.example.data.DeimosSection
import com.example.ui.components.GlobalSearchOverlay
import com.example.ui.components.InkAiAssistantDialog
import com.example.ui.theme.LocalDeimosColors
import com.example.viewmodel.DeimosViewModel
import kotlinx.coroutines.launch

private val CORE_BOTTOM_TABS = listOf(
    DeimosSection.HOME,
    DeimosSection.MY_NOTES,
    DeimosSection.QUICK_CAPTURE,
    DeimosSection.IMPORTANT_POINTS
)

private fun sectionIcon(section: DeimosSection): ImageVector = when (section) {
    DeimosSection.HOME -> Icons.Default.Home
    DeimosSection.MY_NOTES -> Icons.Default.Description
    DeimosSection.QUICK_CAPTURE -> Icons.Default.Bolt
    DeimosSection.IMPORTANT_POINTS -> Icons.Default.PriorityHigh
    DeimosSection.COLLECTIONS -> Icons.Default.Folder
    DeimosSection.BOOKMARKS -> Icons.Default.Bookmark
    DeimosSection.DAILY_JOURNAL -> Icons.Default.MenuBook
    DeimosSection.TASKS -> Icons.Default.CheckBox
    DeimosSection.CANVAS -> Icons.Default.Brush
    DeimosSection.ARCHIVE -> Icons.Default.Archive
    DeimosSection.SETTINGS -> Icons.Default.Settings
}

@Composable
fun DeimosAppShell(viewModel: DeimosViewModel) {
    val deimos = LocalDeimosColors.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val points by viewModel.importantPoints.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val captures by viewModel.captures.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val journalEntries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val canvases by viewModel.canvases.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val activeNoteId by viewModel.activeNoteId.collectAsStateWithLifecycle()
    val selectedCollectionFilter by viewModel.selectedCollectionFilter.collectAsStateWithLifecycle()
    val isGlobalSearchOpen by viewModel.isGlobalSearchOpen.collectAsStateWithLifecycle()
    val isAiSheetOpen by viewModel.isAiSheetOpen.collectAsStateWithLifecycle()
    val aiContextTitle by viewModel.aiContextTitle.collectAsStateWithLifecycle()
    val aiContextText by viewModel.aiContextText.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    BackHandler(enabled = drawerState.isOpen || activeNoteId != null || currentSection != DeimosSection.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.popBack()
        }
    }

    val activeNote = remember(notes, activeNoteId) {
        activeNoteId?.let { id -> notes.firstOrNull { it.id == id } }
    }

    val keyboardModifier = Modifier.onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown && event.isCtrlPressed) {
            when {
                event.key == Key.K -> {
                    viewModel.openGlobalSearch()
                    true
                }
                event.key == Key.N && event.isShiftPressed -> {
                    viewModel.navigateTo(DeimosSection.QUICK_CAPTURE)
                    true
                }
                else -> false
            }
        } else false
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(keyboardModifier)
    ) {
        val isExpandedWidth = maxWidth >= 840.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            if (activeNote != null) {
                Box(
                    modifier = contentModifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    NoteEditorScreen(
                        note = activeNote,
                        collections = collections,
                        isAiEnabled = settings.isAiEnabled,
                        onBack = { viewModel.closeNoteEditor() },
                        onSave = { existing, title, colId, tags, blocks ->
                            viewModel.saveNoteChanges(existing, title, colId, tags, blocks)
                        },
                        onTogglePin = { viewModel.toggleNotePin(it) },
                        onToggleBookmark = { viewModel.toggleNoteBookmark(it) },
                        onToggleArchive = { viewModel.toggleNoteArchive(it) },
                        onOpenAi = { title, body, noteId ->
                            viewModel.openAiSheet(title, body, noteId)
                        }
                    )
                }
            } else {
                Scaffold(
                    modifier = contentModifier,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .statusBarsPadding()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (!isExpandedWidth) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("open_drawer_button")
                                        ) {
                                            Icon(Icons.Default.Menu, contentDescription = "Open Manga Index menu")
                                        }
                                    } else {
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(deimos.invertedSurface)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "DEIMOS",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = deimos.onInvertedSurface
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = currentSection.label.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = deimos.mutedText
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.openGlobalSearch() },
                                        modifier = Modifier.testTag("topbar_search_button")
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = "Global search")
                                    }
                                    if (settings.isAiEnabled) {
                                        IconButton(
                                            onClick = { viewModel.openAiSheet() },
                                            modifier = Modifier.testTag("topbar_ai_button")
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = "Ink AI assistant")
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 1.75.dp, color = deimos.inkBorder)
                        }
                    },
                    bottomBar = {
                        if (!isExpandedWidth) {
                            DeimosBottomBar(
                                currentSection = currentSection,
                                onSelectSection = { viewModel.navigateTo(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .then(if (isExpandedWidth) Modifier.navigationBarsPadding() else Modifier)
                    ) {
                        Crossfade(
                            targetState = currentSection,
                            animationSpec = tween(durationMillis = 180),
                            label = "section_crossfade"
                        ) { section ->
                            when (section) {
                                DeimosSection.HOME -> HomeDashboardScreen(
                                    notes = notes,
                                    points = points,
                                    collections = collections,
                                    tasks = tasks,
                                    isAiEnabled = settings.isAiEnabled,
                                    onOpenSearch = { viewModel.openGlobalSearch() },
                                    onCreateNote = { title -> viewModel.createAndOpenNewNote(title = title) },
                                    onOpenNote = { viewModel.openNote(it) },
                                    onNavigateSection = { sec, colId -> viewModel.navigateTo(sec, colId) },
                                    onToggleTask = { viewModel.toggleTask(it) },
                                    onOpenAi = { viewModel.openAiSheet() }
                                )
                                DeimosSection.MY_NOTES -> MyNotesScreen(
                                    notes = notes,
                                    collections = collections,
                                    initialCollectionFilter = selectedCollectionFilter,
                                    onOpenNote = { viewModel.openNote(it) },
                                    onCreateNote = { colId -> viewModel.createAndOpenNewNote(collectionId = colId) },
                                    onTogglePin = { viewModel.toggleNotePin(it) },
                                    onToggleBookmark = { viewModel.toggleNoteBookmark(it) },
                                    onArchiveNote = { viewModel.toggleNoteArchive(it) }
                                )
                                DeimosSection.QUICK_CAPTURE -> QuickCaptureScreen(
                                    captures = captures,
                                    isAiEnabled = settings.isAiEnabled,
                                    onSubmitCapture = { kind, text, imp ->
                                        viewModel.submitQuickCapture(kind, text, imp)
                                    },
                                    onPromoteCapture = { viewModel.promoteCaptureToNote(it) },
                                    onDeleteCapture = { viewModel.deleteCapture(it) },
                                    onStructureWithAi = { text ->
                                        viewModel.openAiSheet(title = "Rough Capture", text = text)
                                        viewModel.runAiAction(AiAction.CONVERT_THOUGHT, text)
                                    }
                                )
                                DeimosSection.IMPORTANT_POINTS -> ImportantPointsScreen(
                                    points = points,
                                    onOpenNote = { viewModel.openNote(it) },
                                    onAddPoint = { text, level -> viewModel.addStandalonePoint(text, level) },
                                    onUpdatePoint = { pt, text, level -> viewModel.updateImportantPoint(pt, text, level) },
                                    onDeletePoint = { viewModel.deleteImportantPoint(it) }
                                )
                                DeimosSection.COLLECTIONS -> CollectionsScreen(
                                    collections = collections,
                                    notes = notes,
                                    onOpenCollection = { colId -> viewModel.navigateTo(DeimosSection.MY_NOTES, colId) },
                                    onCreateNoteInCollection = { colId -> viewModel.createAndOpenNewNote(collectionId = colId) },
                                    onCreateCollection = { name, desc, glyph, tags ->
                                        viewModel.createCollection(name, desc, glyph, tags)
                                    },
                                    onDeleteCollection = { viewModel.deleteCollection(it) }
                                )
                                DeimosSection.BOOKMARKS -> BookmarksScreen(
                                    notes = notes,
                                    bookmarks = bookmarks,
                                    onOpenNote = { viewModel.openNote(it) },
                                    onToggleNoteBookmark = { viewModel.toggleNoteBookmark(it) },
                                    onAddBookmark = { t, u, e, tags -> viewModel.addBookmark(t, u, e, tags) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) }
                                )
                                DeimosSection.DAILY_JOURNAL -> DailyJournalScreen(
                                    entries = journalEntries,
                                    onSaveEntry = { viewModel.saveJournalEntry(it) }
                                )
                                DeimosSection.TASKS -> TasksScreen(
                                    tasks = tasks,
                                    collections = collections,
                                    onAddTask = { t, d, p, c, due -> viewModel.addTask(t, d, p, c, due) },
                                    onToggleTask = { viewModel.toggleTask(it) },
                                    onDeleteTask = { viewModel.deleteTask(it) }
                                )
                                DeimosSection.CANVAS -> CanvasScreen(
                                    canvases = canvases,
                                    onSaveCanvas = { viewModel.saveCanvas(it) },
                                    onCreateCanvas = { viewModel.createCanvas(it) }
                                )
                                DeimosSection.ARCHIVE -> ArchiveScreen(
                                    notes = notes,
                                    onRestoreNote = { viewModel.toggleNoteArchive(it) },
                                    onDeleteNotePermanently = { viewModel.deleteNotePermanently(it) }
                                )
                                DeimosSection.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    notesCount = notes.count { !it.archived },
                                    pointsCount = points.size,
                                    onSetDarkMode = { viewModel.setDarkMonochrome(it) },
                                    onSetAiEnabled = { viewModel.setAiEnabled(it) },
                                    onReloadSampleNotebook = { viewModel.reloadStarterNotebook() }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isExpandedWidth) {
            Row(modifier = Modifier.fillMaxSize()) {
                MangaIndexSidebarContent(
                    currentSection = currentSection,
                    notesCount = notes.count { !it.archived },
                    pointsCount = points.size,
                    tasksCount = tasks.count { !it.completed },
                    onSelectSection = { viewModel.navigateTo(it) },
                    modifier = Modifier
                        .width(268.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(deimos.inkBorder)
                )
                mainContent(Modifier.weight(1f))
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = activeNote == null,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerShape = RectangleShape,
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(288.dp)
                            .border(2.dp, deimos.inkBorder)
                    ) {
                        MangaIndexSidebarContent(
                            currentSection = currentSection,
                            notesCount = notes.count { !it.archived },
                            pointsCount = points.size,
                            tasksCount = tasks.count { !it.completed },
                            onSelectSection = { section ->
                                viewModel.navigateTo(section)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                mainContent(Modifier.fillMaxSize())
            }
        }
    }

    if (isGlobalSearchOpen) {
        GlobalSearchOverlay(
            notes = notes,
            points = points,
            collections = collections,
            tasks = tasks,
            bookmarks = bookmarks,
            isAiEnabled = settings.isAiEnabled,
            onDismiss = { viewModel.closeGlobalSearch() },
            onOpenNote = { viewModel.openNote(it) },
            onOpenCollection = { colId -> viewModel.navigateTo(DeimosSection.MY_NOTES, colId) },
            onAskAi = { query ->
                viewModel.openAiSheet(title = "Archive Query", text = query)
                viewModel.runAiAction(AiAction.SEARCH_NOTES, query)
            }
        )
    }

    if (isAiSheetOpen && settings.isAiEnabled) {
        InkAiAssistantDialog(
            contextTitle = aiContextTitle,
            contextText = aiContextText,
            uiState = aiUiState,
            onDismiss = { viewModel.closeAiSheet() },
            onRunAction = { action, customInput -> viewModel.runAiAction(action, customInput) },
            onInsertOutput = { viewModel.insertAiOutputIntoActiveNote(it) },
            onSavePoints = { viewModel.saveAiSuggestedPoints(it) },
            onSaveTasks = { viewModel.saveAiSuggestedTasks(it) }
        )
    }
}

@Composable
private fun MangaIndexSidebarContent(
    currentSection: DeimosSection,
    notesCount: Int,
    pointsCount: Int,
    tasksCount: Int,
    onSelectSection: (DeimosSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val deimos = LocalDeimosColors.current
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "DEIMOS",
            style = MaterialTheme.typography.displayMedium
        )
        Text(
            text = "THE MONOCHROME THINKING SPACE",
            style = MaterialTheme.typography.labelSmall,
            color = deimos.mutedText
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(thickness = 2.dp, color = deimos.inkBorder)
        Spacer(Modifier.height(6.dp))

        DeimosSection.entries.forEach { section ->
            val selected = currentSection == section
            val bg = if (selected) deimos.invertedSurface else MaterialTheme.colorScheme.surface
            val fg = if (selected) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
            val badgeCount = when (section) {
                DeimosSection.MY_NOTES -> notesCount.toString()
                DeimosSection.IMPORTANT_POINTS -> pointsCount.toString()
                DeimosSection.TASKS -> tasksCount.toString()
                else -> null
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .background(bg)
                    .then(
                        if (selected) Modifier.border(1.5.dp, deimos.inkBorder)
                        else Modifier
                    )
                    .clickable { onSelectSection(section) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("drawer_nav_${section.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = section.issueCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.65f)
                    )
                    Icon(
                        imageVector = sectionIcon(section),
                        contentDescription = section.label,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = section.label.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = fg
                    )
                }
                if (badgeCount != null) {
                    Text(
                        text = badgeCount,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeimosBottomBar(
    currentSection: DeimosSection,
    onSelectSection: (DeimosSection) -> Unit
) {
    val deimos = LocalDeimosColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.75.dp, color = deimos.inkBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CORE_BOTTOM_TABS.forEach { section ->
                val selected = currentSection == section
                val bg = if (selected) deimos.invertedSurface else MaterialTheme.colorScheme.surface
                val fg = if (selected) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(bg)
                        .clickable { onSelectSection(section) }
                        .testTag("bottom_tab_${section.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = sectionIcon(section),
                        contentDescription = section.label,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when (section) {
                            DeimosSection.HOME -> "HOME"
                            DeimosSection.MY_NOTES -> "NOTES"
                            DeimosSection.QUICK_CAPTURE -> "CAPTURE"
                            DeimosSection.IMPORTANT_POINTS -> "POINTS"
                            else -> section.label.uppercase()
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = fg
                    )
                }
            }
        }
    }
}
