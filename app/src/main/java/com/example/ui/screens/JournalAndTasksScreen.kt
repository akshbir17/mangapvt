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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CollectionEntity
import com.example.data.JournalEntryEntity
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val JOURNAL_PROMPTS = listOf(
    "What single idea today deserves a permanent ink panel?",
    "What friction can you subtract tomorrow to think more clearly?",
    "Which conversation or paragraph shifted your perspective today?",
    "What is the highest-leverage problem on your desk right now?"
)

private val FOCUS_STAMPS = listOf("DEEP WORK", "STUDY", "CREATIVE", "REFLECT", "RECOVERY")

@Composable
fun DailyJournalScreen(
    entries: List<JournalEntryEntity>,
    onSaveEntry: (JournalEntryEntity) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var dayOffset by remember { mutableIntStateOf(0) }

    val dateKey = remember(dayOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    val dateLabel = remember(dayOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        SimpleDateFormat("EEEE · MMM dd, yyyy", Locale.US).format(cal.time).uppercase()
    }
    val promptForDay = remember(dayOffset) {
        val idx = ((dayOffset % JOURNAL_PROMPTS.size) + JOURNAL_PROMPTS.size) % JOURNAL_PROMPTS.size
        JOURNAL_PROMPTS[idx]
    }

    val savedEntry = remember(entries, dateKey) { entries.firstOrNull { it.dateKey == dateKey } }
    var content by remember(dateKey, savedEntry?.dateKey) { mutableStateOf(savedEntry?.content.orEmpty()) }
    var focusStamp by remember(dateKey, savedEntry?.dateKey) { mutableStateOf(savedEntry?.focusStamp ?: "DEEP WORK") }
    var highlights by remember(dateKey, savedEntry?.dateKey) { mutableStateOf(savedEntry?.highlights().orEmpty()) }
    var newHighlight by remember(dateKey) { mutableStateOf("") }
    var status by remember(dateKey) { mutableStateOf("INKED") }

    var loadedForDate by remember(dateKey) { mutableStateOf(false) }
    LaunchedEffect(content, focusStamp, highlights, dateKey) {
        if (!loadedForDate) {
            loadedForDate = true
            return@LaunchedEffect
        }
        status = "SAVING..."
        delay(500)
        onSaveEntry(
            JournalEntryEntity(
                dateKey = dateKey,
                prompt = savedEntry?.prompt?.ifBlank { promptForDay } ?: promptForDay,
                content = content,
                focusStamp = focusStamp,
                highlightsCsv = highlights.joinToString("|")
            )
        )
        status = "INKED"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MangaSectionHeader(
                title = "Daily Journal",
                issueTag = "07",
                trailing = {
                    Text(status, style = MaterialTheme.typography.labelSmall, color = deimos.mutedText)
                }
            )
        }

        // Date Pager Bar
        item {
            MangaPanelCard(shadowOffset = 3.dp, contentPadding = PaddingValues(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { dayOffset-- }, modifier = Modifier.testTag("journal_prev_day")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dateLabel, style = MaterialTheme.typography.labelLarge)
                        if (dayOffset != 0) {
                            Text(
                                text = "JUMP TO TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = deimos.mutedText,
                                modifier = Modifier
                                    .clickable { dayOffset = 0 }
                                    .padding(top = 2.dp)
                            )
                        }
                    }
                    IconButton(onClick = { dayOffset++ }, modifier = Modifier.testTag("journal_next_day")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                    }
                }
            }
        }

        // Daily Editorial Prompt + Focus Stamp
        item {
            MangaPanelCard(
                shadowOffset = 4.dp,
                containerColor = deimos.invertedSurface,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = "PROMPT OF THE DAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = deimos.onInvertedSurface.copy(alpha = 0.72f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = savedEntry?.prompt?.ifBlank { promptForDay } ?: promptForDay,
                    style = MaterialTheme.typography.titleLarge,
                    color = deimos.onInvertedSurface
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("INK STAMP", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FOCUS_STAMPS.forEach { stamp ->
                        MangaTagChip(
                            label = stamp,
                            selected = focusStamp == stamp,
                            onClick = { focusStamp = stamp }
                        )
                    }
                }
            }
        }

        // Reflection Log Editor
        item {
            MangaPanelCard(shadowOffset = 4.dp) {
                Text("REFLECTION LOG", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_content_input"),
                    placeholder = { Text("Write freely about today's ideas, wins, and observations...") },
                    minLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
            }
        }

        // Daily Highlights
        item {
            MangaPanelCard(shadowOffset = 3.dp) {
                Text("INKED HIGHLIGHTS", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newHighlight,
                        onValueChange = { newHighlight = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a key moment...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = deimos.inkBorder,
                            unfocusedBorderColor = deimos.inkBorder
                        )
                    )
                    MangaButton(
                        text = "ADD",
                        onClick = {
                            if (newHighlight.isNotBlank()) {
                                highlights = highlights + newHighlight.trim()
                                newHighlight = ""
                            }
                        }
                    )
                }
                if (highlights.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    highlights.forEachIndexed { idx, hl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("■ $hl", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { highlights = highlights.filterIndexed { i, _ -> i != idx } },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove highlight", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    collections: List<CollectionEntity>,
    onAddTask: (String, String, TaskPriority, String, String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var newTitle by remember { mutableStateOf("") }
    var newPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var newDue by remember { mutableStateOf("TODAY") }
    var priorityFilter by remember { mutableStateOf<TaskPriority?>(null) }

    val collectionMap = remember(collections) { collections.associateBy { it.id } }
    val filteredTasks = remember(tasks, priorityFilter) {
        tasks.filter { priorityFilter == null || it.taskPriority() == priorityFilter }
    }
    val pending = remember(filteredTasks) { filteredTasks.filter { !it.completed } }
    val completed = remember(filteredTasks) { filteredTasks.filter { it.completed } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            MangaSectionHeader(
                title = "Tasks",
                issueTag = "08",
                trailing = {
                    Text("${pending.size} OPEN", style = MaterialTheme.typography.labelMedium)
                }
            )
        }

        // Quick Add Task Card
        item {
            MangaPanelCard(shadowOffset = 4.dp, withHalftone = true) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    placeholder = { Text("Add a new actionable task...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskPriority.entries.forEach { p ->
                            MangaTagChip(
                                label = "${p.symbol} ${p.label.uppercase()}",
                                selected = newPriority == p,
                                onClick = { newPriority = p }
                            )
                        }
                    }
                    MangaButton(
                        text = "ADD",
                        onClick = {
                            if (newTitle.isNotBlank()) {
                                onAddTask(newTitle, "", newPriority, "", newDue)
                                newTitle = ""
                            }
                        },
                        enabled = newTitle.isNotBlank(),
                        modifier = Modifier.testTag("task_add_button")
                    )
                }
            }
        }

        // Priority Filter Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MangaTagChip(
                    label = "ALL (${tasks.size})",
                    selected = priorityFilter == null,
                    onClick = { priorityFilter = null }
                )
                TaskPriority.entries.forEach { p ->
                    MangaTagChip(
                        label = "${p.symbol} ${p.label.uppercase()}",
                        selected = priorityFilter == p,
                        onClick = { priorityFilter = if (priorityFilter == p) null else p }
                    )
                }
            }
        }

        if (pending.isEmpty() && completed.isEmpty()) {
            item {
                MangaEmptyState(
                    title = "Zero Backlog",
                    subtitle = "No tasks queued right now. Add one above or via Quick Capture."
                )
            }
        }

        if (pending.isNotEmpty()) {
            item {
                Text("PENDING (${pending.size})", style = MaterialTheme.typography.labelLarge, color = deimos.mutedText)
            }
            items(pending, key = { it.id }) { task ->
                TaskRowCard(
                    task = task,
                    collectionName = collectionMap[task.collectionId]?.name,
                    onToggle = { onToggleTask(task) },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        }

        if (completed.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text("COMPLETED (${completed.size})", style = MaterialTheme.typography.labelLarge, color = deimos.mutedText)
            }
            items(completed, key = { it.id }) { task ->
                TaskRowCard(
                    task = task,
                    collectionName = collectionMap[task.collectionId]?.name,
                    onToggle = { onToggleTask(task) },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        }
    }
}

@Composable
private fun TaskRowCard(
    task: TaskEntity,
    collectionName: String?,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val deimos = LocalDeimosColors.current
    MangaPanelCard(
        shadowOffset = if (task.completed) 0.dp else 3.dp,
        borderWidth = if (task.completed) 1.dp else 1.75.dp,
        onClick = onToggle,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.testTag("task_item_${task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (task.completed) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = "Toggle task completion"
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (task.completed) deimos.mutedText else MaterialTheme.colorScheme.onSurface
                )
                if (task.details.isNotBlank()) {
                    Text(
                        text = task.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = deimos.mutedText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, deimos.inkBorder)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${task.taskPriority().symbol} ${task.taskPriority().label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (!collectionName.isNullOrBlank()) {
                        Text(collectionName.uppercase(), style = MaterialTheme.typography.labelSmall, color = deimos.mutedText)
                    }
                    if (task.dueLabel.isNotBlank()) {
                        Text("· ${task.dueLabel}", style = MaterialTheme.typography.labelSmall, color = deimos.mutedText)
                    }
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task", modifier = Modifier.size(18.dp))
            }
        }
    }
}
