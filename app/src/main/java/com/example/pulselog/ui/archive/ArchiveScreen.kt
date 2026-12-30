package com.example.pulselog.ui.archive

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.pulselog.R
import com.example.pulselog.core.model.habit.ArchivedHabit
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.PulseCard
import com.example.pulselog.core.ui.component.PulseIconBadge
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseTheme
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.Instant
import kotlin.math.roundToInt

@Serializable
data object ArchiveRoute

fun NavController.navigateToArchive() {
    navigate(ArchiveRoute)
}

fun NavGraphBuilder.archiveScreen(onBack: () -> Unit) {
    composable<ArchiveRoute> {
        ArchiveScreenRoot(onBack = onBack)
    }
}

@Composable
private fun ArchiveScreenRoot(
    onBack: () -> Unit,
    viewModel: ArchiveViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingExportHabitId by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let { out ->
                viewModel.exportCsv(out, pendingExportHabitId)
            }
        }
        pendingExportHabitId = null
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ArchiveEffect.Message -> snackbar.showSnackbar(effect.text)
            }
        }
    }

    ArchiveScreen(
        state = state,
        snackbarHostState = snackbar,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        onExportSingle = { id, title ->
            pendingExportHabitId = id
            val safe = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "habit" }
            exportLauncher.launch("pulselog_${safe}.csv")
        },
        onExportAll = {
            pendingExportHabitId = null
            exportLauncher.launch("pulselog_archived_all.csv")
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchiveScreen(
    state: ArchiveUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEvent: (ArchiveEvent) -> Unit,
    onExportSingle: (String, String) -> Unit,
    onExportAll: () -> Unit,
) {
    val tokens = PulseTheme.tokens
    var habitToDelete by remember { mutableStateOf<ArchivedHabit?>(null) }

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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(PulseIcons.ArrowBack), contentDescription = stringResource(R.string.back_cd))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.archive_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            PulseBadge(
                                text = "Dormant",
                                containerColor = tokens.deepTeal,
                                contentColor = tokens.mint,
                            )
                        }
                        Text(
                            text = "Preserved locally in Room SQLite",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state) {
                ArchiveUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ArchiveUiState.Error -> Text(
                    stringResource(R.string.archive_error),
                    modifier = Modifier.align(Alignment.Center),
                )
                is ArchiveUiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Dormant State banner matching Image 3
                        item {
                            PulseCard(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        PulseIconBadge(
                                            iconRes = PulseIcons.Archive,
                                            tint = tokens.mint,
                                            containerColor = tokens.deepTeal,
                                            circle = false,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                "Dormant State • Zero Data Loss",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                "Archived habits keep all past check-ins and streaks stored locally without cluttering Today or scheduling reminders.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PulseBadge(
                                            text = "${state.totalArchived} Archived",
                                            containerColor = tokens.pillSurface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            leadingIconRes = PulseIcons.Archive,
                                        )
                                        PulseBadge(
                                            text = "${state.totalCheckIns} Check-ins",
                                            containerColor = tokens.pillSurface,
                                            contentColor = tokens.sky,
                                            leadingIconRes = PulseIcons.Check,
                                        )
                                    }
                                }
                            }
                        }

                        // Search bar
                        item {
                            OutlinedTextField(
                                value = state.query,
                                onValueChange = { onEvent(ArchiveEvent.QueryChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = CircleShape,
                                placeholder = { Text(stringResource(R.string.archive_search_hint)) },
                                leadingIcon = { Icon(painterResource(PulseIcons.Search), contentDescription = null) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    unfocusedBorderColor = tokens.cardBorder,
                                ),
                            )
                        }

                        // Category pills
                        if (state.categories.size > 1) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        val sel = state.selectedCategory == null
                                        Surface(
                                            onClick = { onEvent(ArchiveEvent.CategorySelected(null)) },
                                            shape = CircleShape,
                                            color = if (sel) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else tokens.cardBorder,
                                            ),
                                        ) {
                                            Text(
                                                "All (${state.totalArchived})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                    items(state.categories) { cat ->
                                        val sel = state.selectedCategory == cat
                                        Surface(
                                            onClick = { onEvent(ArchiveEvent.CategorySelected(cat)) },
                                            shape = CircleShape,
                                            color = if (sel) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else tokens.cardBorder,
                                            ),
                                        ) {
                                            Text(
                                                cat.label(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (state.items.isEmpty()) {
                            item {
                                PulseCard(Modifier.fillMaxWidth()) {
                                    Text(
                                        stringResource(R.string.archive_empty),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(24.dp),
                                    )
                                }
                            }
                        } else {
                            items(state.items, key = { it.habit.id }) { item ->
                                ArchivedHabitCard(
                                    item = item,
                                    onRestore = { onEvent(ArchiveEvent.Restore(item.habit.id)) },
                                    onDelete = { habitToDelete = item },
                                    onOpenLogs = { onEvent(ArchiveEvent.OpenLogs(item.habit.id, item.habit.title)) },
                                    onExportCsv = { onExportSingle(item.habit.id, item.habit.title) },
                                )
                            }
                        }

                        // Archive Maintenance card matching Image 3
                        item {
                            PulseCard(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        "Archive Maintenance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        "Local-first data governance & SQLite compaction",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        onClick = onExportAll,
                                        shape = RoundedCornerShape(12.dp),
                                        color = tokens.recessedSurface,
                                        border = BorderStroke(1.dp, tokens.cardBorder),
                                    ) {
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(painterResource(PulseIcons.Download), contentDescription = null, modifier = Modifier.size(18.dp))
                                                Text("Export All (.csv)", style = MaterialTheme.typography.titleSmall)
                                            }
                                            Icon(painterResource(PulseIcons.ArrowForward), contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Surface(
                                        onClick = { onEvent(ArchiveEvent.CompactDb) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = tokens.recessedSurface,
                                        border = BorderStroke(1.dp, tokens.cardBorder),
                                    ) {
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(painterResource(PulseIcons.Refresh), contentDescription = null, modifier = Modifier.size(18.dp))
                                                Text(stringResource(R.string.archive_compact_db), style = MaterialTheme.typography.titleSmall)
                                            }
                                            Icon(painterResource(PulseIcons.ArrowForward), contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    state.logsSheetHabitTitle?.let { title ->
                        ModalBottomSheet(onDismissRequest = { onEvent(ArchiveEvent.CloseLogs) }) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                HorizontalDivider(color = tokens.cardBorder)
                                if (state.logs.isEmpty()) {
                                    Text(
                                        stringResource(R.string.archive_no_logs),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    state.logs.take(60).forEach { log ->
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(log.date.toString(), style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                if (log.completed) "Done (${log.progress})" else "${log.progress}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (log.completed) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    habitToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text(stringResource(R.string.archive_delete_title)) },
            text = { Text(stringResource(R.string.archive_delete_body, item.habit.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(ArchiveEvent.Delete(item.habit.id))
                        habitToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.delete_action)) }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) { Text(stringResource(R.string.cancel_action)) }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArchivedHabitCard(
    item: ArchivedHabit,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    onOpenLogs: () -> Unit,
    onExportCsv: () -> Unit,
) {
    val tokens = PulseTheme.tokens
    val habit = item.habit
    val accent = Color(habit.accentColor)
    val daysAgo = habit.archivedAt?.let { Duration.between(it, Instant.now()).toDays().coerceAtLeast(0) } ?: 0

    PulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PulseIconBadge(
                    iconRes = glyphOf(habit.iconKey).iconRes(),
                    tint = accent,
                    circle = false,
                    size = 44.dp,
                )
                Column(Modifier.weight(1f)) {
                    Text(habit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${habit.category.label()} • Archived ${daysAgo}d ago",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Peak Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.longestStreak} Days", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = tokens.amber)
                }
                Column {
                    Text("Total Logged", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.totalSessions} sessions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Consistency", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${(item.consistency * 100).roundToInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
            }

            // Historical Trace (Last 60 Days)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "Historical Trace (Last 60 Days)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${(item.consistency * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    item.traceWindow.dates().toList().forEach { d ->
                        Box(
                            Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (d in item.traceDone) accent else tokens.recessedSurface),
                        )
                    }
                }
            }

            habit.archiveNote?.takeIf { it.isNotBlank() }?.let { note ->
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRestore,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(stringResource(R.string.archive_restore), fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.delete_action), maxLines = 1)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(R.string.archive_logs),
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.sky,
                    modifier = Modifier.clickable(onClick = onOpenLogs),
                )
                Text(
                    text = stringResource(R.string.archive_export_csv),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onExportCsv),
                )
            }
        }
    }
}
