package com.example.pulselog.core.ai

/**
 * Builds the Gemini Nano prompt for a weekly reflection and parses the model's reply.
 *
 * The model is asked for a fixed `SUMMARY:` / `QUOTE:` format. Small on-device models don't
 * always follow it, so [parse] also accepts plain text and only rejects empty replies.
 */
internal object WeeklyReflectionPrompt {

    const val SYSTEM_INSTRUCTION =
        "You are PulseLog's supportive reflection coach. You read one week of a person's habit " +
            "and mood-journal data and write a short, warm, specific reflection in the second person. " +
            "Only mention facts present in the data. Do not give medical or clinical advice. " +
            "Reply in exactly this format:\n" +
            "SUMMARY: <2-3 sentences, at most 60 words>\n" +
            "QUOTE: <one short motivational sentence, at most 15 words>"

    private const val MAX_HABITS = 15

    private val SUMMARY_REGEX = Regex(
        """SUMMARY:\s*(.*?)(?=\s*QUOTE:|$)""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val QUOTE_REGEX = Regex(
        """QUOTE:\s*(.+)""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val WHITESPACE = Regex("""\s+""")

    fun build(snapshot: WeeklySnapshot): String = buildString {
        appendLine("Week: ${snapshot.startDate} to ${snapshot.endDate}")

        appendLine("Habits (${snapshot.completedToday} of ${snapshot.habits.size} completed today):")
        if (snapshot.habits.isEmpty()) appendLine("- none tracked yet")
        snapshot.habits.take(MAX_HABITS).forEach { habit ->
            val today = if (habit.isCompletedToday) "done today" else "not done today"
            appendLine(
                "- ${habit.title.oneLine()} (${habit.category.name.lowercase()}): " +
                    "current streak ${habit.currentStreak} days, best ${habit.bestStreak} days, $today"
            )
        }

        appendLine("Journal entries:")
        if (snapshot.entries.isEmpty()) appendLine("- none this week")
        snapshot.entries.forEach { entry ->
            appendLine(
                "- ${entry.date}, mood ${entry.moodScore.label} (${entry.moodScore.value}/5): " +
                    "\"${entry.reflection.oneLine()}\""
            )
        }

        append("Write the weekly reflection now.")
    }

    /** Returns null when the reply has no usable summary, so the caller can fall back. */
    fun parse(raw: String): ParsedReflection? {
        val text = raw.replace("*", "").trim()
        if (text.isEmpty()) return null

        val quoteMatch = QUOTE_REGEX.find(text)
        val summary = SUMMARY_REGEX.find(text)?.groupValues?.get(1)
            ?: text.substring(0, quoteMatch?.range?.first ?: text.length)
        val quote = quoteMatch?.groupValues?.get(1)?.cleanup()?.takeIf { it.isNotEmpty() }

        return summary.cleanup().takeIf { it.isNotEmpty() }?.let { ParsedReflection(it, quote) }
    }

    private fun String.oneLine(): String = replace(WHITESPACE, " ").trim()

    private fun String.cleanup(): String = oneLine().trim('"', '“', '”').trim()
}

internal data class ParsedReflection(val summary: String, val quote: String?)
