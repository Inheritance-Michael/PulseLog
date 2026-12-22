package com.example.pulselog.ui.archive

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.pulselog.R
import com.example.pulselog.core.model.habit.ArchivedHabit
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ArchiveScreen(
    state: ArchiveUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEvent: (ArchiveEvent) -> Unit,
    onExportSingle: (String, String) -> Unit,
    onExportAll: () -> Unit,
) {
    var habitToDelete by remember { mutableStateOf<ArchivedHabit?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.archive_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(PulseIcons.ArrowBack), contentDescription = stringResource(R.string.back_cd))
                    }
                },
            )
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
                        item {
                            Text(
                                stringResource(
                                    R.string.archive_summary,
                                    state.totalArchived,
                                    state.totalCheckIns,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = state.query,
                                onValueChange = { onEvent(ArchiveEvent.QueryChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text(stringResource(R.string.archive_search_hint)) },
                                leadingIcon = { Icon(painterResource(PulseIcons.Search), contentDescription = null) },
                            )
                        }
                        if (state.categories.size > 1) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = state.selectedCategory == null,
                                            onClick = { onEvent(ArchiveEvent.CategorySelected(null)) },
                                            label = { Text(stringResource(R.string.filter_all)) },
                                        )
                                    }
                                    items(state.categories) { cat ->
                                        FilterChip(
                                            selected = state.selectedCategory == cat,
                                            onClick = { onEvent(ArchiveEvent.CategorySelected(cat)) },
                                            label = { Text(cat.label()) },
                                        )
                                    }
                                }
                            }
                        }

                        if (state.items.isEmpty()) {
                            item {
                                Text(
                                    stringResource(R.string.archive_empty),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 32.dp),
                                )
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

                        item {
                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onExportAll,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(stringResource(R.string.archive_export_all))
                                }
                                OutlinedButton(
                                    onClick = { onEvent(ArchiveEvent.CompactDb) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(stringResource(R.string.archive_compact_db))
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
                                Text(title, style = MaterialTheme.typography.titleLarge)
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
                                                color = if (log.completed) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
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
    val habit = item.habit
    val daysAgo = habit.archivedAt?.let { Duration.between(it, Instant.now()).toDays().coerceAtLeast(0) } ?: 0

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(habit.accentColor).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(glyphOf(habit.iconKey).iconRes()), contentDescription = null)
                }
                Column(Modifier.weight(1f)) {
                    Text(habit.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${habit.category.label()} · archived ${daysAgo}d ago",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Peak ${item.longestStreak}d", style = MaterialTheme.typography.labelMedium)
                Text("${item.totalSessions} sessions", style = MaterialTheme.typography.labelMedium)
                Text("${(item.consistency * 100).roundToInt()}% consistency", style = MaterialTheme.typography.labelMedium)
            }

            // 60-day dot trace
            val dates = item.traceWindow.dates().toList()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                dates.forEach { d ->
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (d in item.traceDone) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                    )
                }
            }

            habit.archiveNote?.takeIf { it.isNotBlank() }?.let { note ->
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRestore) { Text(stringResource(R.string.archive_restore)) }
                TextButton(onClick = onOpenLogs) { Text(stringResource(R.string.archive_logs)) }
                TextButton(onClick = onExportCsv) { Text(stringResource(R.string.archive_export_csv)) }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.delete_action)) }
            }
        }
    }
}
