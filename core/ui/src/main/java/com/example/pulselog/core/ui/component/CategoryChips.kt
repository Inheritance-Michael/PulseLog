package com.example.pulselog.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseTheme

@Composable
fun CategoryChips(
    categories: List<HabitCategory>,
    selected: HabitCategory?,
    onSelect: (HabitCategory?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            PillFilterChip(
                text = "All Habits",
                selected = selected == null,
                onClick = { onSelect(null) },
            )
        }
        items(categories) { category ->
            PillFilterChip(
                text = category.label(),
                selected = selected == category,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun PillFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = PulseTheme.tokens
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) tokens.deepTeal else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else tokens.cardBorder,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
        )
    }
}
