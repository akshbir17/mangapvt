package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.unit.dp
import com.example.data.ImportanceLevel
import com.example.data.ImportantPointEntity
import com.example.ui.components.ImportanceBadge
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaSpeechCallout
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors

@Composable
fun ImportantPointsScreen(
    points: List<ImportantPointEntity>,
    onOpenNote: (String) -> Unit,
    onAddPoint: (String, ImportanceLevel) -> Unit,
    onUpdatePoint: (ImportantPointEntity, String, ImportanceLevel) -> Unit,
    onDeletePoint: (ImportantPointEntity) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf<ImportanceLevel?>(null) }
    var editingPoint by remember { mutableStateOf<ImportantPointEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(points, searchQuery, selectedLevel) {
        val q = searchQuery.trim().lowercase()
        points.filter { pt ->
            (selectedLevel == null || pt.importanceLevel() == selectedLevel) &&
                (q.isBlank() || pt.text.lowercase().contains(q) || pt.noteTitle.lowercase().contains(q))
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
                    title = "Important Points",
                    issueTag = "04",
                    trailing = {
                        Text(
                            text = "${filtered.size} MARKED",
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
                        .testTag("points_search_input"),
                    placeholder = { Text("Search marked points across every note...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search points") },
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
                        label = "ALL (${points.size})",
                        selected = selectedLevel == null,
                        onClick = { selectedLevel = null }
                    )
                    ImportanceLevel.entries.forEach { level ->
                        val count = points.count { it.importanceLevel() == level }
                        MangaTagChip(
                            label = "[${level.badgeSymbol}] ${level.displayName.uppercase()} ($count)",
                            selected = selectedLevel == level,
                            onClick = {
                                selectedLevel = if (selectedLevel == level) null else level
                            },
                            modifier = Modifier.testTag("filter_point_${level.name.lowercase()}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    MangaEmptyState(
                        title = "No Marked Points",
                        subtitle = "Mark crucial sentences inside any note or add a standalone point here.",
                        actionLabel = "Add Point",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { point ->
                    val isHeavy = point.importanceLevel() == ImportanceLevel.VERY_IMPORTANT
                    val iconTint = if (isHeavy) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
                    MangaSpeechCallout(
                        level = point.importanceLevel(),
                        text = point.text,
                        sourceLabel = if (point.noteId.isNotBlank()) "OPEN NOTE: ${point.noteTitle}" else point.noteTitle,
                        onClick = {
                            if (point.noteId.isNotBlank()) onOpenNote(point.noteId)
                        },
                        trailingActions = {
                            Row {
                                IconButton(
                                    onClick = { editingPoint = point },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit marker",
                                        tint = iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeletePoint(point) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Remove marker",
                                        tint = iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    )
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
                .testTag("add_point_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add marked point")
        }
    }

    if (showCreateDialog) {
        PointEditorDialog(
            title = "NEW MARKED POINT",
            initialText = "",
            initialLevel = ImportanceLevel.IMPORTANT,
            onDismiss = { showCreateDialog = false },
            onConfirm = { text, level ->
                onAddPoint(text, level)
                showCreateDialog = false
            }
        )
    }

    editingPoint?.let { target ->
        PointEditorDialog(
            title = "EDIT MARKED POINT",
            initialText = target.text,
            initialLevel = target.importanceLevel(),
            onDismiss = { editingPoint = null },
            onConfirm = { text, level ->
                onUpdatePoint(target, text, level)
                editingPoint = null
            }
        )
    }
}

@Composable
private fun PointEditorDialog(
    title: String,
    initialText: String,
    initialLevel: ImportanceLevel,
    onDismiss: () -> Unit,
    onConfirm: (String, ImportanceLevel) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var text by remember { mutableStateOf(initialText) }
    var level by remember { mutableStateOf(initialLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Marked point text") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ImportanceLevel.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (level == option) 2.dp else 1.dp,
                                    deimos.inkBorder
                                )
                                .clickable { level = option }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ImportanceBadge(level = option)
                            if (level == option) {
                                Text("SELECTED", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onConfirm(text, level) }
            ) { Text("SAVE") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        }
    )
}
