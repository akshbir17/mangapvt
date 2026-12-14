package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class DeimosSection(val label: String, val issueCode: String) {
    HOME("Home", "01"),
    MY_NOTES("My Notes", "02"),
    QUICK_CAPTURE("Quick Capture", "03"),
    IMPORTANT_POINTS("Important Points", "04"),
    COLLECTIONS("Collections", "05"),
    BOOKMARKS("Bookmarks", "06"),
    DAILY_JOURNAL("Daily Journal", "07"),
    TASKS("Tasks", "08"),
    CANVAS("Canvas", "09"),
    ARCHIVE("Archive", "10"),
    SETTINGS("Settings", "11")
}

enum class ImportanceLevel(
    val displayName: String,
    val badgeSymbol: String,
    val shortLabel: String
) {
    IMPORTANT("Important", "!", "IMP"),
    VERY_IMPORTANT("Very Important", "!!", "CRIT"),
    REFERENCE("Reference", "§", "REF"),
    IDEA("Idea", "✦", "IDEA"),
    ACTION_REQUIRED("Action Required", "▸", "ACT");

    companion object {
        fun fromNameSafe(raw: String?): ImportanceLevel =
            entries.firstOrNull { it.name == raw } ?: IMPORTANT
    }
}

enum class BlockType(val label: String) {
    HEADING_1("H1"),
    HEADING_2("H2"),
    PARAGRAPH("Text"),
    BULLET("Bullet"),
    NUMBERED("1. List"),
    CHECKLIST("Check"),
    CODE("Code"),
    IMAGE("Image");

    companion object {
        fun fromNameSafe(raw: String?): BlockType =
            entries.firstOrNull { it.name == raw } ?: PARAGRAPH
    }
}

enum class CaptureKind(val label: String, val stamp: String) {
    THOUGHT("Thought", "THOUGHT"),
    IDEA("Idea", "IDEA"),
    TASK("Task", "TASK"),
    QUOTE("Quote", "QUOTE"),
    IMPORTANT_POINT("Important Point", "POINT");

    companion object {
        fun fromNameSafe(raw: String?): CaptureKind =
            entries.firstOrNull { it.name == raw } ?: THOUGHT
    }
}

enum class TaskPriority(val label: String, val symbol: String) {
    HIGH("Urgent", "!!"),
    MEDIUM("Standard", "!"),
    LOW("Later", "·");

    companion object {
        fun fromNameSafe(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

data class NoteBlock(
    val id: String = UUID.randomUUID().toString(),
    val type: BlockType = BlockType.PARAGRAPH,
    val text: String = "",
    val checked: Boolean = false,
    val imageUri: String = "",
    val importance: ImportanceLevel? = null
)

data class CanvasNode(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val x: Float = 80f,
    val y: Float = 80f,
    val isSticky: Boolean = true
)

data class CanvasEdge(
    val id: String = UUID.randomUUID().toString(),
    val fromNodeId: String,
    val toNodeId: String
)

data class StrokePoint(
    val x: Float,
    val y: Float
)

data class InkStroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<StrokePoint>,
    val strokeWidth: Float = 4f
)

object DeimosJsonCodec {
    fun encodeBlocks(blocks: List<NoteBlock>): String {
        val arr = JSONArray()
        blocks.forEach { block ->
            val obj = JSONObject().apply {
                put("id", block.id)
                put("type", block.type.name)
                put("text", block.text)
                put("checked", block.checked)
                put("imageUri", block.imageUri)
                if (block.importance != null) {
                    put("importance", block.importance.name)
                }
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeBlocks(raw: String): List<NoteBlock> {
        if (raw.isBlank()) return listOf(NoteBlock())
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<NoteBlock>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val impStr = obj.optString("importance", "")
                list.add(
                    NoteBlock(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        type = BlockType.fromNameSafe(obj.optString("type")),
                        text = obj.optString("text", ""),
                        checked = obj.optBoolean("checked", false),
                        imageUri = obj.optString("imageUri", ""),
                        importance = if (impStr.isBlank()) null else ImportanceLevel.fromNameSafe(impStr)
                    )
                )
            }
            if (list.isEmpty()) listOf(NoteBlock()) else list
        } catch (_: Exception) {
            listOf(NoteBlock(text = raw))
        }
    }

    fun encodeNodes(nodes: List<CanvasNode>): String {
        val arr = JSONArray()
        nodes.forEach { node ->
            arr.put(
                JSONObject().apply {
                    put("id", node.id)
                    put("text", node.text)
                    put("x", node.x.toDouble())
                    put("y", node.y.toDouble())
                    put("isSticky", node.isSticky)
                }
            )
        }
        return arr.toString()
    }

    fun decodeNodes(raw: String): List<CanvasNode> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                CanvasNode(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    text = obj.optString("text", ""),
                    x = obj.optDouble("x", 60.0).toFloat(),
                    y = obj.optDouble("y", 60.0).toFloat(),
                    isSticky = obj.optBoolean("isSticky", true)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeEdges(edges: List<CanvasEdge>): String {
        val arr = JSONArray()
        edges.forEach { edge ->
            arr.put(
                JSONObject().apply {
                    put("id", edge.id)
                    put("fromNodeId", edge.fromNodeId)
                    put("toNodeId", edge.toNodeId)
                }
            )
        }
        return arr.toString()
    }

    fun decodeEdges(raw: String): List<CanvasEdge> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                CanvasEdge(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    fromNodeId = obj.optString("fromNodeId", ""),
                    toNodeId = obj.optString("toNodeId", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeStrokes(strokes: List<InkStroke>): String {
        val arr = JSONArray()
        strokes.forEach { stroke ->
            val pts = JSONArray()
            stroke.points.forEach { pt ->
                pts.put(
                    JSONObject().apply {
                        put("x", pt.x.toDouble())
                        put("y", pt.y.toDouble())
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", stroke.id)
                    put("strokeWidth", stroke.strokeWidth.toDouble())
                    put("points", pts)
                }
            )
        }
        return arr.toString()
    }

    fun decodeStrokes(raw: String): List<InkStroke> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val ptsArr = obj.optJSONArray("points") ?: JSONArray()
                val points = (0 until ptsArr.length()).map { j ->
                    val pt = ptsArr.getJSONObject(j)
                    StrokePoint(
                        x = pt.optDouble("x", 0.0).toFloat(),
                        y = pt.optDouble("y", 0.0).toFloat()
                    )
                }
                InkStroke(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    points = points,
                    strokeWidth = obj.optDouble("strokeWidth", 4.0).toFloat()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

fun List<NoteBlock>.computeWordCount(): Int {
    return sumOf { block ->
        block.text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
}

fun List<NoteBlock>.buildPreviewText(): String {
    return mapNotNull { it.text.trim().takeIf { t -> t.isNotBlank() } }
        .joinToString(" · ")
        .take(160)
}
