package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.example.data.BookmarkEntity
import com.example.data.CollectionEntity
import com.example.data.NoteEntity
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors

@Composable
fun CollectionsScreen(
    collections: List<CollectionEntity>,
    notes: List<NoteEntity>,
    onOpenCollection: (String) -> Unit,
    onCreateNoteInCollection: (String) -> Unit,
    onCreateCollection: (String, String, String, String) -> Unit,
    onDeleteCollection: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var showCreateDialog by remember { mutableStateOf(false) }
    val activeNotes = remember(notes) { notes.filter { !it.archived } }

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
                    title = "Collections",
                    issueTag = "05",
                    trailing = {
                        Text(
                            text = "${collections.size} VOLUMES",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }

            if (collections.isEmpty()) {
                item {
                    MangaEmptyState(
                        title = "No Volumes Yet",
                        subtitle = "Create collections like College, Projects, Programming, or Research.",
                        actionLabel = "New Collection",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(collections, key = { it.id }) { col ->
                    val colNotes = activeNotes.filter { it.collectionId == col.id }
                    val wordSum = colNotes.sumOf { it.wordCount }
                    MangaPanelCard(
                        shadowOffset = 4.dp,
                        withHalftone = true,
                        onClick = { onOpenCollection(col.id) },
                        modifier = Modifier.testTag("collection_card_${col.id}")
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
                                        text = "VOL. ${col.glyph}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deimos.onInvertedSurface
                                    )
                                }
                                Text(
                                    text = col.name.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                            if (col.sortOrder >= 99) {
                                IconButton(
                                    onClick = { onDeleteCollection(col.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete collection",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (col.description.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = col.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = deimos.mutedText
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${colNotes.size} NOTES · ${wordSum}W",
                                style = MaterialTheme.typography.labelMedium
                            )
                            MangaTagChip(
                                label = "+ ADD NOTE",
                                onClick = { onCreateNoteInCollection(col.id) }
                            )
                        }

                        val tags = col.tags()
                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                tags.take(4).forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, deimos.inkBorder)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("#$tag", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            shape = RectangleShape,
            containerColor = deimos.invertedSurface,
            contentColor = deimos.onInvertedSurface,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .border(2.dp, deimos.inkBorder)
                .testTag("add_collection_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create collection")
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var glyph by remember { mutableStateOf("VIII") }
        var tags by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("NEW COLLECTION", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Collection Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Overview") },
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                    OutlinedTextField(
                        value = glyph,
                        onValueChange = { glyph = it.take(4) },
                        label = { Text("Volume Number (e.g. VIII)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (comma separated)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateCollection(name, desc, glyph, tags)
                            showCreateDialog = false
                        }
                    }
                ) { Text("CREATE") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
fun BookmarksScreen(
    notes: List<NoteEntity>,
    bookmarks: List<BookmarkEntity>,
    onOpenNote: (String) -> Unit,
    onToggleNoteBookmark: (NoteEntity) -> Unit,
    onAddBookmark: (String, String, String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var showAddDialog by remember { mutableStateOf(false) }
    val bookmarkedNotes = remember(notes) { notes.filter { !it.archived && it.bookmarked } }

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
                    title = "Bookmarks",
                    issueTag = "06",
                    trailing = {
                        Text(
                            text = "${bookmarkedNotes.size + bookmarks.size} SAVED",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }

            if (bookmarkedNotes.isNotEmpty()) {
                item {
                    Text(
                        text = "BOOKMARKED NOTES",
                        style = MaterialTheme.typography.labelLarge,
                        color = deimos.mutedText
                    )
                }
                items(bookmarkedNotes, key = { "bn_${it.id}" }) { note ->
                    MangaPanelCard(
                        shadowOffset = 3.dp,
                        onClick = { onOpenNote(note.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onToggleNoteBookmark(note) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = "Remove note bookmark")
                            }
                        }
                        Text(
                            text = note.previewText.ifBlank { "Bookmarked page" },
                            style = MaterialTheme.typography.bodySmall,
                            color = deimos.mutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item {
                Text(
                    text = "REFERENCE LIBRARY",
                    style = MaterialTheme.typography.labelLarge,
                    color = deimos.mutedText
                )
            }

            if (bookmarks.isEmpty() && bookmarkedNotes.isEmpty()) {
                item {
                    MangaEmptyState(
                        title = "No Bookmarks",
                        subtitle = "Bookmark important notes or save reference links and passages.",
                        actionLabel = "Save Bookmark",
                        onAction = { showAddDialog = true }
                    )
                }
            } else {
                items(bookmarks, key = { it.id }) { bm ->
                    MangaPanelCard(shadowOffset = 4.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bm.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteBookmark(bm.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Delete bookmark",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (bm.sourceUrl.isNotBlank()) {
                            Text(
                                text = bm.sourceUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = deimos.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (bm.excerpt.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(bm.excerpt, style = MaterialTheme.typography.bodyMedium)
                        }
                        val tags = bm.tags()
                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                tags.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, deimos.inkBorder)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("#$tag", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = RectangleShape,
            containerColor = deimos.invertedSurface,
            contentColor = deimos.onInvertedSurface,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .border(2.dp, deimos.inkBorder)
                .testTag("add_bookmark_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add bookmark")
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var excerpt by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("SAVE BOOKMARK", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL or Source") }, singleLine = true)
                    OutlinedTextField(value = excerpt, onValueChange = { excerpt = it }, label = { Text("Key Passage / Note") }, minLines = 2)
                    OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (comma separated)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddBookmark(title, url, excerpt, tags)
                            showAddDialog = false
                        }
                    }
                ) { Text("SAVE") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("CANCEL") }
            }
        )
    }
}
