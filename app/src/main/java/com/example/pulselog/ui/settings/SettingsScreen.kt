package com.example.pulselog.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.pulselog.BuildConfig
import com.example.pulselog.R
import com.example.pulselog.core.model.backup.ExportFormat
import com.example.pulselog.core.model.perferences.HapticStrength
import com.example.pulselog.core.model.perferences.ThemeMode
import com.example.pulselog.core.ui.PulseIcons
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.system.exitProcess

@Serializable
data object SettingsRoute

fun NavController.navigateToSettings() {
    navigate(SettingsRoute)
}

fun NavGraphBuilder.settingsScreen(onBack: () -> Unit) {
    composable<SettingsRoute> {
        SettingsScreenRoot(onBack = onBack)
    }
}

@Composable
private fun SettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingExportFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val snapshotCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let(viewModel::writeSnapshot)
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.let(viewModel::restoreFrom)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            val ready = state as? SettingsUiState.Ready
            viewModel.onEvent(
                SettingsEvent.AutoSnapshotChanged(
                    enabled = true,
                    minuteOfDay = ready?.preferences?.autoSnapshotMinuteOfDay ?: (3 * 60),
                    folderUri = uri.toString(),
                ),
            )
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.JSON.mime),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let { out ->
                viewModel.exportData(ExportFormat.JSON, out)
            }
        }
        pendingExportFormat = null
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.CSV.mime),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let { out ->
                viewModel.exportData(ExportFormat.CSV, out)
            }
        }
        pendingExportFormat = null
    }
    val exportMdLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.MARKDOWN.mime),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let { out ->
                viewModel.exportData(ExportFormat.MARKDOWN, out)
            }
        }
        pendingExportFormat = null
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.Message -> snackbar.showSnackbar(effect.text)
                SettingsEffect.RestartApp -> {
                    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    if (launch != null) {
                        context.startActivity(launch)
                        exitProcess(0)
                    }
                }
            }
        }
    }

    SettingsScreen(
        state = state,
        snackbarHostState = snackbar,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        onCreateSnapshot = { snapshotCreateLauncher.launch("pulselog_snapshot.sqlite") },
        onRestoreSnapshot = { restoreLauncher.launch(arrayOf("*/*")) },
        onPickBackupFolder = { folderPickerLauncher.launch(null) },
        onExport = { format ->
            pendingExportFormat = format
            when (format) {
                ExportFormat.JSON -> exportJsonLauncher.launch("pulselog_export.json")
                ExportFormat.CSV -> exportCsvLauncher.launch("pulselog_export.csv")
                ExportFormat.MARKDOWN -> exportMdLauncher.launch("pulselog_journal.md")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SettingsScreen(
    state: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEvent: (SettingsEvent) -> Unit,
    onCreateSnapshot: () -> Unit,
    onRestoreSnapshot: () -> Unit,
    onPickBackupFolder: () -> Unit,
    onExport: (ExportFormat) -> Unit,
) {
    var showWipeDialog by remember { mutableStateOf(false) }
    var showSnapshotTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(PulseIcons.ArrowBack), contentDescription = stringResource(R.string.back_cd))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (state) {
            SettingsUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            is SettingsUiState.Ready -> {
                val prefs = state.preferences
                val stats = state.storage
                val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.getDefault()) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Zero-network guarantee
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    painterResource(PulseIcons.Shield),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        stringResource(R.string.settings_zero_network_title),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        stringResource(R.string.settings_zero_network_body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // Storage stats
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(stringResource(R.string.settings_storage_title), style = MaterialTheme.typography.titleMedium)
                                val kb = (stats.sizeByte / 1024.0)
                                Text(
                                    stringResource(
                                        R.string.settings_storage_summary,
                                        "%.1f KB".format(kb),
                                        stats.checkIns,
                                        stats.journalEntries,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Snapshots
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(stringResource(R.string.settings_snapshots_title), style = MaterialTheme.typography.titleMedium)
                                val lastSnap = prefs.lastSnapshotAt?.atZone(ZoneId.systemDefault())?.format(dateFmt)
                                    ?: stringResource(R.string.settings_snapshot_never)
                                Text(
                                    stringResource(R.string.settings_last_snapshot, lastSnap),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = onCreateSnapshot,
                                    enabled = !state.isBusy,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.settings_create_snapshot))
                                }
                                OutlinedButton(
                                    onClick = onRestoreSnapshot,
                                    enabled = !state.isBusy,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.settings_restore_snapshot))
                                }
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(R.string.settings_auto_snapshot), style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "%02d:%02d".format(prefs.autoSnapshotMinuteOfDay / 60, prefs.autoSnapshotMinuteOfDay % 60),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (prefs.autoSnapshotEnabled) {
                                        TextButton(onClick = { showSnapshotTimePicker = true }) {
                                            Text(stringResource(R.string.settings_change_time))
                                        }
                                    }
                                    Switch(
                                        checked = prefs.autoSnapshotEnabled,
                                        onCheckedChange = { enabled ->
                                            if (enabled && prefs.backupFolderUri == null) {
                                                onPickBackupFolder()
                                            } else {
                                                onEvent(
                                                    SettingsEvent.AutoSnapshotChanged(
                                                        enabled = enabled,
                                                        minuteOfDay = prefs.autoSnapshotMinuteOfDay,
                                                        folderUri = prefs.backupFolderUri,
                                                    ),
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Exports
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.settings_exports_title), style = MaterialTheme.typography.titleMedium)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ExportFormat.entries.forEach { format ->
                                        OutlinedButton(
                                            onClick = { onExport(format) },
                                            enabled = !state.isBusy,
                                        ) {
                                            Text(format.name)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // System intelligence
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.settings_ai_title), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        stringResource(R.string.settings_ai_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = prefs.aiReflectionsEnabled,
                                    onCheckedChange = { onEvent(SettingsEvent.AiReflectionsChanged(it)) },
                                )
                            }
                        }
                    }

                    // Appearance
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(stringResource(R.string.settings_appearance_title), style = MaterialTheme.typography.titleMedium)

                                Text(stringResource(R.string.settings_theme_label), style = MaterialTheme.typography.labelLarge)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ThemeMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = prefs.theme == mode,
                                            onClick = { onEvent(SettingsEvent.ThemeChanged(mode)) },
                                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                        )
                                    }
                                }

                                Text(stringResource(R.string.settings_haptics_label), style = MaterialTheme.typography.labelLarge)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HapticStrength.entries.forEach { strength ->
                                        FilterChip(
                                            selected = prefs.haptics == strength,
                                            onClick = { onEvent(SettingsEvent.HapticsChanged(strength)) },
                                            label = { Text(strength.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                        )
                                    }
                                }

                                Text(stringResource(R.string.settings_first_day_label), style = MaterialTheme.typography.labelLarge)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY, DayOfWeek.SATURDAY).forEach { day ->
                                        FilterChip(
                                            selected = prefs.firstDayOfWeek == day,
                                            onClick = { onEvent(SettingsEvent.FirstDayChanged(day)) },
                                            label = { Text(day.getDisplayName(TextStyle.FULL, Locale.getDefault())) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Maintenance
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.settings_maintenance_title), style = MaterialTheme.typography.titleMedium)
                                Button(
                                    onClick = { showWipeDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError,
                                    ),
                                    enabled = !state.isBusy,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.settings_wipe_all))
                                }
                            }
                        }
                    }

                    // Footer
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "PulseLog v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(R.string.settings_license),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (showSnapshotTimePicker) {
                    val timePickerState = rememberTimePickerState(
                        initialHour = prefs.autoSnapshotMinuteOfDay / 60,
                        initialMinute = prefs.autoSnapshotMinuteOfDay % 60,
                    )
                    AlertDialog(
                        onDismissRequest = { showSnapshotTimePicker = false },
                        title = { Text(stringResource(R.string.settings_auto_snapshot)) },
                        text = { TimePicker(state = timePickerState) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val min = timePickerState.hour * 60 + timePickerState.minute
                                    onEvent(
                                        SettingsEvent.AutoSnapshotChanged(
                                            enabled = prefs.autoSnapshotEnabled,
                                            minuteOfDay = min,
                                            folderUri = prefs.backupFolderUri,
                                        ),
                                    )
                                    showSnapshotTimePicker = false
                                },
                            ) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showSnapshotTimePicker = false }) {
                                Text(stringResource(R.string.cancel_action))
                            }
                        },
                    )
                }
            }
        }
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text(stringResource(R.string.settings_wipe_confirm_title)) },
            text = { Text(stringResource(R.string.settings_wipe_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeDialog = false
                        onEvent(SettingsEvent.WipeAll)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.settings_wipe_all)) }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text(stringResource(R.string.cancel_action))
                }
            },
        )
    }
}
