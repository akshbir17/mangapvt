package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CollectionEntity
import com.example.data.DeimosSection
import com.example.data.ImportantPointEntity
import com.example.data.NoteEntity
import com.example.data.TaskEntity
import com.example.ui.components.ImportanceBadge
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaOutlinedButton
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaSpeechCallout
import com.example.ui.components.halftonePattern
import com.example.ui.theme.LocalDeimosColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    notes: List<NoteEntity>,
    points: List<ImportantPointEntity>,
    collections: List<CollectionEntity>,
    tasks: List<TaskEntity>,
    isAiEnabled: Boolean,
    onOpenSearch: () -> Unit,
    onCreateNote: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    onNavigateSection: (DeimosSection, String?) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onOpenAi: () -> Unit
) {
    val deimos = LocalDeimosColors.current
    var quickTitle by remember { mutableStateOf("") }

    val activeNotes = remember(notes) { notes.filter { !it.archived } }
    val pinnedNotes = remember(activeNotes) { activeNotes.filter { it.pinned } }
    val recentNotes = remember(activeNotes) { activeNotes.sortedByDescending { it.updatedAt }.take(4) }
    val pendingTasks = remember(tasks) { tasks.filter { !it.completed }.take(4) }
    val topPoints = remember(points) { points.take(3) }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "GOOD MORNING"
            hour < 17 -> "GOOD AFTERNOON"
            else -> "LATE NIGHT INK"
        }
    }
    val dateBanner = remember {
        SimpleDateFormat("EEE, MMM dd · yyyy", Locale.US).format(Date()).uppercase()
    }
    val grayscale = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Editorial Comic Masthead & Manga Hero Panel
        item {
            MangaPanelCard(
                shadowOffset = 5.dp,
                borderWidth = 2.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_manga_hero_1797272307852),
                        contentDescription = "Deimos monochrome manga desk artwork",
                        contentScale = ContentScale.Crop,
                        colorFilter = grayscale,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .background(deimos.invertedSurface)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ISSUE · $dateBanner",
                            style = MaterialTheme.typography.labelSmall,
                            color = deimos.onInvertedSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.5.dp, deimos.inkBorder)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeNotes.size} NOTES · ${points.size} POINTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .halftonePattern(deimos.halftoneDot, 12.dp, 0.9.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.labelLarge,
                        color = deimos.mutedText
                    )
                    Text(
                        text = "DEIMOS THINKING SPACE",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Black ink, white paper, clear thoughts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = deimos.mutedText
                    )
                }
            }
        }

        // 2. Global Search Trigger Bar + Optional AI Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .border(1.75.dp, deimos.inkBorder)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onOpenSearch)
                        .padding(horizontal = 14.dp)
                        .testTag("home_search_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search notes")
                        Text(
                            text = "Search archive...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = deimos.mutedText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, deimos.inkBorder)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("CTRL+K", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (isAiEnabled) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(deimos.invertedSurface)
                            .clickable(onClick = onOpenAi)
                            .testTag("home_ai_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Open Ink AI assistant",
                            tint = deimos.onInvertedSurface
                        )
                    }
                }
            }
        }

        // 3. Asymmetric Quick Note Creation Panel
        item {
            MangaPanelCard(
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEW INK PAGE",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "QUICK CAPTURE →",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clickable { onNavigateSection(DeimosSection.QUICK_CAPTURE, null) }
                            .padding(4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quickTitle,
                        onValueChange = { quickTitle = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_note_input"),
                        placeholder = { Text("Title a new note...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                    MangaButton(
                        text = "CREATE",
                        onClick = {
                            onCreateNote(quickTitle)
                            quickTitle = ""
                        },
                        modifier = Modifier.testTag("home_quick_note_button")
                    )
                }
            }
        }

        // 4. Pinned Notes (Asymmetric 2-column comic strips)
        if (pinnedNotes.isNotEmpty()) {
            item {
                MangaSectionHeader(
                    title = "Pinned Panels",
                    issueTag = "PIN",
                    trailing = {
                        Text(
                            text = "ALL NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .clickable { onNavigateSection(DeimosSection.MY_NOTES, null) }
                                .padding(6.dp)
                        )
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pinnedNotes.forEachIndexed { idx, note ->
                        MangaPanelCard(
                            modifier = Modifier
                                .width(if (idx == 0) 248.dp else 210.dp)
                                .testTag("pinned_note_${note.id}"),
                            shadowOffset = 4.dp,
                            containerColor = if (idx == 0) deimos.invertedSurface else MaterialTheme.colorScheme.surface,
                            onClick = { onOpenNote(note.id) }
                        ) {
                            val fg = if (idx == 0) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = fg,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${note.wordCount} WORDS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.78f)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = fg,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = note.previewText.ifBlank { "Blank panel..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = fg.copy(alpha = 0.78f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Important Marked Points Callouts
        item {
            MangaSectionHeader(
                title = "Marked Points",
                issueTag = "04",
                trailing = {
                    Text(
                        text = "VIEW ALL (${points.size})",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clickable { onNavigateSection(DeimosSection.IMPORTANT_POINTS, null) }
                            .padding(6.dp)
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            if (topPoints.isEmpty()) {
                Text(
                    text = "Mark any sentence inside a note to pin it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = deimos.mutedText
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topPoints.forEach { pt ->
                        MangaSpeechCallout(
                            level = pt.importanceLevel(),
                            text = pt.text,
                            sourceLabel = pt.noteTitle.ifBlank { "Quick Capture" },
                            onClick = {
                                if (pt.noteId.isNotBlank()) onOpenNote(pt.noteId)
                                else onNavigateSection(DeimosSection.IMPORTANT_POINTS, null)
                            }
                        )
                    }
                }
            }
        }

        // 6. Recently Edited Notes
        item {
            MangaSectionHeader(
                title = "Recently Edited",
                issueTag = "02",
                trailing = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Note",
                        modifier = Modifier
                            .clickable { onCreateNote("") }
                            .padding(6.dp)
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentNotes.forEach { note ->
                    MangaPanelCard(
                        shadowOffset = 3.dp,
                        onClick = { onOpenNote(note.id) },
                        modifier = Modifier.testTag("recent_note_${note.id}")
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
                            Text(
                                text = "${note.wordCount}W",
                                style = MaterialTheme.typography.labelSmall,
                                color = deimos.mutedText
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = note.previewText.ifBlank { "Tap to begin writing..." },
                            style = MaterialTheme.typography.bodySmall,
                            color = deimos.mutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val tags = note.tags()
                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                tags.take(3).forEach { tag ->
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

        // 7. Recent Collections Strip
        item {
            MangaSectionHeader(
                title = "Collections",
                issueTag = "05",
                trailing = {
                    Text(
                        text = "OPEN INDEX",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clickable { onNavigateSection(DeimosSection.COLLECTIONS, null) }
                            .padding(6.dp)
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                collections.take(6).forEach { col ->
                    val count = activeNotes.count { it.collectionId == col.id }
                    MangaPanelCard(
                        modifier = Modifier.width(156.dp),
                        shadowOffset = 3.dp,
                        withHalftone = true,
                        onClick = { onNavigateSection(DeimosSection.MY_NOTES, col.id) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(
                            text = "VOL. ${col.glyph}",
                            style = MaterialTheme.typography.labelSmall,
                            color = deimos.mutedText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = col.name.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$count NOTES",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // 8. Pending Tasks Panel
        item {
            MangaSectionHeader(
                title = "Pending Tasks",
                issueTag = "08",
                trailing = {
                    Text(
                        text = "ALL TASKS",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clickable { onNavigateSection(DeimosSection.TASKS, null) }
                            .padding(6.dp)
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            if (pendingTasks.isEmpty()) {
                MangaOutlinedButton(
                    text = "All Clear · Add a Task",
                    onClick = { onNavigateSection(DeimosSection.TASKS, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                MangaPanelCard(
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    pendingTasks.forEachIndexed { idx, task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTask(task) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (task.completed) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = "Toggle task"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (task.dueLabel.isNotBlank()) {
                                    Text(
                                        text = "${task.taskPriority().symbol} ${task.dueLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deimos.mutedText
                                    )
                                }
                            }
                        }
                        if (idx < pendingTasks.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(deimos.subtleBorder)
                            )
                        }
                    }
                }
            }
        }

        // 9. Quick Shortcuts Strip to Canvas & Journal
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MangaOutlinedButton(
                    text = "Daily Journal",
                    onClick = { onNavigateSection(DeimosSection.DAILY_JOURNAL, null) },
                    modifier = Modifier.weight(1f)
                )
                MangaButton(
                    text = "Open Canvas",
                    onClick = { onNavigateSection(DeimosSection.CANVAS, null) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
