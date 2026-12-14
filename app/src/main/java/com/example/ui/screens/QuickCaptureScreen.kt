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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CaptureEntity
import com.example.data.CaptureKind
import com.example.data.ImportanceLevel
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaEmptyState
import com.example.ui.components.MangaOutlinedButton
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors

@Composable
fun QuickCaptureScreen(
    captures: List<CaptureEntity>,
    isAiEnabled: Boolean,
    onSubmitCapture: (CaptureKind, String, ImportanceLevel) -> Unit,
    onPromoteCapture: (CaptureEntity) -> Unit,
    onDeleteCapture: (String) -> Unit,
    onStructureWithAi: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    var selectedKind by remember { mutableStateOf(CaptureKind.THOUGHT) }
    var selectedImportance by remember { mutableStateOf(ImportanceLevel.IMPORTANT) }
    var draft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MangaSectionHeader(
                title = "Quick Capture",
                issueTag = "03",
                trailing = {
                    Text(
                        text = "INSTANT INK",
                        style = MaterialTheme.typography.labelSmall,
                        color = deimos.mutedText
                    )
                }
            )
        }

        item {
            MangaPanelCard(shadowOffset = 5.dp, withHalftone = true) {
                Text(
                    text = "CAPTURE MODE",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CaptureKind.entries.forEach { kind ->
                        MangaTagChip(
                            label = kind.label.uppercase(),
                            selected = selectedKind == kind,
                            onClick = { selectedKind = kind },
                            modifier = Modifier.testTag("capture_kind_${kind.name.lowercase()}")
                        )
                    }
                }

                if (selectedKind == CaptureKind.IMPORTANT_POINT) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "IMPORTANCE TIER",
                        style = MaterialTheme.typography.labelSmall,
                        color = deimos.mutedText
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ImportanceLevel.entries.forEach { level ->
                            MangaTagChip(
                                label = "[${level.badgeSymbol}] ${level.shortLabel}",
                                selected = selectedImportance == level,
                                onClick = { selectedImportance = level }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_capture_input"),
                    placeholder = {
                        Text(
                            when (selectedKind) {
                                CaptureKind.THOUGHT -> "Drop a fleeting thought before it vanishes..."
                                CaptureKind.IDEA -> "Capture a raw idea or concept..."
                                CaptureKind.TASK -> "Add an action directly to Tasks..."
                                CaptureKind.QUOTE -> "\"Save a quote or memorable line...\""
                                CaptureKind.IMPORTANT_POINT -> "Record a key point straight to Important Points..."
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MangaButton(
                        text = "Ink ${selectedKind.label}",
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSubmitCapture(selectedKind, draft, selectedImportance)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_capture_submit")
                    )
                    if (isAiEnabled) {
                        MangaOutlinedButton(
                            text = "Structure",
                            onClick = { onStructureWithAi(draft) },
                            enabled = draft.isNotBlank(),
                            modifier = Modifier.testTag("quick_capture_ai_structure")
                        )
                    }
                }
            }
        }

        item {
            MangaSectionHeader(
                title = "Capture Inbox",
                issueTag = "${captures.size}",
                trailing = {
                    Text(
                        text = "ORGANIZE LATER",
                        style = MaterialTheme.typography.labelSmall,
                        color = deimos.mutedText
                    )
                }
            )
        }

        if (captures.isEmpty()) {
            item {
                MangaEmptyState(
                    title = "Clear Desk",
                    subtitle = "Captured thoughts, ideas, and quotes land here until you promote them into full notes."
                )
            }
        } else {
            items(captures, key = { it.id }) { capture ->
                MangaPanelCard(shadowOffset = 3.dp) {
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
                                    text = capture.captureKind().stamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = deimos.onInvertedSurface
                                )
                            }
                            if (capture.promoted) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, deimos.inkBorder)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("PROMOTED", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        IconButton(
                            onClick = { onDeleteCapture(capture.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete capture",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = capture.content,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MangaTagChip(
                            label = "PROMOTE TO NOTE →",
                            selected = false,
                            onClick = { onPromoteCapture(capture) },
                            modifier = Modifier.testTag("promote_capture_${capture.id}")
                        )
                        if (isAiEnabled) {
                            MangaTagChip(
                                label = "✦ EXPAND",
                                onClick = { onStructureWithAi(capture.content) }
                            )
                        }
                    }
                }
            }
        }
    }
}
