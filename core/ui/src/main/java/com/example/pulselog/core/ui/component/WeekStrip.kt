package com.example.pulselog.core.ui.component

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.pulselog.core.model.insight.ConsistencyCell
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.insight.HeatLevel


@Suppress("ParamsComparedByRef")
@Composable
fun WeekStrip(
    cells: List<ConsistencyCell>,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        cells.forEach {
            cell ->
            val isSelected = cell.date == selected
            val dayName = cell.date.dayOfWeek.getDisplayName(TextStyle.SHORT, LocalLocale.current.platformLocale) // look this up
            Column(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent
                    )
                    .selectable(selected = isSelected, role = Role.Button) {
                        onSelect(cell.date)
                    }
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .semantics {
                        contentDescription =
                            "$dayName ${cell.date.dayOfMonth}, ${cell.completed} of ${cell.scheduled} done"
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    dayName.take(1),
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    cell.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Box(Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor(cell, today))
                )
            }
        }
    }
}

@Suppress("ParamsComparedByRef")
@Composable
private fun dotColor(
    cell: ConsistencyCell,
    today: LocalDate,
    modifier: Modifier = Modifier
): Color {
    return when{
        cell.date.isAfter(today) -> Color.Transparent
        cell.level == HeatLevel.NONE -> MaterialTheme.colorScheme.outline
        cell.level == HeatLevel.HIGH || cell.level == HeatLevel.FULL -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }
}