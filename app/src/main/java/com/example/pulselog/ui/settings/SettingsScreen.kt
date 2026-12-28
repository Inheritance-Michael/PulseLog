package com.example.pulselog.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.pulselog.BuildConfig
import com.example.pulselog.R
import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.model.backup.ExportFormat
import com.example.pulselog.core.model.perferences.HapticStrength
import com.example.pulselog.core.model.perferences.ThemeMode
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.PulseCard
import com.example.pulselog.core.ui.component.PulseIconBadge
import com.example.pulselog.core.ui.theme.PulseTheme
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

    val snapshotCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) context.contentResolver.openOutputStream(uri)?.let(viewModel::writeSnapshot)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) context.contentResolver.openInputStream(uri)?.let(viewModel::restoreFrom)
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
        if (uri != null) context.contentResolver.openOutputStream(uri)?.let { viewModel.exportData(ExportFormat.JSON, it) }
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.CSV.mime),
    ) { uri ->
        if (uri != null) context.contentResolver.openOutputStream(uri)?.let { viewModel.exportData(ExportFormat.CSV, it) }
    }
    val exportMdLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.MARKDOWN.mime),
    ) { uri ->
        if (uri != null) context.contentResolver.openOutputStream(uri)?.let { viewModel.exportData(ExportFormat.MARKDOWN, it) }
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
            when (format) {
                ExportFormat.JSON -> exportJsonLauncher.launch("pulselog_export.json")
                ExportFormat.CSV -> exportCsvLauncher.launch("pulselog_export.csv")
                ExportFormat.MARKDOWN -> exportMdLauncher.launch("pulselog_journal.md")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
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
    val tokens = PulseTheme.tokens
    var showWipeDialog by remember { mutableStateOf(false) }
    var showSnapshotTimePicker by remember { mutableStateOf(false) }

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
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Local-First Persistence • Room Schema v1",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(
                        painterResource(PulseIcons.Shield),
                        contentDescription = null,
                        tint = tokens.mint,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (state) {
            SettingsUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            is SettingsUiState.Ready -> {
                val prefs = state.preferences
                val stats = state.storage
                val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.getDefault()) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Zero-Network Guarantee card (honest — no SQLCipher claim)
                    item {
                        PulseCard(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                PulseIconBadge(
                                    iconRes = PulseIcons.Shield,
                                    tint = tokens.mint,
                                    containerColor = tokens.deepTeal,
                                    size = 44.dp,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        stringResource(R.string.settings_zero_network_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    PulseBadge(
                                        text = "Manifest Verified",
                                        containerColor = tokens.deepTeal,
                                        contentColor = tokens.mint,
                                    )
                                    Text(
                                        stringResource(R.string.settings_zero_network_body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PulseBadge(text = "No INTERNET perm", containerColor = tokens.pillSurface)
                                        PulseBadge(text = "allowBackup=false", containerColor = tokens.pillSurface)
                                    }
                                }
                            }
                        }
                    }

                    // Database & Snapshots section
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "DATABASE & SNAPSHOTS",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text("Room Schema v1", style = MaterialTheme.typography.labelSmall, color = tokens.mint)
                        }
                    }
                    item {
                        PulseCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val kb = stats.sizeByte / 1024.0
                                    val sizeText = if (kb >= 1024) "%.1f MB".format(kb / 1024.0) else "%.1f KB".format(kb)
                                    MiniStatBox("Storage", sizeText, tokens.mint, Modifier.weight(1f))
                                    MiniStatBox("Check-ins", stats.checkIns.toString(), tokens.amber, Modifier.weight(1f))
                                    MiniStatBox("Micro-Logs", stats.journalEntries.toString(), tokens.sky, Modifier.weight(1f))
                                }

                                Button(
                                    onClick = onCreateSnapshot,
                                    enabled = !state.isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(painterResource(PulseIcons.Save), contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("  Create Local Snapshot (.sqlite)", fontWeight = FontWeight.Bold)
                                }

                                val lastSnap = prefs.lastSnapshotAt?.atZone(ZoneId.systemDefault())?.format(dateFmt)
                                    ?: stringResource(R.string.settings_snapshot_never)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Last snapshot", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(lastSnap, style = MaterialTheme.typography.labelMedium, color = tokens.mint)
                                }

                                Surface(
                                    onClick = onRestoreSnapshot,
                                    enabled = !state.isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    color = tokens.pillSurface,
                                    border = BorderStroke(1.dp, tokens.cardBorder),
                                ) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(painterResource(PulseIcons.Refresh), contentDescription = null, modifier = Modifier.size(18.dp))
                                            Text(stringResource(R.string.settings_restore_snapshot), style = MaterialTheme.typography.titleSmall)
                                        }
                                        PulseBadge(text = "Safe Verify", containerColor = tokens.recessedSurface)
                                    }
                                }

                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(R.string.settings_auto_snapshot), style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Daily at %02d:%02d".format(prefs.autoSnapshotMinuteOfDay / 60, prefs.autoSnapshotMinuteOfDay % 60),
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
                                            if (enabled && prefs.backupFolderUri == null) onPickBackupFolder()
                                            else onEvent(
                                                SettingsEvent.AutoSnapshotChanged(
                                                    enabled = enabled,
                                                    minuteOfDay = prefs.autoSnapshotMinuteOfDay,
                                                    folderUri = prefs.backupFolderUri,
                                                ),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Exports rows matching Image 8
                    item {
                        PulseCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.settings_exports_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                ExportRow("Full JSON Backup", ".json", "All habits, logs, and reflections", tokens.mint) {
                                    onExport(ExportFormat.JSON)
                                }
                                ExportRow("Tabular Habit Matrix", ".csv", "Spreadsheet-ready streaks & logs", tokens.sky) {
                                    onExport(ExportFormat.CSV)
                                }
                                ExportRow("Markdown Journal Pack", ".md", "Formatted for Obsidian & Logseq", tokens.amber) {
                                    onExport(ExportFormat.MARKDOWN)
                                }
                            }
                        }
                    }

                    // System Intelligence (:core:ai) — REAL status!
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "SYSTEM INTELLIGENCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            PulseBadge(text = "Offline NPU", containerColor = tokens.sky.copy(alpha = 0.14f), contentColor = tokens.sky)
                        }
                    }
                    item {
                        val statusLabel = when (state.aiStatus) {
                            OnDeviceAiStatus.AVAILABLE -> "Available (Gemini Nano)"
                            OnDeviceAiStatus.DOWNLOADABLE -> "Model downloadable"
                            OnDeviceAiStatus.DOWNLOADING -> "Model downloading"
                            OnDeviceAiStatus.UNAVAILABLE -> "Using rule-based fallback"
                        }
                        val statusColor = if (state.aiStatus == OnDeviceAiStatus.AVAILABLE) tokens.mint else tokens.amber
                        PulseCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    PulseIconBadge(iconRes = PulseIcons.Sparkles, tint = tokens.sky, size = 38.dp, iconSize = 18.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text("Gemini Nano / AICore", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "On-device weekly reflection synthesis",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = prefs.aiReflectionsEnabled,
                                        onCheckedChange = { onEvent(SettingsEvent.AiReflectionsChanged(it)) },
                                    )
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = tokens.recessedSurface,
                                    border = BorderStroke(1.dp, tokens.cardBorder),
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Hardware Status:", style = MaterialTheme.typography.labelMedium)
                                            Text(statusLabel, style = MaterialTheme.typography.labelMedium, color = statusColor)
                                        }
                                        Text(
                                            "Deterministic heuristic fallback in :core:ai guarantees weekly summaries work on every device.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Appearance & Touch
                    item {
                        Text(
                            "APPEARANCE & TOUCH",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    item {
                        PulseCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(R.string.settings_theme_label), style = MaterialTheme.typography.labelLarge)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ThemeMode.entries.forEach { mode ->
                                            val sel = prefs.theme == mode
                                            Surface(
                                                onClick = { onEvent(SettingsEvent.ThemeChanged(mode)) },
                                                modifier = Modifier.weight(1f),
                                                shape = CircleShape,
                                                color = if (sel) tokens.deepTeal else tokens.recessedSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else tokens.cardBorder,
                                                ),
                                            ) {
                                                Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                                    Text(
                                                        mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(R.string.settings_haptics_label), style = MaterialTheme.typography.labelLarge)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HapticStrength.entries.forEach { strength ->
                                            val sel = prefs.haptics == strength
                                            Surface(
                                                onClick = { onEvent(SettingsEvent.HapticsChanged(strength)) },
                                                modifier = Modifier.weight(1f),
                                                shape = CircleShape,
                                                color = if (sel) tokens.deepTeal else tokens.recessedSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else tokens.cardBorder,
                                                ),
                                            ) {
                                                Box(Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                                    Text(
                                                        strength.name.lowercase().replaceFirstChar { it.uppercase() },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text(stringResource(R.string.settings_first_day_label), style = MaterialTheme.typography.labelLarge)
                                        Text("Affects week strip & heatmaps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY).forEach { day ->
                                            val sel = prefs.firstDayOfWeek == day
                                            Surface(
                                                onClick = { onEvent(SettingsEvent.FirstDayChanged(day)) },
                                                shape = CircleShape,
                                                color = if (sel) tokens.deepTeal else tokens.recessedSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else tokens.cardBorder,
                                                ),
                                            ) {
                                                Text(
                                                    day.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (sel) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Maintenance & Destructive (NO fake cache button!)
                    item {
                        Text(
                            "MAINTENANCE & DESTRUCTIVE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    item {
                        PulseCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Removes every habit, log, reflection, and preference stored on this device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { showWipeDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tokens.dangerContainer,
                                        contentColor = tokens.onDangerContainer,
                                    ),
                                    enabled = !state.isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(painterResource(PulseIcons.Delete), contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("  Wipe All Local Data", fontWeight = FontWeight.Bold)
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
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                "PulseLog v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Open-Source Showcase • Apache-2.0 License",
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
                                    onEvent(
                                        SettingsEvent.AutoSnapshotChanged(
                                            enabled = prefs.autoSnapshotEnabled,
                                            minuteOfDay = timePickerState.hour * 60 + timePickerState.minute,
                                            folderUri = prefs.backupFolderUri,
                                        ),
                                    )
                                    showSnapshotTimePicker = false
                                },
                            ) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showSnapshotTimePicker = false }) { Text(stringResource(R.string.cancel_action)) }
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
                TextButton(onClick = { showWipeDialog = false }) { Text(stringResource(R.string.cancel_action)) }
            },
        )
    }
}

@Composable
private fun MiniStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val tokens = PulseTheme.tokens
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tokens.recessedSurface,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}

@Composable
private fun ExportRow(
    title: String,
    ext: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val tokens = PulseTheme.tokens
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = tokens.recessedSurface,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PulseIconBadge(iconRes = PulseIcons.Download, tint = accent, size = 36.dp, iconSize = 17.dp, circle = false)
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(ext, style = MaterialTheme.typography.labelSmall, color = accent)
                }
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(painterResource(PulseIcons.Share), contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
