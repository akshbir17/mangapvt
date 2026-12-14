package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BlockType
import com.example.data.CollectionEntity
import com.example.data.ImportanceLevel
import com.example.data.NoteBlock
import com.example.data.NoteEntity
import com.example.data.computeWordCount
import com.example.ui.components.ImportanceBadge
import com.example.ui.components.MangaTagChip
import com.example.ui.components.mangaHatchAccent
import com.example.ui.components.parseInlineMonochromeMarkdown
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDeimosColors
import kotlinx.coroutines.delay

@Composable
fun NoteEditorScreen(
    note: NoteEntity,
    collections: List<CollectionEntity>,
    isAiEnabled: Boolean,
    onBack: () -> Unit,
    onSave: (NoteEntity, String, String, String, List<NoteBlock>) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onToggleBookmark: (NoteEntity) -> Unit,
    onToggleArchive: (NoteEntity) -> Unit,
    onOpenAi: (String, String, String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    val context = LocalContext.current

    var title by remember(note.id) { mutableStateOf(note.title) }
    var collectionId by remember(note.id) { mutableStateOf(note.collectionId) }
    var tagsCsv by remember(note.id) { mutableStateOf(note.tagsCsv) }
    var blocks by remember(note.id) { mutableStateOf(note.blocks()) }
    var focusedBlockId by remember(note.id) { mutableStateOf(blocks.firstOrNull()?.id) }
    var saveStatus by remember(note.id) { mutableStateOf("INKED") }
    var isPreviewMode by remember(note.id) { mutableStateOf(false) }

    var showInNoteSearch by remember(note.id) { mutableStateOf(false) }
    var inNoteQuery by remember(note.id) { mutableStateOf("") }
    var showCollectionPicker by remember { mutableStateOf(false) }
    var markingBlockId by remember { mutableStateOf<String?>(null) }

    val wordCount = remember(blocks) { blocks.computeWordCount() }
    val grayscale = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still loads cleanly for current session
            }
            val newBlock = NoteBlock(
                type = BlockType.IMAGE,
                text = "Attached monochrome visual",
                imageUri = uri.toString()
            )
            blocks = blocks + newBlock
        }
    }

    // Autosave debounced 600ms whenever title, collection, tags, or blocks change
    var initialized by remember(note.id) { mutableStateOf(false) }
    LaunchedEffect(title, collectionId, tagsCsv, blocks) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        saveStatus = "SAVING..."
        delay(550)
        onSave(note, title, collectionId, tagsCsv, blocks)
        saveStatus = "INKED"
    }

    BackHandler {
        onSave(note, title, collectionId, tagsCsv, blocks)
        onBack()
    }

    val currentCollectionName = collections.firstOrNull { it.id == collectionId }?.name ?: "Uncategorized"
    val searchMatchCount = remember(blocks, inNoteQuery) {
        val q = inNoteQuery.trim().lowercase()
        if (q.isBlank()) 0 else blocks.count { it.text.lowercase().contains(q) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // 1. Editor Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        onSave(note, title, collectionId, tagsCsv, blocks)
                        onBack()
                    },
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to notes")
                }
                Box(
                    modifier = Modifier
                        .border(1.25.dp, deimos.inkBorder)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$saveStatus · ${wordCount}W",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                MangaTagChip(
                    label = if (isPreviewMode) "EDIT" else "READ",
                    selected = isPreviewMode,
                    onClick = { isPreviewMode = !isPreviewMode },
                    modifier = Modifier.testTag("editor_preview_toggle")
                )
                IconButton(
                    onClick = { showInNoteSearch = !showInNoteSearch },
                    modifier = Modifier.testTag("editor_search_toggle")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search within note")
                }
                if (isAiEnabled) {
                    IconButton(
                        onClick = {
                            val plainBody = blocks.joinToString("\n") { it.text }
                            onOpenAi(title, plainBody, note.id)
                        },
                        modifier = Modifier.testTag("editor_ai_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Open Ink AI for this note")
                    }
                }
                IconButton(onClick = { onTogglePin(note) }) {
                    Icon(
                        imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin note"
                    )
                }
                IconButton(onClick = { onToggleBookmark(note) }) {
                    Icon(
                        imageVector = if (note.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark note"
                    )
                }
                IconButton(onClick = { onToggleArchive(note) }) {
                    Icon(Icons.Default.Archive, contentDescription = "Archive note")
                }
            }
        }
        HorizontalDivider(thickness = 1.75.dp, color = deimos.inkBorder)

        // Optional In-Note Search Strip
        if (showInNoteSearch) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inNoteQuery,
                    onValueChange = { inNoteQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_in_note_search_input"),
                    placeholder = { Text("Find inside this note...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
                Text(
                    text = if (inNoteQuery.isBlank()) "0" else "$searchMatchCount HIT",
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(onClick = {
                    inNoteQuery = ""
                    showInNoteSearch = false
                }) {
                    Icon(Icons.Default.Close, contentDescription = "Close find bar")
                }
            }
            HorizontalDivider(thickness = 1.dp, color = deimos.inkBorder)
        }

        // 2. Scrollable Note Document Canvas
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Note Title + Metadata Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MangaTagChip(
                            label = "VOL: ${currentCollectionName.uppercase()}",
                            selected = true,
                            onClick = { showCollectionPicker = true },
                            modifier = Modifier.testTag("editor_collection_chip")
                        )
                        BasicTextField(
                            value = tagsCsv,
                            onValueChange = { tagsCsv = it },
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                color = deimos.mutedText
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, deimos.subtleBorder)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("editor_tags_input"),
                            decorationBox = { inner ->
                                if (tagsCsv.isBlank()) {
                                    Text(
                                        "tags: comma, separated",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = deimos.mutedText
                                    )
                                }
                                inner()
                            }
                        )
                    }

                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.displayMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input"),
                        decorationBox = { inner ->
                            if (title.isBlank()) {
                                Text(
                                    text = "UNTITLED PAGE",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = deimos.mutedText
                                )
                            }
                            inner()
                        }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(deimos.inkBorder)
                    )
                }
            }

            // Note Blocks
            itemsIndexed(blocks, key = { _, block -> block.id }) { index, block ->
                val isSearchMatch = inNoteQuery.isNotBlank() &&
                    block.text.lowercase().contains(inNoteQuery.trim().lowercase())

                val numberIndex = if (block.type == BlockType.NUMBERED) {
                    var count = 1
                    for (i in index - 1 downTo 0) {
                        if (blocks[i].type == BlockType.NUMBERED) count++ else break
                    }
                    count
                } else 0

                NoteBlockItem(
                    block = block,
                    numberIndex = numberIndex,
                    isPreviewMode = isPreviewMode,
                    isSearchMatch = isSearchMatch,
                    grayscaleFilter = grayscale,
                    onFocus = { focusedBlockId = block.id },
                    onTextChange = { newText ->
                        blocks = blocks.map { if (it.id == block.id) it.copy(text = newText) else it }
                    },
                    onToggleCheck = {
                        blocks = blocks.map { if (it.id == block.id) it.copy(checked = !it.checked) else it }
                    },
                    onOpenMarkPicker = { markingBlockId = block.id },
                    onRemoveBlock = {
                        if (blocks.size > 1) {
                            blocks = blocks.filterNot { it.id == block.id }
                        } else {
                            blocks = listOf(NoteBlock())
                        }
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MangaTagChip(
                        label = "+ PARAGRAPH",
                        onClick = {
                            val b = NoteBlock(type = BlockType.PARAGRAPH)
                            blocks = blocks + b
                            focusedBlockId = b.id
                        },
                        modifier = Modifier.testTag("editor_add_paragraph")
                    )
                    MangaTagChip(
                        label = "+ CHECKLIST",
                        onClick = {
                            val b = NoteBlock(type = BlockType.CHECKLIST)
                            blocks = blocks + b
                            focusedBlockId = b.id
                        }
                    )
                    MangaTagChip(
                        label = "+ CODE",
                        onClick = {
                            val b = NoteBlock(type = BlockType.CODE)
                            blocks = blocks + b
                            focusedBlockId = b.id
                        }
                    )
                }
            }
        }

        // 3. Rich Block & Monochrome Formatting Toolbar
        HorizontalDivider(thickness = 1.75.dp, color = deimos.inkBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                BlockType.HEADING_1,
                BlockType.HEADING_2,
                BlockType.PARAGRAPH,
                BlockType.BULLET,
                BlockType.NUMBERED,
                BlockType.CHECKLIST,
                BlockType.CODE
            ).forEach { type ->
                MangaTagChip(
                    label = type.label,
                    onClick = {
                        val b = NoteBlock(type = type)
                        blocks = blocks + b
                        focusedBlockId = b.id
                    },
                    modifier = Modifier.testTag("toolbar_add_${type.name.lowercase()}")
                )
            }

            // Bold & Italic inline wrappers for active block
            MangaTagChip(
                label = "**B**",
                onClick = {
                    val target = focusedBlockId ?: blocks.lastOrNull()?.id
                    if (target != null) {
                        blocks = blocks.map {
                            if (it.id == target) it.copy(text = "${it.text} **bold**".trim()) else it
                        }
                    }
                }
            )
            MangaTagChip(
                label = "*I*",
                onClick = {
                    val target = focusedBlockId ?: blocks.lastOrNull()?.id
                    if (target != null) {
                        blocks = blocks.map {
                            if (it.id == target) it.copy(text = "${it.text} *italic*".trim()) else it
                        }
                    }
                }
            )

            // Attach Image via Android Photo Picker
            MangaTagChip(
                label = "IMG",
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.testTag("toolbar_attach_image")
            )

            // Mark current block as Important Point
            MangaTagChip(
                label = "[!] MARK POINT",
                selected = true,
                onClick = {
                    val target = focusedBlockId ?: blocks.lastOrNull()?.id
                    if (target != null) markingBlockId = target
                },
                modifier = Modifier.testTag("toolbar_mark_point")
            )
        }
    }

    // Collection Picker Dialog
    if (showCollectionPicker) {
        AlertDialog(
            onDismissRequest = { showCollectionPicker = false },
            title = { Text("ASSIGN COLLECTION", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    collections.forEach { col ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, deimos.inkBorder)
                                .background(
                                    if (col.id == collectionId) deimos.invertedSurface
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable {
                                    collectionId = col.id
                                    showCollectionPicker = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val fg = if (col.id == collectionId) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
                            Text(col.name, style = MaterialTheme.typography.titleMedium, color = fg)
                            Text("VOL. ${col.glyph}", style = MaterialTheme.typography.labelSmall, color = fg)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCollectionPicker = false }) { Text("CLOSE") }
            }
        )
    }

    // 5-Tier Monochrome Importance Marker Picker Dialog
    if (markingBlockId != null) {
        val currentBlock = blocks.firstOrNull { it.id == markingBlockId }
        AlertDialog(
            onDismissRequest = { markingBlockId = null },
            title = { Text("MONOCHROME MARKER", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Highlight this block using monochrome manga callout symbols. Marked blocks automatically sync to Important Points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = deimos.mutedText
                    )
                    ImportanceLevel.entries.forEach { level ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, deimos.inkBorder)
                                .clickable {
                                    blocks = blocks.map {
                                        if (it.id == markingBlockId) it.copy(importance = level) else it
                                    }
                                    markingBlockId = null
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ImportanceBadge(level = level)
                            if (currentBlock?.importance == level) {
                                Text("ACTIVE", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (currentBlock?.importance != null) {
                        TextButton(
                            onClick = {
                                blocks = blocks.map {
                                    if (it.id == markingBlockId) it.copy(importance = null) else it
                                }
                                markingBlockId = null
                            }
                        ) {
                            Text("REMOVE MARKER")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { markingBlockId = null }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
private fun NoteBlockItem(
    block: NoteBlock,
    numberIndex: Int,
    isPreviewMode: Boolean,
    isSearchMatch: Boolean,
    grayscaleFilter: ColorFilter,
    onFocus: () -> Unit,
    onTextChange: (String) -> Unit,
    onToggleCheck: () -> Unit,
    onOpenMarkPicker: () -> Unit,
    onRemoveBlock: () -> Unit
) {
    val deimos = LocalDeimosColors.current
    val imp = block.importance
    val isHeavy = imp == ImportanceLevel.VERY_IMPORTANT
    val isAction = imp == ImportanceLevel.ACTION_REQUIRED

    val containerModifier = when {
        imp != null -> Modifier
            .fillMaxWidth()
            .background(if (isHeavy) deimos.invertedSurface else MaterialTheme.colorScheme.surface)
            .then(if (isAction) Modifier.mangaHatchAccent(deimos.halftoneDot, 10.dp) else Modifier)
            .border(if (isHeavy) 2.5.dp else 1.75.dp, deimos.inkBorder)
            .padding(12.dp)
        block.type == BlockType.CODE -> Modifier
            .fillMaxWidth()
            .background(deimos.codeBackground)
            .border(1.5.dp, deimos.inkBorder)
            .padding(12.dp)
        isSearchMatch -> Modifier
            .fillMaxWidth()
            .border(2.dp, deimos.inkBorder)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp)
        else -> Modifier.fillMaxWidth()
    }

    val textColor = if (isHeavy) deimos.onInvertedSurface else MaterialTheme.colorScheme.onBackground

    Column(
        modifier = containerModifier.clickable(onClick = onFocus),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (imp != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImportanceBadge(level = imp, modifier = Modifier.clickable(onClick = onOpenMarkPicker))
                if (!isPreviewMode) {
                    IconButton(onClick = onRemoveBlock, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Delete block",
                            tint = textColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (block.type == BlockType.IMAGE) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .border(1.75.dp, deimos.inkBorder)
            ) {
                if (block.imageUri.isNotBlank()) {
                    AsyncImage(
                        model = block.imageUri,
                        contentDescription = block.text.ifBlank { "Attached image" },
                        contentScale = ContentScale.Crop,
                        colorFilter = grayscaleFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Image, contentDescription = "Image placeholder")
                    }
                }
            }
            if (!isPreviewMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = block.text,
                        onValueChange = onTextChange,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = deimos.mutedText),
                        cursorBrush = SolidColor(textColor),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRemoveBlock, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove image", modifier = Modifier.size(18.dp))
                    }
                }
            }
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (block.type) {
                BlockType.BULLET -> Text(
                    text = "■",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.padding(top = 2.dp)
                )
                BlockType.NUMBERED -> Text(
                    text = "$numberIndex.",
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    modifier = Modifier.padding(top = 3.dp)
                )
                BlockType.CHECKLIST -> Icon(
                    imageVector = if (block.checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = "Toggle checklist item",
                    tint = textColor,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onToggleCheck)
                )
                else -> Unit
            }

            val baseStyle = when (block.type) {
                BlockType.HEADING_1 -> MaterialTheme.typography.headlineLarge
                BlockType.HEADING_2 -> MaterialTheme.typography.headlineMedium
                BlockType.CODE -> MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                else -> MaterialTheme.typography.bodyLarge
            }.copy(
                color = textColor,
                textDecoration = if (block.type == BlockType.CHECKLIST && block.checked) {
                    TextDecoration.LineThrough
                } else TextDecoration.None
            )

            Box(modifier = Modifier.weight(1f)) {
                if (isPreviewMode) {
                    Text(
                        text = if (block.type == BlockType.CODE) {
                            androidx.compose.ui.text.AnnotatedString(block.text)
                        } else {
                            parseInlineMonochromeMarkdown(block.text)
                        },
                        style = baseStyle
                    )
                } else {
                    BasicTextField(
                        value = block.text,
                        onValueChange = {
                            onFocus()
                            onTextChange(it)
                        },
                        textStyle = baseStyle,
                        cursorBrush = SolidColor(textColor),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (block.text.isBlank()) {
                                Text(
                                    text = when (block.type) {
                                        BlockType.HEADING_1 -> "Heading 1..."
                                        BlockType.HEADING_2 -> "Heading 2..."
                                        BlockType.CODE -> "// code block..."
                                        BlockType.CHECKLIST -> "Checklist item..."
                                        BlockType.BULLET -> "Bullet point..."
                                        BlockType.NUMBERED -> "List item..."
                                        else -> "Write thought... (use **bold**, *italic*, `code`)"
                                    },
                                    style = baseStyle.copy(color = deimos.mutedText)
                                )
                            }
                            inner()
                        }
                    )
                }
            }

            if (!isPreviewMode && imp == null) {
                Row {
                    Box(
                        modifier = Modifier
                            .border(1.dp, deimos.subtleBorder)
                            .clickable(onClick = onOpenMarkPicker)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "!",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onRemoveBlock, modifier = Modifier.size(26.dp)) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Remove block",
                            tint = deimos.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
