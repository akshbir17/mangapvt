package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AiAction
import com.example.data.AiAssistantOutput
import com.example.data.BookmarkEntity
import com.example.data.CollectionEntity
import com.example.data.FIREBASE_REQUIRED_NOTICE
import com.example.data.ImportantPointEntity
import com.example.data.NoteEntity
import com.example.data.TaskEntity
import com.example.ui.theme.LocalDeimosColors
import com.example.viewmodel.AiUiState

@Composable
fun GlobalSearchOverlay(
    notes: List<NoteEntity>,
    points: List<ImportantPointEntity>,
    collections: List<CollectionEntity>,
    tasks: List<TaskEntity>,
    bookmarks: List<BookmarkEntity>,
    isAiEnabled: Boolean,
    onDismiss: () -> Unit,
    onOpenNote: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onAskAi: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchedNotes = remember(notes, q) {
        if (q.isBlank()) notes.filter { !it.archived }.take(5)
        else notes.filter { !it.archived && (it.title.lowercase().contains(q) || it.previewText.lowercase().contains(q) || it.tagsCsv.lowercase().contains(q)) }
    }
    val matchedPoints = remember(points, q) {
        if (q.isBlank()) points.take(3)
        else points.filter { it.text.lowercase().contains(q) || it.noteTitle.lowercase().contains(q) }
    }
    val matchedTasks = remember(tasks, q) {
        if (q.isBlank()) emptyList()
        else tasks.filter { it.title.lowercase().contains(q) || it.details.lowercase().contains(q) }
    }
    val matchedCollections = remember(collections, q) {
        if (q.isBlank()) emptyList()
        else collections.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
    }
    val matchedBookmarks = remember(bookmarks, q) {
        if (q.isBlank()) emptyList()
        else bookmarks.filter { it.title.lowercase().contains(q) || it.excerpt.lowercase().contains(q) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(deimos.invertedSurface)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CTRL+K",
                                style = MaterialTheme.typography.labelSmall,
                                color = deimos.onInvertedSurface
                            )
                        }
                        Text(
                            text = "INDEX SEARCH",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_search_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close search")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input"),
                    placeholder = { Text("Search notes, points, collections, tasks, bookmarks...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )

                if (isAiEnabled && query.isNotBlank()) {
                    MangaPanelCard(
                        shadowOffset = 2.dp,
                        onClick = {
                            onDismiss()
                            onAskAi(query)
                        },
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.testTag("search_ask_ai_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Ink AI")
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ASK INK AI ACROSS ARCHIVE",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "Synthesize notes matching \"$query\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = deimos.mutedText
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (matchedNotes.isNotEmpty()) {
                        item {
                            Text(
                                text = "NOTES (${matchedNotes.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.mutedText
                            )
                        }
                        items(matchedNotes, key = { "n_${it.id}" }) { note ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, deimos.inkBorder)
                                    .clickable {
                                        onDismiss()
                                        onOpenNote(note.id)
                                    }
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = note.previewText.ifBlank { "Empty page" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = deimos.mutedText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (matchedPoints.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "IMPORTANT POINTS (${matchedPoints.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.mutedText
                            )
                        }
                        items(matchedPoints, key = { "p_${it.id}" }) { pt ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, deimos.inkBorder)
                                    .clickable {
                                        onDismiss()
                                        if (pt.noteId.isNotBlank()) onOpenNote(pt.noteId)
                                    }
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ImportanceBadge(level = pt.importanceLevel(), compact = true)
                                    Text(
                                        text = pt.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (matchedCollections.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "COLLECTIONS (${matchedCollections.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.mutedText
                            )
                        }
                        items(matchedCollections, key = { "c_${it.id}" }) { col ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, deimos.inkBorder)
                                    .clickable {
                                        onDismiss()
                                        onOpenCollection(col.id)
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(col.name, style = MaterialTheme.typography.titleMedium)
                                Text("VOL. ${col.glyph}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (matchedTasks.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "TASKS (${matchedTasks.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.mutedText
                            )
                        }
                        items(matchedTasks, key = { "t_${it.id}" }) { task ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, deimos.inkBorder)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "${if (task.completed) "[✓]" else "[ ]"} ${task.title}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    if (matchedBookmarks.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "BOOKMARKS (${matchedBookmarks.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.mutedText
                            )
                        }
                        items(matchedBookmarks, key = { "b_${it.id}" }) { bm ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, deimos.inkBorder)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(bm.title, style = MaterialTheme.typography.titleSmall)
                                    if (bm.excerpt.isNotBlank()) {
                                        Text(bm.excerpt, style = MaterialTheme.typography.bodySmall, color = deimos.mutedText)
                                    }
                                }
                            }
                        }
                    }

                    if (q.isNotBlank() && matchedNotes.isEmpty() && matchedPoints.isEmpty() &&
                        matchedTasks.isEmpty() && matchedCollections.isEmpty() && matchedBookmarks.isEmpty()
                    ) {
                        item {
                            MangaEmptyState(
                                title = "No Ink Matches",
                                subtitle = "Nothing in your notebook matched \"$query\"."
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InkAiAssistantDialog(
    contextTitle: String,
    contextText: String,
    uiState: AiUiState,
    onDismiss: () -> Unit,
    onRunAction: (AiAction, String?) -> Unit,
    onInsertOutput: (AiAssistantOutput) -> Unit,
    onSavePoints: (List<String>) -> Unit,
    onSaveTasks: (List<String>) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var customPrompt by remember(contextText) {
        mutableStateOf(contextText.take(280))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(deimos.invertedSurface)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "INK AI",
                                style = MaterialTheme.typography.labelLarge,
                                color = deimos.onInvertedSurface
                            )
                        }
                        Text(
                            text = "THINKING ASSISTANT",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_ai_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close AI assistant")
                    }
                }

                // Required notice when Firebase setup was declined
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.5.dp, deimos.inkBorder)
                        .padding(12.dp)
                        .testTag("ai_firebase_notice")
                ) {
                    Text(
                        text = "NOTICE — $FIREBASE_REQUIRED_NOTICE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (contextTitle.isNotBlank()) {
                    Text(
                        text = "CONTEXT: ${contextTitle.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = deimos.mutedText
                    )
                }

                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_prompt_input"),
                    label = { Text("Concept, rough thought, or question across notes") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )

                Text(
                    text = "SELECT AN ACTION",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiAction.entries.forEach { action ->
                        MangaTagChip(
                            label = "[${action.stamp}] ${action.title}",
                            selected = (uiState as? AiUiState.Success)?.output?.action == action,
                            onClick = { onRunAction(action, customPrompt) },
                            modifier = Modifier.testTag("ai_action_${action.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(thickness = 1.5.dp, color = deimos.inkBorder)

                when (uiState) {
                    AiUiState.Idle -> {
                        MangaPanelCard(withHalftone = true) {
                            Text(
                                text = "CHOOSE AN AI WORKFLOW ABOVE",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Summarize notes, extract marked points, restructure messy outlines, generate tasks, explain concepts, or synthesize across your DEIMOS notebook.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = deimos.mutedText
                            )
                        }
                    }
                    is AiUiState.Loading -> {
                        MangaPanelCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "PREPARING ${uiState.action.title.uppercase()}...",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                    is AiUiState.Error -> {
                        MangaPanelCard {
                            Text(
                                text = "UNABLE TO RUN ACTION",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(uiState.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is AiUiState.Success -> {
                        val output = uiState.output
                        MangaPanelCard(
                            shadowOffset = 4.dp,
                            modifier = Modifier.testTag("ai_output_card")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = output.headline,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, deimos.inkBorder)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "SAMPLE",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = output.body,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (output.suggestedPoints.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                output.suggestedPoints.forEach { pt ->
                                    Text(
                                        text = "[!] $pt",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }

                            if (output.suggestedTasks.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                output.suggestedTasks.forEach { task ->
                                    Text(
                                        text = "[ ] $task",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MangaButton(
                                    text = "Insert into Note",
                                    onClick = { onInsertOutput(output) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_insert_note_button")
                                )
                                if (output.suggestedPoints.isNotEmpty()) {
                                    MangaOutlinedButton(
                                        text = "Save Points",
                                        onClick = { onSavePoints(output.suggestedPoints) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (output.suggestedTasks.isNotEmpty()) {
                                    MangaOutlinedButton(
                                        text = "Add Tasks",
                                        onClick = { onSaveTasks(output.suggestedTasks) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
