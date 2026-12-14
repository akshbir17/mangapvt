package com.example.data

import kotlinx.coroutines.delay

enum class AiAction(
    val title: String,
    val subtitle: String,
    val stamp: String
) {
    SUMMARIZE("Summarize Note", "Distill into crisp monochrome takeaways", "SUM"),
    EXTRACT_POINTS("Extract Important Points", "Surface key ideas to mark as callouts", "PTS"),
    ORGANIZE("Organize Messy Note", "Restructure into clear headings & lists", "ORG"),
    ACTION_ITEMS("Generate Action Items", "Convert prose into executable tasks", "ACT"),
    EXPLAIN("Explain Concept", "Break down complex terms step by step", "EXP"),
    CONVERT_THOUGHT("Structure Rough Thought", "Expand raw capture into a full outline", "STR"),
    SEARCH_NOTES("Search Personal Notes", "Synthesize answers across your archive", "ASK")
}

data class AiAssistantOutput(
    val action: AiAction,
    val headline: String,
    val body: String,
    val suggestedPoints: List<String> = emptyList(),
    val suggestedTasks: List<String> = emptyList(),
    val isPlaceholderResponse: Boolean = true,
    val firebaseNotice: String = FIREBASE_REQUIRED_NOTICE
)

const val FIREBASE_REQUIRED_NOTICE =
    "AI features require Firebase AI Logic. Enable Firebase to connect live Gemini models; sample placeholder responses are shown below."

interface DeimosAiRepository {
    suspend fun runAction(
        action: AiAction,
        inputText: String,
        noteTitle: String = "",
        contextNotes: List<NoteEntity> = emptyList()
    ): Result<AiAssistantOutput>
}

class PlaceholderDeimosAiRepository : DeimosAiRepository {
    override suspend fun runAction(
        action: AiAction,
        inputText: String,
        noteTitle: String,
        contextNotes: List<NoteEntity>
    ): Result<AiAssistantOutput> {
        delay(350)
        val cleanInput = inputText.trim()
        val subject = noteTitle.ifBlank { "Current Workspace Entry" }
        val snippet = cleanInput.lines().firstOrNull { it.isNotBlank() }?.take(90)
            ?: "your selected note"

        val output = when (action) {
            AiAction.SUMMARIZE -> AiAssistantOutput(
                action = action,
                headline = "[Sample Summary] $subject",
                body = "Sample AI condensation of \"$snippet\":\n\n" +
                    "• Core Thesis: Focuses on structured clarity and deliberate hierarchy.\n" +
                    "• Key Takeaway: Distill long prose into scannable monochrome markers.\n" +
                    "• Next Focus: Review linked collections and verify open checklist items."
            )
            AiAction.EXTRACT_POINTS -> AiAssistantOutput(
                action = action,
                headline = "[Sample Extracted Points] $subject",
                body = "Sample important points identified from \"$subject\". Tap below to save these directly to your Important Points hub:",
                suggestedPoints = listOf(
                    "Sample Point: Prioritize structural hierarchy over decorative clutter in \"$subject\".",
                    "Sample Point: Link recurring takeaways back to their parent collection for faster recall.",
                    "Sample Point: Convert high-leverage observations into explicit Action Required markers."
                )
            )
            AiAction.ORGANIZE -> AiAssistantOutput(
                action = action,
                headline = "[Sample Structured Draft] $subject",
                body = "# $subject\n\n## 1. Context\n$snippet\n\n## 2. Structured Outline\n• Key Observation — Clarify main objective.\n• Supporting Evidence — Group related references.\n• Open Questions — Capture unresolved threads for review."
            )
            AiAction.ACTION_ITEMS -> AiAssistantOutput(
                action = action,
                headline = "[Sample Action Items] $subject",
                body = "Sample next actions extracted from \"$subject\". Tap below to add these directly to your Tasks board:",
                suggestedTasks = listOf(
                    "Review and refine key takeaways in $subject",
                    "Tag and file $subject under its primary collection",
                    "Follow up on open questions from $subject"
                )
            )
            AiAction.EXPLAIN -> AiAssistantOutput(
                action = action,
                headline = "[Sample Concept Breakdown]",
                body = "Sample explanation for \"$snippet\":\n\n" +
                    "1. Plain Definition: Breaks a complex mechanism into small, inspectable mental models.\n" +
                    "2. Why It Matters: Helps connect isolated notes across your DEIMOS archive.\n" +
                    "3. Practical Analogy: Think of each concept as a single manga panel that gains full meaning when read alongside adjacent panels."
            )
            AiAction.CONVERT_THOUGHT -> AiAssistantOutput(
                action = action,
                headline = "[Sample Expanded Note]",
                body = "# Structured Concept\n\nRaw Spark: \"$snippet\"\n\n## Core Angle\nDevelop this spark into a focused thesis with concrete examples.\n\n## Next Steps\n• Gather two supporting references.\n• Sketch relationships on the DEIMOS Canvas."
            )
            AiAction.SEARCH_NOTES -> {
                val queryLower = cleanInput.lowercase()
                val matches = contextNotes.filter { note ->
                    !note.archived && (
                        note.title.lowercase().contains(queryLower) ||
                            note.previewText.lowercase().contains(queryLower) ||
                            note.tagsCsv.lowercase().contains(queryLower)
                        )
                }.take(3)
                val matchLines = if (matches.isEmpty()) {
                    "No direct keyword matches found in local notes for \"$cleanInput\"."
                } else {
                    matches.joinToString("\n") { "• ${it.title}: ${it.previewText.take(80)}" }
                }
                AiAssistantOutput(
                    action = action,
                    headline = "[Sample Archive Synthesis] \"$cleanInput\"",
                    body = "Sample synthesis across ${contextNotes.count { !it.archived }} active notes:\n\n$matchLines"
                )
            }
        }
        return Result.success(output)
    }
}
