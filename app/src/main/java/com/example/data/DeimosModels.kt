package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class DeimosSection(val label: String, val issueCode: String) {
    HOME("Home", "01"),
    MY_NOTES("My Notes", "02"),
    QUICK_CAPTURE("Quick Capture", "03"),
    IMPORTANT_POINTS("Important Points", "04"),
    SETTINGS("Settings", "05")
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
    QUOTE("Quote", "QUOTE"),
    IMPORTANT_POINT("Important Point", "POINT"),
    TASK("Task", "TASK");

    companion object {
        val visibleKinds = listOf(THOUGHT, IDEA, QUOTE, IMPORTANT_POINT)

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

    fun encodeNodes(nodes: List<CanvasNode>): String = "[]"
    fun decodeNodes(raw: String): List<CanvasNode> = emptyList()
    fun encodeEdges(edges: List<CanvasEdge>): String = "[]"
    fun decodeEdges(raw: String): List<CanvasEdge> = emptyList()
    fun encodeStrokes(strokes: List<InkStroke>): String = "[]"
    fun decodeStrokes(raw: String): List<InkStroke> = emptyList()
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
