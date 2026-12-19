package com.example.pulselog.core.database.repository

import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.mapper.toDomain
import com.example.pulselog.core.database.mapper.toEntity
import com.example.pulselog.core.database.mapper.toTagEntities
import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalFilter
import java.time.LocalDate
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class JournalRepositoryImpl @Inject constructor(
    private val dao: JournalDao,
) : JournalRepository {

    override fun observeEntries(tag: String?) =
        (if (tag == null) dao.observeAll() else dao.observeByTag(tag))
            .map { list -> list.map { it.toDomain() } }

    override fun observeTags() = dao.observeAllTags()

    override fun observeDaySummaries(from: LocalDate, to: LocalDate) =
        dao.observeDayMoods(from.toEpochDay(), to.toEpochDay())
            .map { list -> list.map { it.toDomain() } }

    override suspend fun save(entry: JournalEntry) =
        dao.save(entry.toEntity(), entry.toTagEntities())

    override suspend fun delete(id: String) =
        dao.deleteById(id)

    override suspend fun getEntries(window: DateWindow) =
        dao.getBetween(window.from.toEpochDay(), window.to.toEpochDay()).map { it.toDomain() }

    override fun observeEntries(filter: JournalFilter) =
        dao.observeFiltered(filter.mood?.value, filter.text?.escapeLike(), filter.tag)
            .map { list -> list.map { it.toDomain() } }
}

private fun String.escapeLike() = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")