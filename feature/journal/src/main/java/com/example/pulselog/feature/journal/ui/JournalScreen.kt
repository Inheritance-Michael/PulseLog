package com.example.pulselog.feature.journal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.feature.journal.R
import com.example.pulselog.feature.journal.state.JournalEvent
import com.example.pulselog.feature.journal.state.JournalUiState
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun JournalRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JournalViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    JournalScreen(
        uiState = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@Composable
internal fun JournalScreen(
    uiState: JournalUiState,
    onEvent: (JournalEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        when (uiState) {
            JournalUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            JournalUiState.Error -> Text(
                stringResource(R.string.journal_error),
                modifier = Modifier.align(Alignment.Center),
            )
            is JournalUiState.Success -> JournalContent(uiState, onEvent)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalContent(
    state: JournalUiState.Success,
    onEvent: (JournalEvent) -> Unit,
) {
    var showTagDialog by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<JournalEntry?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Search + Heatmap toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.searchText,
                    onValueChange = { onEvent(JournalEvent.SearchChanged(it)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.journal_search_hint)) },
                    leadingIcon = { Icon(painterResource(PulseIcons.Search), contentDescription = null) },
                )
                IconButton(onClick = { onEvent(JournalEvent.ToggleHeatmap) }) {
                    Icon(
                        painter = painterResource(PulseIcons.Calendar),
                        contentDescription = stringResource(R.string.journal_heatmap_toggle),
                        tint = if (state.showHeatmap) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        // Mood filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedMood == null,
                        onClick = { onEvent(JournalEvent.MoodFilterSelected(null)) },
                        label = { Text(stringResource(R.string.journal_filter_all, state.totalCount)) },
                    )
                }
                items(MoodScore.entries.reversed()) { mood ->
                    FilterChip(
                        selected = state.selectedMood == mood,
                        onClick = {
                            onEvent(
                                JournalEvent.MoodFilterSelected(
                                    if (state.selectedMood == mood) null else mood,
                                ),
                            )
                        },
                        label = { Text(mood.label()) },
                    )
                }
            }
        }

        // Optional calendar heatmap
        if (state.showHeatmap) {
            item {
                JournalMonthHeatmap(
                    month = state.heatmapMonth,
                    summaries = state.daySummaries,
                    selectedDay = state.selectedDay,
                    onPrevMonth = { onEvent(JournalEvent.ChangeHeatmapMonth(-1)) },
                    onNextMonth = { onEvent(JournalEvent.ChangeHeatmapMonth(1)) },
                    onSelectDay = { day ->
                        onEvent(JournalEvent.DaySelected(if (state.selectedDay == day) null else day))
                    },
                )
            }
        }

        state.selectedDay?.let { day ->
            item {
                AssistChip(
                    onClick = { onEvent(JournalEvent.DaySelected(null)) },
                    label = {
                        Text(
                            stringResource(
                                R.string.journal_clear_day_filter,
                                day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                            ),
                        )
                    },
                )
            }
        }

        // Composer card
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                if (state.editingEntry != null) R.string.journal_composer_editing
                                else R.string.journal_composer_title,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (state.editingEntry != null) {
                            TextButton(onClick = { onEvent(JournalEvent.CancelEdit) }) {
                                Text(stringResource(R.string.journal_cancel_edit))
                            }
                        }
                    }

                    // 5-option mood selector
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MoodScore.entries.forEach { mood ->
                            val selected = state.composerMood == mood
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    )
                                    .clickable { onEvent(JournalEvent.ComposerMoodSelected(mood)) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    painter = painterResource(mood.iconRes()),
                                    contentDescription = mood.label(),
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    mood.label(),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.composerText,
                        onValueChange = { onEvent(JournalEvent.ComposerTextChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        placeholder = { Text(stringResource(R.string.journal_composer_hint)) },
                        isError = state.contentError != null,
                        supportingText = {
                            val message = when (state.contentError) {
                                ContentError.BLANK -> stringResource(R.string.journal_error_blank)
                                ContentError.TOO_LONG -> stringResource(R.string.journal_error_too_long, state.maxChars)
                                null -> "${state.charCount} / ${state.maxChars}"
                            }
                            Text(message)
                        },
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        state.composerTags.forEach { tag ->
                            InputChip(
                                selected = true,
                                onClick = { onEvent(JournalEvent.RemoveTag(tag)) },
                                label = { Text("#$tag") },
                            )
                        }
                        AssistChip(
                            onClick = { showTagDialog = true },
                            label = { Text(stringResource(R.string.journal_add_tag)) },
                        )
                    }

                    Button(
                        onClick = { onEvent(JournalEvent.SaveEntry) },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.journal_save_entry))
                    }
                }
            }
        }

        // Feed header
        item {
            Text(
                stringResource(R.string.journal_recent_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (state.entries.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.journal_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(state.entries, key = { it.id }) { entry ->
                JournalEntryCard(
                    entry = entry,
                    onEdit = { onEvent(JournalEvent.StartEdit(entry)) },
                    onDelete = { entryToDelete = entry },
                )
            }
        }
    }

    if (showTagDialog) {
        var newTag by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTagDialog = false },
            title = { Text(stringResource(R.string.journal_tag_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.journal_tag_input_label)) },
                    )
                    if (state.availableTags.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.availableTags.filter { it !in state.composerTags }.take(8).forEach { tag ->
                                AssistChip(
                                    onClick = {
                                        onEvent(JournalEvent.AddTag(tag))
                                        showTagDialog = false
                                    },
                                    label = { Text("#$tag") },
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(JournalEvent.AddTag(newTag))
                        showTagDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showTagDialog = false }) { Text("Cancel") }
            },
        )
    }

    entryToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text(stringResource(R.string.journal_delete_title)) },
            text = { Text(stringResource(R.string.journal_delete_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(JournalEvent.DeleteEntry(entry.id))
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.journal_delete_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEntryCard(
    entry: JournalEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val formatter = remember { DateTimeFormatter.ofPattern("MMM d · HH:mm", Locale.getDefault()) }
    val dateText = remember(entry.createdAt) {
        entry.createdAt.atZone(ZoneId.systemDefault()).format(formatter)
    }
    val ageText = remember(entry.createdAt) { relativeAge(entry.createdAt) }

    Card(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(entry.mood.iconRes()),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(entry.mood.label(), style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$dateText · $ageText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        painter = painterResource(PulseIcons.Delete),
                        contentDescription = stringResource(R.string.journal_delete_cd),
                    )
                }
            }
            Text(entry.content, style = MaterialTheme.typography.bodyMedium)
            if (entry.tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    entry.tags.forEach { tag ->
                        Text(
                            "#$tag",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalMonthHeatmap(
    month: YearMonth,
    summaries: List<JournalDaySummary>,
    selectedDay: LocalDate?,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (LocalDate) -> Unit,
) {
    val map = remember(summaries) { summaries.associateBy { it.date } }
    val monthLabel = remember(month) {
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }
    val summaryText = stringResource(R.string.journal_heatmap_summary, summaries.size)

    Card(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = summaryText },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(painterResource(PulseIcons.ArrowBack), contentDescription = "Previous month")
                }
                Text(monthLabel, style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onNextMonth) {
                    Icon(painterResource(PulseIcons.ArrowForward), contentDescription = "Next month")
                }
            }
            val firstDayOffset = month.atDay(1).dayOfWeek.value - 1
            val totalCells = firstDayOffset + month.lengthOfMonth()
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - firstDayOffset + 1
                        if (dayNum in 1..month.lengthOfMonth()) {
                            val date = month.atDay(dayNum)
                            val entry = map[date]
                            val bg = when {
                                selectedDay == date -> MaterialTheme.colorScheme.primary
                                entry == null -> MaterialTheme.colorScheme.surfaceVariant
                                entry.averageMood >= 4.0 -> MaterialTheme.colorScheme.primaryContainer
                                entry.averageMood >= 3.0 -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.tertiaryContainer
                            }
                            val fg = if (selectedDay == date) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .clickable { onSelectDay(date) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(dayNum.toString(), style = MaterialTheme.typography.labelSmall, color = fg)
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private fun relativeAge(instant: Instant): String {
    val d = Duration.between(instant, Instant.now())
    return when {
        d.toMinutes() < 1 -> "just now"
        d.toHours() < 1 -> "${d.toMinutes()}m ago"
        d.toDays() < 1 -> "${d.toHours()}h ago"
        else -> "${d.toDays()}d ago"
    }
}
