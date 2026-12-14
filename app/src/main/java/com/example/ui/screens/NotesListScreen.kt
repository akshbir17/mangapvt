package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NoteEntity
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.theme.LocalDeimosColors

@Composable
fun MyNotesScreen(
    notes: List<NoteEntity>,
    onOpenNote: (String) -> Unit,
    onCreateNote: () -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var searchQuery by remember { mutableStateOf("") }
    var notePendingDelete by remember { mutableStateOf<NoteEntity?>(null) }

    val filteredNotes = remember(notes, searchQuery) {
        val q = searchQuery.trim().lowercase()
        notes.filter { note ->
            !note.archived &&
                (q.isBlank() || note.title.lowercase().contains(q) || note.previewText.lowercase().contains(q) || note.tagsCsv.lowercase().contains(q))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MangaSectionHeader(
                    title = "My Notes",
                    issueTag = "02",
                    trailing = {
                        Text(
                            text = "${filteredNotes.size} PAGES",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notes_search_input"),
                    placeholder = { Text("Filter notes by title, text, or #tag...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Filter notes") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
            }

            if (filteredNotes.isEmpty()) {
                item {
                    MangaEmptyState(
                        title = "Blank Notebook",
                        subtitle = "No notes here yet. Ink a fresh page.",
                        actionLabel = "Create Note",
                        onAction = onCreateNote
                    )
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    val markedCount = remember(note.blocksJson) {
                        note.blocks().count { it.importance != null }
                    }
                    MangaPanelCard(
                        shadowOffset = 4.dp,
                        onClick = { onOpenNote(note.id) },
                        modifier = Modifier.testTag("note_card_${note.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (note.pinned) {
                                    Box(
                                        modifier = Modifier
                                            .background(deimos.invertedSurface)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "PINNED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = deimos.onInvertedSurface
                                        )
                                    }
                                }
                                if (markedCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, deimos.inkBorder)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "[!] $markedCount",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onTogglePin(note) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("note_pin_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin note",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { notePendingDelete = note },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("note_delete_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete note",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = note.previewText.ifBlank { "Empty note page..." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = deimos.mutedText,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                note.tags().take(3).forEach { tag ->
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deimos.mutedText
                                    )
                                }
                            }
                            Text(
                                text = "${note.wordCount} WORDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = deimos.mutedText
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateNote,
            shape = RectangleShape,
            containerColor = deimos.invertedSurface,
            contentColor = deimos.onInvertedSurface,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .border(2.dp, deimos.inkBorder)
                .testTag("create_note_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create new note")
        }
    }

    notePendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { notePendingDelete = null },
            title = { Text("DELETE NOTE?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    text = "Permanently delete \"${target.title}\"? Any marked points inside this note will also be removed.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNote(target.id)
                        notePendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_note_button")
                ) {
                    Text("DELETE")
                }
            },
            dismissButton = {
                TextButton(onClick = { notePendingDelete = null }) {
                    Text("CANCEL")
                }
            }
        )
    }
}
