package com.example.pulselog.feature.dashboard.editor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.core.model.common.AccentTone
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitError
import com.example.pulselog.core.model.habit.HabitGlyph
import com.example.pulselog.core.model.habit.HabitRules
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.feature.dashboard.R
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HabitEditorScreenRoot(
    onBack: () -> Unit,
    viewModel: HabitEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showTimePickerAfterPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            showTimePickerAfterPermission = true
        } else {
            viewModel.onEvent(HabitEditorEvent.ReminderChanged(null))
            scope.launch {
                snackbarHostState.showSnackbar("Notification permission denied. Reminder kept off.")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HabitEditorEffect.NavigateBack -> onBack()
                is HabitEditorEffect.Snackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    HabitEditorScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onRequestReminderPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                false
            } else {
                true
            }
        },
        openTimePickerSignal = showTimePickerAfterPermission,
        onTimePickerSignalConsumed = { showTimePickerAfterPermission = false },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun HabitEditorScreen(
    state: HabitEditorUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (HabitEditorEvent) -> Unit,
    onRequestReminderPermission: () -> Boolean,
    openTimePickerSignal: Boolean = false,
    onTimePickerSignalConsumed: () -> Unit = {},
) {
    var showTimePicker by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openTimePickerSignal) {
        if (openTimePickerSignal) {
            showTimePicker = true
            onTimePickerSignalConsumed()
        }
    }

    val isEdit = (state as? HabitEditorUiState.Ready)?.isEditMode == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.editor_title_edit else R.string.editor_title_new,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(HabitEditorEvent.Back) }) {
                        Icon(
                            painter = painterResource(PulseIcons.ArrowBack),
                            contentDescription = stringResource(R.string.editor_back_cd),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (state) {
            HabitEditorUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            is HabitEditorUiState.Ready -> {
                val draft = state.draft
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Live preview card
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(draft.accentColor).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(glyphOf(draft.iconKey).iconRes()),
                                    contentDescription = null,
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = draft.title.ifBlank { stringResource(R.string.editor_preview_placeholder) },
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                val subtitle = buildString {
                                    append(draft.category.label())
                                    if (draft.goal.target > 1 || draft.goal.unit.isNotBlank()) {
                                        append(" · ${draft.goal.target} ${draft.goal.unit}".trimEnd())
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Title
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { onEvent(HabitEditorEvent.TitleChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.editor_title_label)) },
                        singleLine = true,
                        isError = HabitError.TITLE_BLANK in state.errors || HabitError.TITLE_TOO_LONG in state.errors,
                        supportingText = {
                            val err = when {
                                HabitError.TITLE_BLANK in state.errors -> stringResource(R.string.editor_error_title_blank)
                                HabitError.TITLE_TOO_LONG in state.errors -> stringResource(R.string.editor_error_title_long)
                                else -> "${draft.title.length}/${HabitRules.MAX_TITLE}"
                            }
                            Text(err)
                        },
                    )

                    // Description
                    OutlinedTextField(
                        value = draft.description,
                        onValueChange = { onEvent(HabitEditorEvent.DescriptionChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.editor_description_label)) },
                        maxLines = 3,
                        isError = HabitError.DESCRIPTION_TOO_LONG in state.errors,
                        supportingText = {
                            val err = if (HabitError.DESCRIPTION_TOO_LONG in state.errors) {
                                stringResource(R.string.editor_error_desc_long)
                            } else {
                                "${draft.description.length}/${HabitRules.MAX_DESCRIPTION}"
                            }
                            Text(err)
                        },
                    )

                    // Category chips
                    Text(stringResource(R.string.editor_category_label), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HabitCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = draft.category == cat,
                                onClick = { onEvent(HabitEditorEvent.CategoryChanged(cat)) },
                                label = { Text(cat.label()) },
                            )
                        }
                    }

                    // Glyph grid
                    Text(stringResource(R.string.editor_icon_label), style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HabitGlyph.entries.forEach { glyph ->
                            val selected = draft.iconKey == glyph.name
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                    )
                                    .clickable(role = Role.RadioButton) { onEvent(HabitEditorEvent.GlyphChanged(glyph)) }
                                    .semantics { contentDescription = glyph.name.lowercase() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(glyph.iconRes()),
                                    contentDescription = null,
                                )
                            }
                        }
                    }

                    // Accent swatches
                    Text(stringResource(R.string.editor_accent_label), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentTone.entries.forEach { tone ->
                            val selected = draft.accentColor == tone.argb
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (selected) {
                                            Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(Color(tone.argb))
                                    .clickable(role = Role.RadioButton) { onEvent(HabitEditorEvent.AccentChanged(tone)) }
                                    .semantics { contentDescription = tone.name.lowercase() },
                            )
                        }
                    }

                    // Cadence segmented control
                    Text(stringResource(R.string.editor_cadence_label), style = MaterialTheme.typography.labelLarge)
                    val cadenceIndex = when (draft.frequency) {
                        Frequency.Daily -> 0
                        is Frequency.TimesPerWeek -> 1
                        is Frequency.SpecificDays -> 2
                    }
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        val labels = listOf(
                            stringResource(R.string.editor_cadence_daily),
                            stringResource(R.string.editor_cadence_weekly),
                            stringResource(R.string.editor_cadence_specific),
                        )
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = cadenceIndex == idx,
                                onClick = {
                                    val next = when (idx) {
                                        0 -> Frequency.Daily
                                        1 -> Frequency.TimesPerWeek(3)
                                        else -> Frequency.SpecificDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY))
                                    }
                                    onEvent(HabitEditorEvent.FrequencyChanged(next))
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size),
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }

                    when (val freq = draft.frequency) {
                        Frequency.Daily -> Unit
                        is Frequency.TimesPerWeek -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                IconButton(
                                    onClick = { onEvent(HabitEditorEvent.FrequencyChanged(Frequency.TimesPerWeek((freq.times - 1).coerceAtLeast(1)))) },
                                    enabled = freq.times > 1,
                                ) {
                                    Icon(painterResource(PulseIcons.Remove), contentDescription = "Decrease weekly target")
                                }
                                Text("${freq.times} days / week", style = MaterialTheme.typography.titleMedium)
                                IconButton(
                                    onClick = { onEvent(HabitEditorEvent.FrequencyChanged(Frequency.TimesPerWeek((freq.times + 1).coerceAtMost(7)))) },
                                    enabled = freq.times < 7,
                                ) {
                                    Icon(painterResource(PulseIcons.Add), contentDescription = "Increase weekly target")
                                }
                            }
                        }
                        is Frequency.SpecificDays -> {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DayOfWeek.entries.forEach { day ->
                                    val selected = day in freq.days
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val updated = if (selected) freq.days - day else freq.days + day
                                            onEvent(HabitEditorEvent.FrequencyChanged(Frequency.SpecificDays(updated)))
                                        },
                                        label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
                                    )
                                }
                            }
                            if (HabitError.NO_DAYS_SELECTED in state.errors) {
                                Text(
                                    stringResource(R.string.editor_error_no_days),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    // Goal stepper & unit presets
                    Text(stringResource(R.string.editor_goal_label), style = MaterialTheme.typography.labelLarge)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconButton(
                            onClick = { onEvent(HabitEditorEvent.GoalTargetChanged(draft.goal.target - 1)) },
                            enabled = draft.goal.target > 1,
                        ) {
                            Icon(painterResource(PulseIcons.Remove), contentDescription = "Decrease goal")
                        }
                        Text("${draft.goal.target}", style = MaterialTheme.typography.titleLarge)
                        IconButton(
                            onClick = { onEvent(HabitEditorEvent.GoalTargetChanged(draft.goal.target + 1)) },
                        ) {
                            Icon(painterResource(PulseIcons.Add), contentDescription = "Increase goal")
                        }
                    }
                    OutlinedTextField(
                        value = draft.goal.unit,
                        onValueChange = { onEvent(HabitEditorEvent.GoalUnitChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.editor_unit_label)) },
                        singleLine = true,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("mins", "glasses", "pages", "").forEach { preset ->
                            FilterChip(
                                selected = draft.goal.unit == preset,
                                onClick = { onEvent(HabitEditorEvent.GoalUnitChanged(preset)) },
                                label = { Text(preset.ifEmpty { stringResource(R.string.editor_unit_none) }) },
                            )
                        }
                    }

                    // Reminder switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.editor_reminder_label), style = MaterialTheme.typography.titleSmall)
                            val remText = draft.reminderMinuteOfDay?.let { min ->
                                "%02d:%02d".format(min / 60, min % 60)
                            } ?: stringResource(R.string.editor_reminder_off)
                            Text(
                                remText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (draft.reminderMinuteOfDay != null) {
                            TextButton(onClick = { showTimePicker = true }) {
                                Text(stringResource(R.string.editor_change_time))
                            }
                        }
                        Switch(
                            checked = draft.reminderMinuteOfDay != null,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    if (onRequestReminderPermission()) {
                                        showTimePicker = true
                                    }
                                } else {
                                    onEvent(HabitEditorEvent.ReminderChanged(null))
                                }
                            },
                        )
                    }

                    // Widget switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            stringResource(R.string.editor_show_on_widget),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Switch(
                            checked = draft.showOnWidget,
                            onCheckedChange = { onEvent(HabitEditorEvent.ShowOnWidgetChanged(it)) },
                        )
                    }

                    Button(
                        onClick = { onEvent(HabitEditorEvent.Save) },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.editor_save))
                    }

                    if (state.isEditMode) {
                        HorizontalDivider()
                        Text(
                            stringResource(R.string.editor_lifecycle_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        OutlinedButton(
                            onClick = { showArchiveDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.editor_archive))
                        }
                        TextButton(
                            onClick = { showDeleteDialog = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.editor_delete))
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                if (showTimePicker) {
                    val initialMin = draft.reminderMinuteOfDay ?: (9 * 60)
                    val timePickerState = rememberTimePickerState(
                        initialHour = initialMin / 60,
                        initialMinute = initialMin % 60,
                    )
                    AlertDialog(
                        onDismissRequest = { showTimePicker = false },
                        title = { Text(stringResource(R.string.editor_reminder_label)) },
                        text = { TimePicker(state = timePickerState) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val minuteOfDay = timePickerState.hour * 60 + timePickerState.minute
                                    onEvent(HabitEditorEvent.ReminderChanged(minuteOfDay))
                                    showTimePicker = false
                                },
                            ) { Text(stringResource(R.string.editor_confirm)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showTimePicker = false }) {
                                Text(stringResource(R.string.dashboard_date_picker_cancel))
                            }
                        },
                    )
                }

                if (showArchiveDialog) {
                    var archiveNote by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showArchiveDialog = false },
                        title = { Text(stringResource(R.string.editor_archive)) },
                        text = {
                            OutlinedTextField(
                                value = archiveNote,
                                onValueChange = { archiveNote = it },
                                label = { Text(stringResource(R.string.editor_archive_note_label)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showArchiveDialog = false
                                    onEvent(HabitEditorEvent.Archive(archiveNote))
                                },
                            ) { Text(stringResource(R.string.editor_archive)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showArchiveDialog = false }) {
                                Text(stringResource(R.string.dashboard_date_picker_cancel))
                            }
                        },
                    )
                }

                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
                        text = { Text(stringResource(R.string.editor_delete_confirm_body)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showDeleteDialog = false
                                    onEvent(HabitEditorEvent.Delete)
                                },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) { Text(stringResource(R.string.editor_delete)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text(stringResource(R.string.dashboard_date_picker_cancel))
                            }
                        },
                    )
                }
            }
        }
    }
}
