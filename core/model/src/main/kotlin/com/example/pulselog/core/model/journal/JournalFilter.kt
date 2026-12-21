package com.example.pulselog.core.model.journal

data class JournalFilter(
    val text: String? = null,
    val tag: String? = null,
    val mood: MoodScore? = null
){
    companion object {
        /** "#dev" typed in the search box means a tag search; anything else is a text search. */
        fun parse(raw: String, mood: MoodScore? = null): JournalFilter {
            val q = raw.trim()
            return when {
                q.startsWith("#") -> JournalFilter(tag = JournalRules.normalizeTag(q), mood = mood)
                q.isEmpty() -> JournalFilter(mood = mood)
                else -> JournalFilter(text = q, mood = mood)
            }
        }
    }
}
