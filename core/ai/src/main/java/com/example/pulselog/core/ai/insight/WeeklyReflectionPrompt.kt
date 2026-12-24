package com.example.pulselog.core.ai.insight

/**
 * Builds the Gemini Nano prompt for a weekly insight and parses the model's reply.
 *
 * The model is asked for fixed `SUMMARY:` / `TRENDS:` / `ACTIONS:` sections. Small on-device
 * models drift from formats, so [parse] accepts common variants (markdown, numbering, "Key trends",
 * "Action items") but rejects any reply that lacks a summary, a trend or an action.
 */
internal object WeeklyReflectionPrompt {

    const val SYSTEM_INSTRUCTION =
        "You are PulseLog's supportive reflection coach. You read one week of a person's habit " +
            "and mood-journal data and write a short, warm, specific reflection in the second person. " +
            "Only mention facts present in the data. Do not give medical or clinical advice. " +
            "Reply in exactly this format:\n" +
            "SUMMARY: <2 sentences, at most 50 words>\n" +
            "TRENDS:\n- <trend>\n- <trend>\n- <optional third trend>\n" +
            "ACTIONS:\n- <action>\n- <action>\n- <optional third action>\n" +
            "Each trend and action is one sentence of at most 20 words."

    private const val MAX_HABITS = 15
    private const val MAX_ENTRIES = 14
    private const val MAX_ITEMS = 3

    private val HEADER = Regex(
        """^\s*#*\s*(summary|key trends|trends?|action items|actions?)\s*:\s*(.*)$""",
        RegexOption.IGNORE_CASE
    )
    private val BULLET = Regex("""^\s*(?:[-•*]|\d+[.)])\s+""")
    private val WHITESPACE = Regex("""\s+""")

    fun build(facts: InsightFacts): String = buildString {
        appendLine("Week: ${facts.window.from} to ${facts.window.to} (${facts.window.days} days)")

        val overall = facts.overallPercent
        if (overall == null) {
            appendLine("Overall: no habit check-ins were planned.")
        } else {
            appendLine("Overall: ${facts.completed} of ${facts.expected} planned check-ins completed ($overall%).")
        }

        appendLine(
            "Streak: current ${facts.streak.current} ${plural(facts.streak.current, "day")}, " +
                "longest ${facts.streak.longest} ${plural(facts.streak.longest, "day")}."
        )

        appendLine("Habits:")
        if (facts.adherence.isEmpty()) appendLine("- none tracked")
        facts.adherence.take(MAX_HABITS).forEach {
            appendLine(
                "- ${it.habit.title.oneLine()} (${it.habit.category.name.lowercase()}): " +
                    "${it.completedDays} of ${it.expectedDays} days"
            )
        }

        appendLine("Journal entries:")
        if (facts.entries.isEmpty()) appendLine("- none this week")
        facts.entries.takeLast(MAX_ENTRIES).forEach {
            appendLine("- ${it.date}, mood ${it.mood.label} (${it.mood.value}/5): \"${it.content.oneLine()}\"")
        }

        append("Write the weekly reflection now.")
    }

    /** Returns null when the reply has no summary, trend or action, so the caller can fall back. */
    fun parse(raw: String): ParsedReflection? {
        val summary = mutableListOf<String>()
        val trends = mutableListOf<String>()
        val actions = mutableListOf<String>()
        var section: MutableList<String>? = null

        raw.replace("**", "").replace("__", "").lines().forEach { line ->
            val header = HEADER.find(line)
            val text = if (header != null) {
                val name = header.groupValues[1].lowercase()
                section = when {
                    name.startsWith("summary") -> summary
                    name.contains("trend") -> trends
                    else -> actions
                }
                header.groupValues[2]
            } else {
                line
            }
            val item = text.replace(BULLET, "").cleanup()
            if (item.isNotEmpty()) section?.add(item)
        }

        val summaryText = summary.joinToString(" ").cleanup()
        if (summaryText.isEmpty() || trends.isEmpty() || actions.isEmpty()) return null
        return ParsedReflection(summaryText, trends.take(MAX_ITEMS), actions.take(MAX_ITEMS))
    }

    private fun String.oneLine(): String = replace(WHITESPACE, " ").trim()

    private fun String.cleanup(): String = oneLine().trim('"', '\u201C', '\u201D').trim()
}

internal data class ParsedReflection(
    val summary: String,
    val trends: List<String>,
    val actions: List<String>
)
