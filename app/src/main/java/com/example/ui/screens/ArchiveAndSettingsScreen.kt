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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DeimosSettingsState
import com.example.ui.components.MangaOutlinedButton
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.theme.LocalDeimosColors

@Composable
fun SettingsScreen(
    settings: DeimosSettingsState,
    notesCount: Int,
    pointsCount: Int,
    capturesCount: Int,
    onSetDarkMode: (Boolean) -> Unit,
    onClearLocalData: () -> Unit
) {
    val deimos = LocalDeimosColors.current
    var showClearConfirm by remember { mutableStateOf(false) }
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
                issueTag = "05",
                trailing = {
                    Text("DEIMOS", style = MaterialTheme.typography.labelSmall, color = deimos.mutedText)
                }
            )
        }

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

        item {
            MangaPanelCard(shadowOffset = 3.dp) {
                Text("KEYBOARD SHORTCUTS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                ShortcutRow("CTRL + K", "Open Global Search")
                Spacer(Modifier.height(6.dp))
                ShortcutRow("CTRL + SHIFT + N", "Open Quick Capture")
            }
        }

        item {
            MangaPanelCard(shadowOffset = 3.dp, withHalftone = true) {
                Text("LOCAL STORAGE", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Stored locally on device ($notesCount notes · $pointsCount marked points · $capturesCount captures).",
                    style = MaterialTheme.typography.bodySmall,
                    color = deimos.mutedText
                )
                if (notesCount > 0 || pointsCount > 0 || capturesCount > 0) {
                    Spacer(Modifier.height(12.dp))
                    MangaOutlinedButton(
                        text = "Clear All Local Data",
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_local_data")
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("CLEAR ALL LOCAL DATA?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    text = "This permanently removes all notes, marked points, and quick captures stored on this device.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearLocalData()
                        showClearConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_clear_local_data")
                ) {
                    Text("CLEAR ALL")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("CANCEL")
                }
            }
        )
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
