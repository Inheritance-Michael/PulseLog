package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.domain.usecase.util.SaveJournalResult
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalRules
import com.example.pulselog.core.model.journal.MoodScore
import com.sun.org.apache.xalan.internal.lib.ExsltDatetime.date
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class SaveJournal @Inject constructor(
    private val journal: JournalRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(
        text: String,
        mood : MoodScore,
        rawTags: List<String>,
        existing: JournalEntry? = null
    ): SaveJournalResult{
       val content = text.trim()
        JournalRules.validateContent(content)?.let { return SaveJournalResult.Invalid(it) }

        val entry = JournalEntry(
            id = existing?.id ?: UUID.randomUUID().toString(),
            content = content,
            mood = mood,
            tags = rawTags.mapNotNull(JournalRules::normalizeTag).distinct().sorted(),
            createdAt = existing?.createdAt ?: clock.instant(),
            date = existing?.date ?: LocalDate.now()
        )
        journal.save(entry)
        return SaveJournalResult.Saved(entry.id)
    }
}