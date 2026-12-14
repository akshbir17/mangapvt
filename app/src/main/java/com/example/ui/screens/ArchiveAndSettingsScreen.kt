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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DeimosSettingsState
import com.example.data.FIREBASE_REQUIRED_NOTICE
import com.example.data.NoteEntity
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaOutlinedButton
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors

@Composable
fun ArchiveScreen(
    notes: List<NoteEntity>,
    onRestoreNote: (NoteEntity) -> Unit,
    onDeleteNotePermanently: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    val archivedNotes = remember(notes) { notes.filter { it.archived } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            MangaSectionHeader(
                title = "Archive",
                issueTag = "10",
                trailing = {
                    Text("${archivedNotes.size} ARCHIVED", style = MaterialTheme.typography.labelMedium)
                }
            )
        }

        if (archivedNotes.isEmpty()) {
            item {
                MangaEmptyState(
                    title = "Empty Vault",
                    subtitle = "Archived notes are stored safely here until you restore or permanently remove them."
                )
            }
        } else {
            items(archivedNotes, key = { it.id }) { note ->
                MangaPanelCard(shadowOffset = 3.dp) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note.previewText.ifBlank { "Archived page" },
                        style = MaterialTheme.typography.bodySmall,
                        color = deimos.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MangaTagChip(
                            label = "RESTORE",
                            selected = true,
                            onClick = { onRestoreNote(note) },
                            modifier = Modifier.testTag("restore_note_${note.id}")
                        )
                        MangaTagChip(
                            label = "DELETE PERMANENTLY",
                            onClick = { onDeleteNotePermanently(note.id) },
                            modifier = Modifier.testTag("delete_note_${note.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: DeimosSettingsState,
    notesCount: Int,
    pointsCount: Int,
    onSetDarkMode: (Boolean) -> Unit,
    onSetAiEnabled: (Boolean) -> Unit,
    onReloadSampleNotebook: () -> Unit
) {
    val deimos = LocalDeimosColors.current
    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        uncheckedBorderColor = deimos.inkBorder
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MangaSectionHeader(
                title = "Settings",
                issueTag = "11",
                trailing = {
                    Text("DEIMOS V1", style = MaterialTheme.typography.labelSmall, color = deimos.mutedText)
                }
            )
        }

        // Theme Mode
        item {
            MangaPanelCard(shadowOffset = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MONOCHROME THEME", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (settings.isDarkMonochrome) "Midnight Ink Dark Mode (#000000 canvas)"
                            else "Manga Paper Light Mode (#FFFFFF pages)",
                            style = MaterialTheme.typography.bodySmall,
                            color = deimos.mutedText
                        )
                    }
                    Switch(
                        checked = settings.isDarkMonochrome,
                        onCheckedChange = onSetDarkMode,
                        colors = switchColors,
                        modifier = Modifier.testTag("settings_dark_mode_switch")
                    )
                }
            }
        }

        // Optional AI Assistant Toggle
        item {
            MangaPanelCard(shadowOffset = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("OPTIONAL INK AI ASSISTANT", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Hide or show AI controls across notes, search, and quick capture.",
                            style = MaterialTheme.typography.bodySmall,
                            color = deimos.mutedText
                        )
                    }
                    Switch(
                        checked = settings.isAiEnabled,
                        onCheckedChange = onSetAiEnabled,
                        colors = switchColors,
                        modifier = Modifier.testTag("settings_ai_toggle")
                    )
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, deimos.inkBorder)
                        .padding(10.dp)
                ) {
                    Text(
                        text = FIREBASE_REQUIRED_NOTICE,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Keyboard Shortcuts
        item {
            MangaPanelCard(shadowOffset = 3.dp) {
                Text("KEYBOARD SHORTCUTS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                ShortcutRow("CTRL + K", "Open Global Index Search")
                Spacer(Modifier.height(6.dp))
                ShortcutRow("CTRL + SHIFT + N", "Jump to Quick Capture")
            }
        }

        // Storage & Sample Data
        item {
            MangaPanelCard(shadowOffset = 3.dp, withHalftone = true) {
                Text("LOCAL WORKSPACE", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Saved locally on device with Room SQLite ($notesCount notes · $pointsCount marked points). Enable Firebase anytime to upgrade to cloud sync & live Gemini AI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = deimos.mutedText
                )
                Spacer(Modifier.height(12.dp))
                MangaOutlinedButton(
                    text = "Restore Sample Manga Notebook",
                    onClick = onReloadSampleNotebook,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_reload_samples")
                )
            }
        }
    }
}

@Composable
private fun ShortcutRow(keys: String, description: String) {
    val deimos = LocalDeimosColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(description, style = MaterialTheme.typography.bodyMedium)
        Box(
            modifier = Modifier
                .border(1.25.dp, deimos.inkBorder)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(keys, style = MaterialTheme.typography.labelSmall)
        }
    }
}
