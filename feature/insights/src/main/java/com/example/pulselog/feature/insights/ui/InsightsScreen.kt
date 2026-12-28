package com.example.pulselog.feature.insights.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.HeatLevel
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.MoodCorrelation
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.PulseCard
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseTheme
import com.example.pulselog.feature.insights.R
import com.example.pulselog.feature.insights.state.GenerationState
import com.example.pulselog.feature.insights.state.InsightsEvent
import com.example.pulselog.feature.insights.state.InsightsUiState
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun InsightsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsScreen(
        uiState = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@Composable
internal fun InsightsScreen(
    uiState: InsightsUiState,
    onEvent: (InsightsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (uiState) {
            InsightsUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            InsightsUiState.Error -> Text(
                stringResource(R.string.insights_error),
                modifier = Modifier.align(Alignment.Center),
            )
            is InsightsUiState.Success -> InsightsContent(uiState, onEvent)
        }
    }
}

@Composable
private fun InsightsContent(
    state: InsightsUiState.Success,
    onEvent: (InsightsEvent) -> Unit,
) {
    val tokens = PulseTheme.tokens
    val context = LocalContext.current
    val overview = state.overview
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header with date range pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(PulseIcons.Sparkles),
                        contentDescription = null,
                        tint = tokens.mint,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        stringResource(R.string.insights_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                PulseBadge(
                    text = "${overview.window.from.format(dateFmt)} – ${overview.window.to.format(dateFmt)}",
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = tokens.cardBorder,
                    leadingIconRes = PulseIcons.Calendar,
                )
            }
        }

        // Range pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(InsightRange.entries) { range ->
                    val selected = state.selectedRange == range
                    Surface(
                        onClick = { onEvent(InsightsEvent.SelectRange(range)) },
                        shape = CircleShape,
                        color = if (selected) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else tokens.cardBorder,
                        ),
                    ) {
                        Text(
                            text = rangeLabel(range),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) tokens.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Weekly Synthesis card
        item {
            SynthesisCard(
                insight = state.latestInsight,
                aiStatus = state.aiStatus,
                generation = state.generation,
                onRegenerate = { onEvent(InsightsEvent.Regenerate) },
                onShare = { text ->
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, null))
                },
            )
        }

        // Consistency Matrix
        item {
            ConsistencyMatrixCard(cells = overview.consistency)
        }

        // 3 stat tiles
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = stringResource(R.string.insights_stat_streak),
                    value = "${overview.streak.current}d",
                    valueColor = tokens.amber,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.insights_stat_completion),
                    value = "${(overview.overallRate * 100).roundToInt()}%",
                    valueColor = tokens.mint,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.insights_stat_logs),
                    value = overview.totalLogs.toString(),
                    valueColor = tokens.sky,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Concentric Adherence Rings
        item {
            AdherenceCard(
                rangeLabel = rangeLabel(state.selectedRange),
                overallRate = overview.overallRate,
                adherence = overview.adherence,
            )
        }

        // Mood-to-habit correlation pill bars
        item {
            CorrelationCard(correlations = overview.correlations)
        }

        // Privacy card
        item {
            PulseCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(PulseIcons.Shield),
                        contentDescription = null,
                        tint = tokens.mint,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            stringResource(R.string.insights_privacy_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            stringResource(R.string.insights_privacy_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SynthesisCard(
    insight: WeeklyInsight?,
    aiStatus: OnDeviceAiStatus,
    generation: GenerationState,
    onRegenerate: () -> Unit,
    onShare: (String) -> Unit,
) {
    val tokens = PulseTheme.tokens
    val statusText = when (aiStatus) {
        OnDeviceAiStatus.AVAILABLE -> "Status: AVAILABLE (On-device Gemini Nano)"
        OnDeviceAiStatus.DOWNLOADABLE -> "Status: DOWNLOADABLE (Using local smart summary)"
        OnDeviceAiStatus.DOWNLOADING -> "Status: DOWNLOADING (Using local smart summary)"
        OnDeviceAiStatus.UNAVAILABLE -> "Status: Fallback active (Rule-based summary)"
    }
    val statusColor = if (aiStatus == OnDeviceAiStatus.AVAILABLE) tokens.mint else tokens.amber

    PulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val isAi = insight?.source == InsightSource.ON_DEVICE_AI || aiStatus == OnDeviceAiStatus.AVAILABLE
                PulseBadge(
                    text = if (isAi) "Gemini Nano (AICore)" else "Smart Summary",
                    containerColor = if (isAi) tokens.sky.copy(alpha = 0.16f) else tokens.deepTeal,
                    contentColor = if (isAi) tokens.sky else tokens.mint,
                    leadingIconRes = PulseIcons.Sparkles,
                )
                PulseBadge(
                    text = "100% Offline",
                    containerColor = tokens.deepTeal,
                    contentColor = tokens.mint,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusColor),
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = tokens.recessedSurface,
                border = BorderStroke(1.dp, tokens.cardBorder),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (insight != null) {
                        Text(insight.summaryText, style = MaterialTheme.typography.bodyLarge)
                        if (insight.keyTrends.isNotEmpty()) {
                            Text(
                                stringResource(R.string.insights_trends_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.sky,
                            )
                            insight.keyTrends.forEach { trend ->
                                Text("• $trend", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (insight.actionItems.isNotEmpty()) {
                            Text(
                                stringResource(R.string.insights_actions_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.mint,
                            )
                            insight.actionItems.forEach { action ->
                                Text("• $action", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        Text(
                            stringResource(R.string.insights_no_reflection),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            when (generation) {
                GenerationState.Generating -> CircularProgressIndicator(Modifier.size(22.dp))
                is GenerationState.NotEnoughData -> Text(
                    stringResource(R.string.insights_needs_data, generation.required, generation.daysLogged),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.amber,
                )
                GenerationState.Failed -> Text(
                    stringResource(R.string.insights_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                GenerationState.Idle -> Unit
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onRegenerate,
                    enabled = generation !is GenerationState.Generating,
                    modifier = Modifier.weight(1.4f),
                    shape = CircleShape,
                    color = tokens.pillSurface,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painterResource(PulseIcons.Refresh),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Regenerate Summary",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (insight != null) {
                    Button(
                        onClick = { onShare(insight.summaryText) },
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                    ) {
                        Icon(
                            painterResource(PulseIcons.Share),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Share", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    PulseCard(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = valueColor)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ConsistencyMatrixCard(cells: List<ConsistencyCell>) {
    val tokens = PulseTheme.tokens
    val activeDays = cells.count { it.completed > 0 }
    val cd = stringResource(R.string.insights_matrix_summary, activeDays, cells.size)

    val noneColor = tokens.recessedSurface
    val lowColor = tokens.amber.copy(alpha = 0.35f)
    val medColor = tokens.amber.copy(alpha = 0.72f)
    val highColor = tokens.mint.copy(alpha = 0.65f)
    val fullColor = tokens.mint

    PulseCard(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = cd },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text(
                        stringResource(R.string.insights_matrix_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "$activeDays active days in range",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        stringResource(R.string.insights_matrix_less),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf(noneColor, lowColor, medColor, fullColor).forEach { color ->
                        Box(
                            Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color),
                        )
                    }
                    Text(
                        stringResource(R.string.insights_matrix_more),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (cells.isNotEmpty()) {
                val columns = cells.chunked(7)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 1.dp),
                    ) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Box(Modifier.height(16.dp), contentAlignment = Alignment.Center) {
                                Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        Canvas(
                            modifier = Modifier
                                .width((columns.size * 20).dp)
                                .height((7 * 20).dp),
                        ) {
                            val px = 16.dp.toPx()
                            val gapPx = 4.dp.toPx()
                            val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            columns.forEachIndexed { colIdx, week ->
                                week.forEachIndexed { rowIdx, cell ->
                                    val c = when (cell.level) {
                                        HeatLevel.NONE -> noneColor
                                        HeatLevel.LOW -> lowColor
                                        HeatLevel.MEDIUM -> medColor
                                        HeatLevel.HIGH -> highColor
                                        HeatLevel.FULL -> fullColor
                                    }
                                    drawRoundRect(
                                        color = c,
                                        topLeft = Offset(colIdx * (px + gapPx), rowIdx * (px + gapPx)),
                                        size = Size(px, px),
                                        cornerRadius = radius,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdherenceCard(
    rangeLabel: String,
    overallRate: Float,
    adherence: List<HabitAdherence>,
) {
    val tokens = PulseTheme.tokens
    val ringPalette = listOf(tokens.mint, tokens.amber, tokens.sky)
    val trackBase = tokens.recessedSurface

    PulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        stringResource(R.string.insights_adherence_title, rangeLabel),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Compose Canvas adherence rings",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (adherence.isEmpty()) {
                Text(
                    stringResource(R.string.insights_no_habits),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val topRings = adherence.take(3)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(148.dp)) {
                        val strokePx = 10.dp.toPx()
                        val step = 15.dp.toPx()
                        topRings.forEachIndexed { idx, item ->
                            val inset = strokePx / 2f + idx * step
                            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                            val topLeft = Offset(inset, inset)
                            val ringColor = ringPalette.getOrElse(idx) { tokens.mint }
                            drawArc(
                                color = trackBase,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokePx, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * item.rate.coerceIn(0f, 1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokePx, cap = StrokeCap.Round),
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(overallRate * 100).roundToInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "OVERALL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    adherence.forEachIndexed { idx, item ->
                        val color = ringPalette.getOrElse(idx % ringPalette.size) { Color(item.habit.accentColor) }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = tokens.recessedSurface,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    item.habit.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "${(item.rate * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = color,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CorrelationCard(correlations: List<MoodCorrelation>) {
    val tokens = PulseTheme.tokens
    val barPalette = listOf(tokens.mint, tokens.peach, tokens.sky, tokens.amber)

    PulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(
                    stringResource(R.string.insights_correlation_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Completion rate vs average logged mood",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (correlations.isEmpty()) {
                Text(
                    stringResource(R.string.insights_correlation_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    correlations.forEachIndexed { idx, corr ->
                        val color = barPalette[idx % barPalette.size]
                        val moodLabel = MoodScore.fromValue(corr.averageMood.roundToInt()).label()
                        val pct = (corr.completionRate * 100).roundToInt()
                        val barHeight = (120f * corr.completionRate.coerceIn(0.28f, 1f)).dp
                        Column(
                            modifier = Modifier.width(68.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("$pct%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(tokens.recessedSurface),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(color),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(glyphOf(corr.habit.iconKey).iconRes()),
                                        contentDescription = null,
                                        tint = Color(0xFF0A1614),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                corr.habit.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            PulseBadge(
                                text = moodLabel,
                                containerColor = color.copy(alpha = 0.16f),
                                contentColor = color,
                            )
                        }
                    }
                }

                val strongest = correlations
                    .filter { (it.excellentLift ?: 0.0) > 1.0 }
                    .maxByOrNull { it.excellentLift ?: 0.0 }
                strongest?.let { s ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.recessedSurface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painter = painterResource(PulseIcons.Today),
                                contentDescription = null,
                                tint = tokens.mint,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(
                                    R.string.insights_correlation_lift,
                                    s.habit.title,
                                    s.excellentLift ?: 1.0,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rangeLabel(range: InsightRange): String = stringResource(
    when (range) {
        InsightRange.LAST_7_DAYS -> R.string.insights_range_7
        InsightRange.LAST_30_DAYS -> R.string.insights_range_30
        InsightRange.LAST_90_DAYS -> R.string.insights_range_90
        InsightRange.ALL_TIME -> R.string.insights_range_all
    },
)
