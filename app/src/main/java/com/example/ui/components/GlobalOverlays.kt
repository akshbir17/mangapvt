package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import com.example.data.ImportantPointEntity
import com.example.data.NoteEntity
import com.example.ui.theme.LocalDeimosColors

@Composable
fun GlobalSearchOverlay(
    notes: List<NoteEntity>,
    points: List<ImportantPointEntity>,
    onDismiss: () -> Unit,
    onOpenNote: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchedNotes = remember(notes, q) {
        if (q.isBlank()) notes.filter { !it.archived }.take(6)
        else notes.filter {
            !it.archived && (
                it.title.lowercase().contains(q) ||
                    it.previewText.lowercase().contains(q) ||
                    it.tagsCsv.lowercase().contains(q)
                )
        }
    }
    val matchedPoints = remember(points, q) {
        if (q.isBlank()) points.take(3)
        else points.filter { it.text.lowercase().contains(q) || it.noteTitle.lowercase().contains(q) }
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
                            text = "SEARCH",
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
                    placeholder = { Text("Search notes and marked points...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )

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

                    if (q.isNotBlank() && matchedNotes.isEmpty() && matchedPoints.isEmpty()) {
                        item {
                            MangaEmptyState(
                                title = "No Matches",
                                subtitle = "Nothing in your notebook matched \"$query\"."
                            )
                        }
                    }
                }
            }
        }
    }
}
