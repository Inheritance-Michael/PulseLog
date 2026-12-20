package com.example.pulselog.feature.insights.ui

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.HeatLevel
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.MoodCorrelation
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.PulseCompletionRing
import com.example.pulselog.core.ui.label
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
    Box(modifier.fillMaxSize()) {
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
    val context = LocalContext.current
    val overview = state.overview
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${overview.window.from.format(dateFmt)} – ${overview.window.to.format(dateFmt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Range tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(InsightRange.entries) { range ->
                    FilterChip(
                        selected = state.selectedRange == range,
                        onClick = { onEvent(InsightsEvent.SelectRange(range)) },
                        label = { Text(rangeLabel(range)) },
                    )
                }
            }
        }

        // Weekly Synthesis card
        item {
            SynthesisCard(
                insight = state.latestInsight,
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

        // Stat tiles
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = stringResource(R.string.insights_stat_streak),
                    value = "${overview.streak.current}d",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.insights_stat_completion),
                    value = "${(overview.overallRate * 100).roundToInt()}%",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.insights_stat_logs),
                    value = overview.totalLogs.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Consistency Matrix
        item {
            ConsistencyMatrixCard(cells = overview.consistency)
        }

        // Adherence concentric rings
        item {
            AdherenceCard(
                rangeLabel = rangeLabel(state.selectedRange),
                overallRate = overview.overallRate,
                adherence = overview.adherence,
            )
        }

        // Mood-to-habit correlation
        item {
            CorrelationCard(correlations = overview.correlations)
        }

        // Privacy card
        item {
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(PulseIcons.Shield),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            stringResource(R.string.insights_privacy_title),
                            style = MaterialTheme.typography.titleSmall,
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
    generation: GenerationState,
    onRegenerate: () -> Unit,
    onShare: (String) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.insights_synthesis_title), style = MaterialTheme.typography.titleMedium)

            if (insight != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sourceLabel = stringResource(
                        if (insight.source == InsightSource.ON_DEVICE_AI) R.string.insights_source_ai
                        else R.string.insights_source_fallback,
                    )
                    SuggestionChip(onClick = {}, label = { Text(sourceLabel) })
                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.insights_offline_badge)) })
                }
                Text(insight.summaryText, style = MaterialTheme.typography.bodyMedium)
                if (insight.keyTrends.isNotEmpty()) {
                    Text(stringResource(R.string.insights_trends_title), style = MaterialTheme.typography.labelLarge)
                    insight.keyTrends.forEach { trend ->
                        Text("• $trend", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (insight.actionItems.isNotEmpty()) {
                    Text(stringResource(R.string.insights_actions_title), style = MaterialTheme.typography.labelLarge)
                    insight.actionItems.forEach { action ->
                        Text("• $action", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Text(
                    stringResource(R.string.insights_no_reflection),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            when (generation) {
                GenerationState.Generating -> CircularProgressIndicator(Modifier.size(24.dp))
                is GenerationState.NotEnoughData -> Text(
                    stringResource(R.string.insights_needs_data, generation.required, generation.daysLogged),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                GenerationState.Failed -> Text(
                    stringResource(R.string.insights_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                GenerationState.Idle -> Unit
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRegenerate,
                    enabled = generation !is GenerationState.Generating,
                ) {
                    Text(stringResource(R.string.insights_regenerate))
                }
                if (insight != null) {
                    OutlinedButton(onClick = { onShare(insight.summaryText) }) {
                        Text(stringResource(R.string.insights_share))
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
    modifier: Modifier = Modifier,
) {
    Card(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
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
    val activeDays = cells.count { it.completed > 0 }
    val cd = stringResource(R.string.insights_matrix_summary, activeDays, cells.size)

    val noneColor = MaterialTheme.colorScheme.surfaceVariant
    val lowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val medColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    val highColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    val fullColor = MaterialTheme.colorScheme.primary

    Card(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = cd },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.insights_matrix_title), style = MaterialTheme.typography.titleMedium)

            if (cells.isNotEmpty()) {
                val cellSize = 14.dp
                val gap = 4.dp
                val columns = cells.chunked(7)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    Canvas(
                        modifier = Modifier
                            .width(((columns.size) * 18).dp)
                            .height((7 * 18).dp),
                    ) {
                        val px = cellSize.toPx()
                        val gapPx = gap.toPx()
                        val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.insights_matrix_less), style = MaterialTheme.typography.labelSmall)
                listOf(noneColor, lowColor, medColor, highColor, fullColor).forEach { color ->
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(color),
                    )
                }
                Text(stringResource(R.string.insights_matrix_more), style = MaterialTheme.typography.labelSmall)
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
    val primary = MaterialTheme.colorScheme.primary
    val trackBase = MaterialTheme.colorScheme.surfaceVariant

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.insights_adherence_title, rangeLabel),
                style = MaterialTheme.typography.titleMedium,
            )
            if (adherence.isEmpty()) {
                Text(
                    stringResource(R.string.insights_no_habits),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val topRings = adherence.take(3)
                    if (topRings.size == 1) {
                        PulseCompletionRing(
                            progress = overallRate,
                            centerText = "${(overallRate * 100).roundToInt()}%",
                            modifier = Modifier.size(112.dp),
                        )
                    } else {
                        Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.matchParentSize()) {
                                val strokePx = 7.dp.toPx()
                                val step = 11.dp.toPx()
                                topRings.forEachIndexed { idx, item ->
                                    val inset = strokePx / 2f + idx * step
                                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                    val topLeft = Offset(inset, inset)
                                    val ringColor = Color(item.habit.accentColor).takeIf { it.alpha > 0f } ?: primary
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
                            Text(
                                "${(overallRate * 100).roundToInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }

                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        adherence.forEach { item ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    item.habit.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${(item.rate * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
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
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.insights_correlation_title), style = MaterialTheme.typography.titleMedium)
            if (correlations.isEmpty()) {
                Text(
                    stringResource(R.string.insights_correlation_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val strongest = correlations
                    .filter { (it.excellentLift ?: 0.0) > 1.0 }
                    .maxByOrNull { it.excellentLift ?: 0.0 }
                strongest?.let { s ->
                    Text(
                        stringResource(
                            R.string.insights_correlation_lift,
                            s.habit.title,
                            s.excellentLift ?: 1.0,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    correlations.forEach { corr ->
                        val moodLabel = MoodScore.fromValue(corr.averageMood.roundToInt()).label()
                        Column(
                            modifier = Modifier.width(72.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                "${(corr.completionRate * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(96.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(trackColor),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((96f * corr.completionRate.coerceIn(0.05f, 1f)).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(barColor),
                                )
                            }
                            Text(
                                corr.habit.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                moodLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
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
