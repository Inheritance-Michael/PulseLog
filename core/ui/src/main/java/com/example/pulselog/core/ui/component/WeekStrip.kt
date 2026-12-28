package com.example.pulselog.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.HeatLevel
import com.example.pulselog.core.ui.theme.PulseTheme
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun WeekStrip(
    cells: List<ConsistencyCell>,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
) {
    val tokens = PulseTheme.tokens
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        cells.forEach { cell ->
            val isSelected = cell.date == selected
            val dayName = cell.date.dayOfWeek.getDisplayName(TextStyle.SHORT, LocalLocale.current.platformLocale)
            val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
            val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            val mutedFg = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
            val border = if (isSelected) null else BorderStroke(1.dp, tokens.cardBorder)

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .selectable(selected = isSelected, role = Role.Button) { onSelect(cell.date) }
                    .defaultMinSize(minHeight = 64.dp)
                    .semantics {
                        contentDescription =
                            "$dayName ${cell.date.dayOfMonth}, ${cell.completed} of ${cell.scheduled} done"
                    },
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = border,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = dayName.take(if (isSelected) 2 else 1).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = mutedFg,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = cell.date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = fg,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) fg else dotColor(cell, today)),
                    )
                }
            }
        }
    }
}

@Composable
private fun dotColor(cell: ConsistencyCell, today: LocalDate): Color {
    val tokens = PulseTheme.tokens
    return when {
        cell.date.isAfter(today) -> Color.Transparent
        cell.level == HeatLevel.NONE -> tokens.cardBorder
        cell.level == HeatLevel.HIGH || cell.level == HeatLevel.FULL -> tokens.mint
        else -> tokens.amber
    }
}
