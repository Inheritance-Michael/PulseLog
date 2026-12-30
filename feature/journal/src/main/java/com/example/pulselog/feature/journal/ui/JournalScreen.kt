package com.example.pulselog.feature.journal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.accentColor
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.PulseCard
import com.example.pulselog.core.ui.component.PulseIconBadge
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseTheme
import com.example.pulselog.feature.journal.R
import com.example.pulselog.feature.journal.state.JournalEvent
import com.example.pulselog.feature.journal.state.JournalUiState
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Suppress("ParamsComparedByRef")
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
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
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
    val tokens = PulseTheme.tokens
    var showTagDialog by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<JournalEntry?>(null) }
    val timeLabel = remember {
        "Today, ${LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))}"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Rounded pill search bar
        item {
            OutlinedTextField(
                value = state.searchText,
                onValueChange = { onEvent(JournalEvent.SearchChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = CircleShape,
                placeholder = { Text(stringResource(R.string.journal_search_hint)) },
                leadingIcon = {
                    Icon(
                        painterResource(PulseIcons.Search),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { onEvent(JournalEvent.ToggleHeatmap) }) {
                        Icon(
                            painter = painterResource(PulseIcons.Calendar),
                            contentDescription = stringResource(R.string.journal_heatmap_toggle),
                            tint = if (state.showHeatmap) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    unfocusedBorderColor = tokens.cardBorder,
                ),
            )
        }

        // Mood filter pills with colored dots
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    val sel = state.selectedMood == null
                    Surface(
                        onClick = { onEvent(JournalEvent.MoodFilterSelected(null)) },
                        shape = CircleShape,
                        color = if (sel) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else tokens.cardBorder,
                        ),
                    ) {
                        Text(
                            text = "All (${state.totalCount})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                items(MoodScore.entries.reversed()) { mood ->
                    val sel = state.selectedMood == mood
                    val moodColor = mood.accentColor()
                    Surface(
                        onClick = { onEvent(JournalEvent.MoodFilterSelected(if (sel) null else mood)) },
                        shape = CircleShape,
                        color = if (sel) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (sel) moodColor.copy(alpha = 0.7f) else tokens.cardBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(moodColor),
                            )
                            Text(
                                text = mood.label(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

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

        // Composer card matching Image 7
        item {
            PulseCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painter = painterResource(PulseIcons.Journal),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (state.editingEntry != null) R.string.journal_composer_editing
                                    else R.string.journal_composer_title,
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (state.editingEntry != null) {
                            TextButton(onClick = { onEvent(JournalEvent.CancelEdit) }) {
                                Text(stringResource(R.string.journal_cancel_edit))
                            }
                        } else {
                            PulseBadge(
                                text = timeLabel,
                                containerColor = tokens.pillSurface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "Current Pulse",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            state.composerMood.label(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = state.composerMood.accentColor(),
                        )
                    }

                    // Recessed 5-mood selector well
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.recessedSurface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            MoodScore.entries.forEach { mood ->
                                val selected = state.composerMood == mood
                                val moodColor = mood.accentColor()
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
                                            else Color.Transparent,
                                        )
                                        .then(
                                            if (selected) Modifier.border(1.dp, moodColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                            else Modifier,
                                        )
                                        .clickable { onEvent(JournalEvent.ComposerMoodSelected(mood)) }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) moodColor.copy(alpha = 0.18f) else Color.Transparent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(mood.iconRes()),
                                            contentDescription = mood.label(),
                                            tint = if (selected) moodColor else moodColor.copy(alpha = 0.72f),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Text(
                                        text = mood.label(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) moodColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    // Recessed reflection editor box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.recessedSurface,
                        border = BorderStroke(
                            1.dp,
                            if (state.contentError != null) MaterialTheme.colorScheme.error else tokens.cardBorder,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(bottom = 10.dp)) {
                            OutlinedTextField(
                                value = state.composerText,
                                onValueChange = { onEvent(JournalEvent.ComposerTextChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 6,
                                placeholder = { Text(stringResource(R.string.journal_composer_hint)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                ),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(PulseIcons.Lock),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = when (state.contentError) {
                                            ContentError.BLANK -> stringResource(R.string.journal_error_blank)
                                            ContentError.TOO_LONG -> stringResource(R.string.journal_error_too_long, state.maxChars)
                                            null -> "Room DB on-device"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.contentError != null) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${state.charCount} / ${state.maxChars}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Tags row
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Tags:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        state.composerTags.forEach { tag ->
                            Surface(
                                onClick = { onEvent(JournalEvent.RemoveTag(tag)) },
                                shape = CircleShape,
                                color = tokens.pillSurface,
                                border = BorderStroke(1.dp, tokens.cardBorder),
                            ) {
                                Text(
                                    text = "#$tag ×",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                        Surface(
                            onClick = { showTagDialog = true },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                        ) {
                            Text(
                                text = stringResource(R.string.journal_add_tag),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    // Mint Save button
                    Button(
                        onClick = { onEvent(JournalEvent.SaveEntry) },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape,
                    ) {
                        Icon(
                            painter = painterResource(PulseIcons.Save),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(18.dp),
                        )
                        Text(
                            stringResource(R.string.journal_save_entry),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Feed header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(PulseIcons.Refresh),
                        contentDescription = null,
                        tint = tokens.sky,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        stringResource(R.string.journal_recent_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    "100% offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.entries.isEmpty()) {
            item {
                PulseCard(Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.journal_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                    )
                }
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
    val tokens = PulseTheme.tokens
    val moodColor = entry.mood.accentColor()
    val formatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a", Locale.getDefault()) }
    val dateText = remember(entry.createdAt) {
        entry.createdAt.atZone(ZoneId.systemDefault()).format(formatter)
    }
    val ageText = remember(entry.createdAt) { relativeAge(entry.createdAt) }

    PulseCard(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PulseIconBadge(
                        iconRes = entry.mood.iconRes(),
                        tint = moodColor,
                        size = 34.dp,
                        iconSize = 19.dp,
                    )
                    Text(
                        entry.mood.label(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = moodColor,
                    )
                }
                Text(
                    dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(entry.content, style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    entry.tags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = tokens.pillSurface,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                        ) {
                            Text(
                                "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        ageText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(PulseIcons.Delete),
                            contentDescription = stringResource(R.string.journal_delete_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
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
    val tokens = PulseTheme.tokens
    val map = remember(summaries) { summaries.associateBy { it.date } }
    val monthLabel = remember(month) {
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }
    val summaryText = stringResource(R.string.journal_heatmap_summary, summaries.size)

    PulseCard(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = summaryText },
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(painterResource(PulseIcons.ArrowBack), contentDescription = "Previous month")
                }
                Text(monthLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                                entry == null -> tokens.recessedSurface
                                entry.averageMood >= 4.0 -> tokens.mint.copy(alpha = 0.72f)
                                entry.averageMood >= 3.0 -> tokens.amber.copy(alpha = 0.65f)
                                else -> tokens.coral.copy(alpha = 0.6f)
                            }
                            val fg = when {
                                selectedDay == date -> MaterialTheme.colorScheme.onPrimary
                                entry != null -> Color(0xFF0A1412)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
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
