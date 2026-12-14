package com.example.pulselog.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes

@Suppress("ParamsComparedByRef")
@Composable
fun HabitCard(item: HabitWithProgress, onToggle: () -> Unit) {
    val habit = item.habit
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Accent is only a soft background tint; the icon stays onSurface, so contrast holds in both themes
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Color(habit.accentColor).copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(glyphOf(habit.iconKey).iconRes()), contentDescription = null)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
                )
                Text(
                    progressLabel(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledIconToggleButton(checked = item.isCompleted, onCheckedChange = { onToggle() }) {
                Icon(
                    painterResource(PulseIcons.Check),
                    contentDescription = if (item.isCompleted) "Mark ${habit.title} as not done" else "Mark ${habit.title} as done",
                )
            }
        }
    }
}

private fun progressLabel(item: HabitWithProgress): String = buildString {
    val goal = item.habit.goal
    if (goal.unit.isNotBlank()) append("${item.progress}/${goal.target} ${goal.unit}")
    if (item.streak.current > 0) {
        if (isNotEmpty()) append(" · ")
        append("${item.streak.current}d streak")
    }
}