package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import com.example.data.CollectionEntity
import com.example.data.NoteEntity
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors

@Composable
fun MyNotesScreen(
    notes: List<NoteEntity>,
    collections: List<CollectionEntity>,
    initialCollectionFilter: String?,
    onOpenNote: (String) -> Unit,
    onCreateNote: (String) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onToggleBookmark: (NoteEntity) -> Unit,
    onArchiveNote: (NoteEntity) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCollectionId by remember(initialCollectionFilter) { mutableStateOf(initialCollectionFilter) }

    val collectionMap = remember(collections) { collections.associateBy { it.id } }
    val filteredNotes = remember(notes, searchQuery, selectedCollectionId) {
        val q = searchQuery.trim().lowercase()
        notes.filter { note ->
            !note.archived &&
                (selectedCollectionId == null || note.collectionId == selectedCollectionId) &&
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
                    title = selectedCollectionId?.let { collectionMap[it]?.name } ?: "My Notes",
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

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MangaTagChip(
                        label = "ALL",
                        selected = selectedCollectionId == null,
                        onClick = { selectedCollectionId = null }
                    )
                    collections.forEach { col ->
                        MangaTagChip(
                            label = col.name.uppercase(),
                            selected = selectedCollectionId == col.id,
                            onClick = {
                                selectedCollectionId = if (selectedCollectionId == col.id) null else col.id
                            }
                        )
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    MangaEmptyState(
                        title = "Blank Volume",
                        subtitle = "No notes match this filter yet. Ink a fresh page.",
                        actionLabel = "Create Note",
                        onAction = { onCreateNote(selectedCollectionId ?: "col_ideas") }
                    )
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    val colName = collectionMap[note.collectionId]?.name ?: "Notes"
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
                                Box(
                                    modifier = Modifier
                                        .background(deimos.invertedSurface)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = colName.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deimos.onInvertedSurface
                                    )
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
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin note",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(note) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (note.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Bookmark note",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onArchiveNote(note) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Archive,
                                        contentDescription = "Archive note",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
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
            onClick = { onCreateNote(selectedCollectionId ?: "col_ideas") },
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
}
