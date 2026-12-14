package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Undo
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.CanvasBoardEntity
import com.example.data.CanvasEdge
import com.example.data.CanvasNode
import com.example.data.DeimosJsonCodec
import com.example.data.InkStroke
import com.example.data.StrokePoint
import com.example.ui.components.MangaSectionHeader
import com.example.ui.components.MangaTagChip
import com.example.ui.theme.LocalDeimosColors
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class CanvasTool(val label: String) {
    MOVE("MOVE"),
    PEN("FINE INK"),
    BRUSH("BOLD INK"),
    CONNECT("CONNECT"),
    ERASE("ERASE")
}

@Composable
fun CanvasScreen(
    canvases: List<CanvasBoardEntity>,
    onSaveCanvas: (CanvasBoardEntity) -> Unit,
    onCreateCanvas: (String) -> Unit
) {
    val deimos = LocalDeimosColors.current
    val density = LocalDensity.current
    var selectedBoardId by remember(canvases.size) {
        mutableStateOf(canvases.firstOrNull()?.id)
    }
    val activeBoard = remember(canvases, selectedBoardId) {
        canvases.firstOrNull { it.id == selectedBoardId } ?: canvases.firstOrNull()
    }

    var activeTool by remember { mutableStateOf(CanvasTool.MOVE) }
    var connectSourceId by remember { mutableStateOf<String?>(null) }
    var showNewBoardDialog by remember { mutableStateOf(false) }
    var editingNode by remember { mutableStateOf<CanvasNode?>(null) }
    var showAddNodeDialog by remember { mutableStateOf<Boolean?>(null) } // true=sticky, false=textbox

    var nodes by remember(activeBoard?.id) { mutableStateOf(activeBoard?.nodes().orEmpty()) }
    var edges by remember(activeBoard?.id) { mutableStateOf(activeBoard?.edges().orEmpty()) }
    var strokes by remember(activeBoard?.id) { mutableStateOf(activeBoard?.strokes().orEmpty()) }
    val liveStrokePoints = remember { mutableStateListOf<StrokePoint>() }

    // Debounced auto-persistence to Room
    var initialized by remember(activeBoard?.id) { mutableStateOf(false) }
    LaunchedEffect(nodes, edges, strokes, activeBoard?.id) {
        val board = activeBoard ?: return@LaunchedEffect
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        delay(450)
        onSaveCanvas(
            board.copy(
                nodesJson = DeimosJsonCodec.encodeNodes(nodes),
                edgesJson = DeimosJsonCodec.encodeEdges(edges),
                strokesJson = DeimosJsonCodec.encodeStrokes(strokes)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Board Switcher
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            MangaSectionHeader(
                title = "Canvas Sketchbook",
                issueTag = "09",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (strokes.isNotEmpty()) strokes = strokes.dropLast(1)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo stroke")
                        }
                        IconButton(
                            onClick = { showNewBoardDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("canvas_new_board_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New canvas board")
                        }
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                canvases.forEach { board ->
                    MangaTagChip(
                        label = board.title.uppercase(),
                        selected = board.id == activeBoard?.id,
                        onClick = { selectedBoardId = board.id }
                    )
                }
            }
        }

        // Tool Palette
        HorizontalDivider(thickness = 1.5.dp, color = deimos.inkBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CanvasTool.entries.forEach { tool ->
                MangaTagChip(
                    label = tool.label,
                    selected = activeTool == tool,
                    onClick = {
                        activeTool = tool
                        connectSourceId = null
                    },
                    modifier = Modifier.testTag("canvas_tool_${tool.name.lowercase()}")
                )
            }
            MangaTagChip(
                label = "+ STICKY",
                onClick = { showAddNodeDialog = true },
                modifier = Modifier.testTag("canvas_add_sticky")
            )
            MangaTagChip(
                label = "+ TEXT BOX",
                onClick = { showAddNodeDialog = false },
                modifier = Modifier.testTag("canvas_add_textbox")
            )
            MangaTagChip(
                label = "CLEAR INK",
                onClick = { strokes = emptyList() }
            )
        }
        HorizontalDivider(thickness = 1.5.dp, color = deimos.inkBorder)

        if (activeTool == CanvasTool.CONNECT) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(deimos.invertedSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (connectSourceId == null) "CONNECT MODE: TAP FIRST NODE"
                    else "CONNECT MODE: NOW TAP TARGET NODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = deimos.onInvertedSurface
                )
            }
        }

        // Interactive Sketchbook Surface
        val inkColor = MaterialTheme.colorScheme.onBackground
        val dotColor = deimos.halftoneDot
        val cardWidthPx = with(density) { 156.dp.toPx() }
        val cardHeightPx = with(density) { 86.dp.toPx() }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .background(MaterialTheme.colorScheme.background)
                .pointerInput(activeTool) {
                    if (activeTool == CanvasTool.PEN || activeTool == CanvasTool.BRUSH || activeTool == CanvasTool.ERASE) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (activeTool == CanvasTool.ERASE) {
                                    strokes = strokes.filterNot { stroke ->
                                        stroke.points.any { pt ->
                                            val dx = pt.x - offset.x
                                            val dy = pt.y - offset.y
                                            dx * dx + dy * dy < 36f * 36f
                                        }
                                    }
                                } else {
                                    liveStrokePoints.clear()
                                    liveStrokePoints.add(StrokePoint(offset.x, offset.y))
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                if (activeTool == CanvasTool.ERASE) {
                                    strokes = strokes.filterNot { stroke ->
                                        stroke.points.any { pt ->
                                            val dx = pt.x - pos.x
                                            val dy = pt.y - pos.y
                                            dx * dx + dy * dy < 36f * 36f
                                        }
                                    }
                                } else {
                                    liveStrokePoints.add(StrokePoint(pos.x, pos.y))
                                }
                            },
                            onDragEnd = {
                                if (activeTool == CanvasTool.PEN || activeTool == CanvasTool.BRUSH) {
                                    if (liveStrokePoints.size >= 2) {
                                        val width = if (activeTool == CanvasTool.BRUSH) 9f else 3.5f
                                        strokes = strokes + InkStroke(
                                            points = liveStrokePoints.toList(),
                                            strokeWidth = width
                                        )
                                    }
                                    liveStrokePoints.clear()
                                }
                            }
                        )
                    }
                }
                .testTag("canvas_surface")
        ) {
            // Layer 1: Dot-grid paper, connectors, and ink strokes
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 22.dp.toPx()
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = 1.4.dp.toPx(), center = Offset(x, y))
                        x += step
                    }
                    y += step
                }

                // Draw mind-map connectors with directional arrowheads
                val nodeById = nodes.associateBy { it.id }
                edges.forEach { edge ->
                    val from = nodeById[edge.fromNodeId] ?: return@forEach
                    val to = nodeById[edge.toNodeId] ?: return@forEach
                    val start = Offset(from.x + cardWidthPx / 2f, from.y + cardHeightPx / 2f)
                    val end = Offset(to.x + cardWidthPx / 2f, to.y + cardHeightPx / 2f)
                    drawLine(
                        color = inkColor,
                        start = start,
                        end = end,
                        strokeWidth = 2.dp.toPx()
                    )
                    // Arrowhead at midpoint
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                    val arrowLen = 11.dp.toPx()
                    val leftWing = Offset(
                        mid.x - (arrowLen * cos(angle - 0.5)).toFloat(),
                        mid.y - (arrowLen * sin(angle - 0.5)).toFloat()
                    )
                    val rightWing = Offset(
                        mid.x - (arrowLen * cos(angle + 0.5)).toFloat(),
                        mid.y - (arrowLen * sin(angle + 0.5)).toFloat()
                    )
                    drawLine(color = inkColor, start = mid, end = leftWing, strokeWidth = 2.dp.toPx())
                    drawLine(color = inkColor, start = mid, end = rightWing, strokeWidth = 2.dp.toPx())
                }

                // Draw saved ink strokes
                strokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path().apply {
                            moveTo(stroke.points.first().x, stroke.points.first().y)
                            for (i in 1 until stroke.points.size) {
                                lineTo(stroke.points[i].x, stroke.points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = inkColor,
                            style = Stroke(
                                width = stroke.strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // Draw active stroke in progress
                if (liveStrokePoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(liveStrokePoints.first().x, liveStrokePoints.first().y)
                        for (i in 1 until liveStrokePoints.size) {
                            lineTo(liveStrokePoints[i].x, liveStrokePoints[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = inkColor,
                        style = Stroke(
                            width = if (activeTool == CanvasTool.BRUSH) 9f else 3.5f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Layer 2: Draggable Sticky Notes & Text Boxes
            nodes.forEach { node ->
                val isSelectedSource = connectSourceId == node.id
                val bg = when {
                    isSelectedSource -> deimos.invertedSurface
                    node.isSticky -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = if (isSelectedSource) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface

                Box(
                    modifier = Modifier
                        .offset { IntOffset(node.x.roundToInt(), node.y.roundToInt()) }
                        .width(156.dp)
                        .pointerInput(node.id, activeTool) {
                            if (activeTool == CanvasTool.MOVE) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    nodes = nodes.map {
                                        if (it.id == node.id) {
                                            it.copy(
                                                x = (it.x + dragAmount.x).coerceAtLeast(8f),
                                                y = (it.y + dragAmount.y).coerceAtLeast(8f)
                                            )
                                        } else it
                                    }
                                }
                            }
                        }
                        .clickable {
                            when (activeTool) {
                                CanvasTool.CONNECT -> {
                                    if (connectSourceId == null) {
                                        connectSourceId = node.id
                                    } else if (connectSourceId == node.id) {
                                        connectSourceId = null
                                    } else {
                                        val exists = edges.any {
                                            (it.fromNodeId == connectSourceId && it.toNodeId == node.id) ||
                                                (it.fromNodeId == node.id && it.toNodeId == connectSourceId)
                                        }
                                        if (!exists) {
                                            edges = edges + CanvasEdge(
                                                fromNodeId = connectSourceId!!,
                                                toNodeId = node.id
                                            )
                                        }
                                        connectSourceId = null
                                    }
                                }
                                CanvasTool.ERASE -> {
                                    nodes = nodes.filterNot { it.id == node.id }
                                    edges = edges.filterNot { it.fromNodeId == node.id || it.toNodeId == node.id }
                                }
                                else -> editingNode = node
                            }
                        }
                ) {
                    // Hard offset shadow for sticky notes
                    if (node.isSticky) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 4.dp, y = 4.dp)
                                .background(deimos.hardShadow)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .border(if (node.isSticky) 2.dp else 1.25.dp, deimos.inkBorder)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (node.isSticky) "STICKY" else "NOTE BOX",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.7f)
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove node",
                                tint = fg.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable {
                                        nodes = nodes.filterNot { it.id == node.id }
                                        edges = edges.filterNot { it.fromNodeId == node.id || it.toNodeId == node.id }
                                    }
                            )
                        }
                        Text(
                            text = node.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = fg
                        )
                    }
                }
            }
        }
    }

    // Add Sticky / Text Box Dialog
    showAddNodeDialog?.let { isSticky ->
        var nodeText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddNodeDialog = null },
            title = {
                Text(
                    if (isSticky) "ADD STICKY NOTE" else "ADD TEXT BOX",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                OutlinedTextField(
                    value = nodeText,
                    onValueChange = { nodeText = it },
                    label = { Text("Idea or diagram label") },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nodeText.isNotBlank()) {
                            val offset = 40f + (nodes.size % 5) * 48f
                            nodes = nodes + CanvasNode(
                                text = nodeText.trim(),
                                x = offset,
                                y = offset + 40f,
                                isSticky = isSticky
                            )
                            activeTool = CanvasTool.MOVE
                            showAddNodeDialog = null
                        }
                    }
                ) { Text("PLACE") }
            },
            dismissButton = {
                TextButton(onClick = { showAddNodeDialog = null }) { Text("CANCEL") }
            }
        )
    }

    // Edit Existing Node Dialog
    editingNode?.let { target ->
        var text by remember(target.id) { mutableStateOf(target.text) }
        AlertDialog(
            onDismissRequest = { editingNode = null },
            title = { Text("EDIT CANVAS NODE", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (text.isNotBlank()) {
                            nodes = nodes.map { if (it.id == target.id) it.copy(text = text.trim()) else it }
                            editingNode = null
                        }
                    }
                ) { Text("SAVE") }
            },
            dismissButton = {
                TextButton(onClick = { editingNode = null }) { Text("CANCEL") }
            }
        )
    }

    // New Board Dialog
    if (showNewBoardDialog) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewBoardDialog = false },
            title = { Text("NEW SKETCHBOOK BOARD", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Board Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = deimos.inkBorder,
                        unfocusedBorderColor = deimos.inkBorder
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateCanvas(title.trim())
                            showNewBoardDialog = false
                        }
                    }
                ) { Text("CREATE") }
            },
            dismissButton = {
                TextButton(onClick = { showNewBoardDialog = false }) { Text("CANCEL") }
            }
        )
    }
}
