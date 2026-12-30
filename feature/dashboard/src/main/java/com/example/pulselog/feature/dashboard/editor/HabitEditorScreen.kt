package com.example.pulselog.feature.dashboard.editor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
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
import androidx.compose.ui.text.font.FontWeight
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
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.PulseCard
import com.example.pulselog.core.ui.component.PulseIconBadge
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseTheme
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
    val tokens = PulseTheme.tokens
    var showTimePicker by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openTimePickerSignal) {
        if (openTimePickerSignal) {
            showTimePicker = true
            onTimePickerSignalConsumed()
        }
    }

    val ready = state as? HabitEditorUiState.Ready
    val isEdit = ready?.isEditMode == true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        onClick = { onEvent(HabitEditorEvent.Back) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(PulseIcons.Close),
                                contentDescription = stringResource(R.string.editor_back_cd),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(if (isEdit) R.string.editor_title_edit else R.string.editor_title_new),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            PulseBadge(
                                text = if (isEdit) "Edit" else "New",
                                containerColor = tokens.pillSurface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Local Room Entity",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = { onEvent(HabitEditorEvent.Save) },
                        enabled = ready != null && !ready.isSaving,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                painter = painterResource(PulseIcons.Check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (state) {
            HabitEditorUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            is HabitEditorUiState.Ready -> {
                val draft = state.draft
                val accent = Color(draft.accentColor)
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Live preview card
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            PulseIconBadge(
                                iconRes = glyphOf(draft.iconKey).iconRes(),
                                tint = accent,
                                containerColor = accent.copy(alpha = 0.2f),
                                size = 46.dp,
                                iconSize = 22.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = draft.title.ifBlank { stringResource(R.string.editor_preview_placeholder) },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                val cadenceText = when (val f = draft.frequency) {
                                    Frequency.Daily -> "Daily"
                                    is Frequency.TimesPerWeek -> "${f.times}x/week"
                                    is Frequency.SpecificDays -> "${f.days.size} days/week"
                                }
                                val goalText = if (draft.goal.unit.isNotBlank()) {
                                    " • ${draft.goal.target} ${draft.goal.unit}"
                                } else if (draft.goal.target > 1) {
                                    " • ${draft.goal.target}"
                                } else {
                                    ""
                                }
                                Text(
                                    text = "$cadenceText$goalText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(PulseIcons.Check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Title card
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = "Habit Title *",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (HabitError.TITLE_BLANK in state.errors || HabitError.TITLE_TOO_LONG in state.errors) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                            OutlinedTextField(
                                value = draft.title,
                                onValueChange = { onEvent(HabitEditorEvent.TitleChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. Morning Mobility & Yoga") },
                                singleLine = true,
                                colors = fieldColors,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = when {
                                        HabitError.TITLE_BLANK in state.errors -> stringResource(R.string.editor_error_title_blank)
                                        HabitError.TITLE_TOO_LONG in state.errors -> stringResource(R.string.editor_error_title_long)
                                        else -> ""
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Text(
                                    text = "${draft.title.length}/${HabitRules.MAX_TITLE}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Description card
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = stringResource(R.string.editor_description_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = draft.description,
                                onValueChange = { onEvent(HabitEditorEvent.DescriptionChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("10 mins light stretching before screen time") },
                                maxLines = 3,
                                colors = fieldColors,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (HabitError.DESCRIPTION_TOO_LONG in state.errors) {
                                        stringResource(R.string.editor_error_desc_long)
                                    } else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Text(
                                    text = "${draft.description.length}/${HabitRules.MAX_DESCRIPTION}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Category pills
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.editor_category_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HabitCategory.entries.forEach { cat ->
                                val selected = draft.category == cat
                                Surface(
                                    onClick = { onEvent(HabitEditorEvent.CategoryChanged(cat)) },
                                    shape = CircleShape,
                                    color = if (selected) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else tokens.cardBorder,
                                    ),
                                ) {
                                    Text(
                                        text = cat.label(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Habit Glyph card (4-col grid)
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Habit Glyph", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${draft.iconKey.lowercase().replaceFirstChar { it.uppercase() }} selected",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            HabitGlyph.entries.chunked(4).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row.forEach { glyph ->
                                        val selected = draft.iconKey == glyph.name
                                        Surface(
                                            onClick = { onEvent(HabitEditorEvent.GlyphChanged(glyph)) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .semantics { contentDescription = glyph.name.lowercase() },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) tokens.deepTeal else tokens.pillSurface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else tokens.cardBorder,
                                            ),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    painter = painterResource(glyph.iconRes()),
                                                    contentDescription = null,
                                                    tint = if (selected) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(21.dp),
                                                )
                                            }
                                        }
                                    }
                                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }

                    // Accent swatches card
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.editor_accent_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AccentTone.entries.forEach { tone ->
                                    val selected = draft.accentColor == tone.argb
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .then(
                                                if (selected) Modifier.border(2.5.dp, Color.White, CircleShape)
                                                else Modifier,
                                            )
                                            .padding(4.dp)
                                            .clip(CircleShape)
                                            .background(Color(tone.argb))
                                            .clickable(role = Role.RadioButton) { onEvent(HabitEditorEvent.AccentChanged(tone)) }
                                            .semantics { contentDescription = tone.name.lowercase() },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                painter = painterResource(PulseIcons.Check),
                                                contentDescription = null,
                                                tint = Color(0xFF06251F),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Cadence & Target card
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Cadence & Target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Scheduled Interval",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            val cadenceIndex = when (draft.frequency) {
                                Frequency.Daily -> 0
                                is Frequency.TimesPerWeek -> 1
                                is Frequency.SpecificDays -> 2
                            }
                            Surface(
                                shape = CircleShape,
                                color = tokens.recessedSurface,
                                border = BorderStroke(1.dp, tokens.cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(4.dp)) {
                                    listOf("Daily", "Weekly Target", "Specific Days").forEachIndexed { idx, label ->
                                        val selected = cadenceIndex == idx
                                        Surface(
                                            onClick = {
                                                val next = when (idx) {
                                                    0 -> Frequency.Daily
                                                    1 -> Frequency.TimesPerWeek(3)
                                                    else -> Frequency.SpecificDays(
                                                        setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                                                    )
                                                }
                                                onEvent(HabitEditorEvent.FrequencyChanged(next))
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = CircleShape,
                                            color = if (selected) tokens.deepTeal else Color.Transparent,
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            when (val freq = draft.frequency) {
                                Frequency.Daily -> Unit
                                is Frequency.TimesPerWeek -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Days per week", style = MaterialTheme.typography.bodyMedium)
                                        StepperPill(
                                            label = "${freq.times} days",
                                            canDec = freq.times > 1,
                                            canInc = freq.times < 7,
                                            onDec = { onEvent(HabitEditorEvent.FrequencyChanged(Frequency.TimesPerWeek(freq.times - 1))) },
                                            onInc = { onEvent(HabitEditorEvent.FrequencyChanged(Frequency.TimesPerWeek(freq.times + 1))) },
                                        )
                                    }
                                }
                                is Frequency.SpecificDays -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        DayOfWeek.entries.forEach { day ->
                                            val selected = day in freq.days
                                            val letter = day.getDisplayName(TextStyle.NARROW, Locale.getDefault())
                                            Surface(
                                                onClick = {
                                                    val updated = if (selected) freq.days - day else freq.days + day
                                                    onEvent(HabitEditorEvent.FrequencyChanged(Frequency.SpecificDays(updated)))
                                                },
                                                modifier = Modifier.size(40.dp),
                                                shape = CircleShape,
                                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.pillSurface,
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                ) {
                                                    Text(
                                                        text = letter,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                    Text(
                                                        text = if (selected) "✓" else "off",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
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

                            // Goal target stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text("Target Session Goal", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Daily duration or quantity",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StepperPill(
                                    label = if (draft.goal.unit.isNotBlank()) "${draft.goal.target} ${draft.goal.unit}" else "${draft.goal.target}",
                                    canDec = draft.goal.target > 1,
                                    canInc = true,
                                    onDec = { onEvent(HabitEditorEvent.GoalTargetChanged(draft.goal.target - 1)) },
                                    onInc = { onEvent(HabitEditorEvent.GoalTargetChanged(draft.goal.target + 1)) },
                                )
                            }

                            OutlinedTextField(
                                value = draft.goal.unit,
                                onValueChange = { onEvent(HabitEditorEvent.GoalUnitChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(stringResource(R.string.editor_unit_label)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("mins", "glasses", "pages", "").forEach { preset ->
                                    val selected = draft.goal.unit == preset
                                    Surface(
                                        onClick = { onEvent(HabitEditorEvent.GoalUnitChanged(preset)) },
                                        shape = CircleShape,
                                        color = if (selected) tokens.deepTeal else tokens.pillSurface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else tokens.cardBorder,
                                        ),
                                    ) {
                                        Text(
                                            text = preset.ifEmpty { stringResource(R.string.editor_unit_none) },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reminders & Widget card (honest naming)
                    PulseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Reminders & Widget", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                PulseBadge(text = "Local + Glance", containerColor = tokens.sky.copy(alpha = 0.14f), contentColor = tokens.sky)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PulseIconBadge(iconRes = PulseIcons.Notifications, tint = tokens.mint, size = 38.dp, iconSize = 18.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Daily Reminder", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Inexact AlarmManager schedule",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                val reminderMin = draft.reminderMinuteOfDay
                                if (reminderMin != null) {
                                    Surface(
                                        onClick = { showTimePicker = true },
                                        shape = RoundedCornerShape(10.dp),
                                        color = tokens.pillSurface,
                                        border = BorderStroke(1.dp, tokens.cardBorder),
                                    ) {
                                        Text(
                                            text = "%02d:%02d".format(reminderMin / 60, reminderMin % 60),
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                Switch(
                                    checked = draft.reminderMinuteOfDay != null,
                                    onCheckedChange = { enabled ->
                                        if (enabled) {
                                            if (onRequestReminderPermission()) showTimePicker = true
                                        } else {
                                            onEvent(HabitEditorEvent.ReminderChanged(null))
                                        }
                                    },
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PulseIconBadge(iconRes = PulseIcons.Widgets, tint = tokens.amber, size = 38.dp, iconSize = 18.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Glance Home Widget", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Pin to 2×2 and 4×2 quick-toggles",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = draft.showOnWidget,
                                    onCheckedChange = { onEvent(HabitEditorEvent.ShowOnWidgetChanged(it)) },
                                )
                            }
                        }
                    }

                    // Lifecycle card (edit mode only)
                    if (state.isEditMode) {
                        PulseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    stringResource(R.string.editor_lifecycle_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { showArchiveDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, tokens.cardBorder),
                                    ) {
                                        Text(stringResource(R.string.editor_archive), maxLines = 1)
                                    }
                                    Button(
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tokens.dangerContainer,
                                            contentColor = tokens.onDangerContainer,
                                        ),
                                    ) {
                                        Text("Delete Habit", maxLines = 1)
                                    }
                                }
                                Text(
                                    "Archived habits preserve all past check-ins without appearing in Today's feed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Primary bottom save button
                    Button(
                        onClick = { onEvent(HabitEditorEvent.Save) },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            painter = painterResource(PulseIcons.Save),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = if (isEdit) "Save Changes" else "Save Habit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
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
                                    onEvent(HabitEditorEvent.ReminderChanged(timePickerState.hour * 60 + timePickerState.minute))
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
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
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

@Composable
private fun StepperPill(
    label: String,
    canDec: Boolean,
    canInc: Boolean,
    onDec: () -> Unit,
    onInc: () -> Unit,
) {
    val tokens = PulseTheme.tokens
    Surface(
        shape = CircleShape,
        color = tokens.pillSurface,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            IconButton(onClick = onDec, enabled = canDec, modifier = Modifier.size(34.dp)) {
                Icon(painterResource(PulseIcons.Remove), contentDescription = "Decrease", modifier = Modifier.size(16.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            IconButton(onClick = onInc, enabled = canInc, modifier = Modifier.size(34.dp)) {
                Icon(painterResource(PulseIcons.Add), contentDescription = "Increase", modifier = Modifier.size(16.dp))
            }
        }
    }
}
