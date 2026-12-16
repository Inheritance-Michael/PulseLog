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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.R
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes

@Suppress("ParamsComparedByRef")
@Composable
fun HabitCard(
    item: HabitWithProgress,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onSetProgress: ((Int) -> Unit)? = null,
    isReordering: Boolean = false,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
) {
    val habit = item.habit
    val cardContent: @Composable () -> Unit = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(habit.accentColor).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(glyphOf(habit.iconKey).iconRes()),
                        contentDescription = null,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (item.isCompleted && !isReordering) TextDecoration.LineThrough else null,
                    )
                    val subtitle = progressLabel(item)
                    if (subtitle.isNotEmpty()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (isReordering) {
                    Row {
                        IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                            Icon(
                                painter = painterResource(PulseIcons.ArrowUp),
                                contentDescription = stringResource(R.string.habit_move_up_cd, habit.title),
                            )
                        }
                        IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                            Icon(
                                painter = painterResource(PulseIcons.ArrowDown),
                                contentDescription = stringResource(R.string.habit_move_down_cd, habit.title),
                            )
                        }
                    }
                } else {
                    FilledIconToggleButton(
                        checked = item.isCompleted,
                        onCheckedChange = { onToggle() },
                    ) {
                        Icon(
                            painterResource(PulseIcons.Check),
                            contentDescription = if (item.isCompleted) {
                                stringResource(R.string.habit_mark_not_done_cd, habit.title)
                            } else {
                                stringResource(R.string.habit_mark_done_cd, habit.title)
                            },
                        )
                    }
                }
            }
            if (!isReordering && habit.goal.target > 1 && onSetProgress != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(
                        onClick = { onSetProgress((item.progress - 1).coerceAtLeast(0)) },
                        enabled = item.progress > 0,
                    ) {
                        Icon(
                            painter = painterResource(PulseIcons.Remove),
                            contentDescription = stringResource(R.string.habit_decrease_cd, habit.title),
                        )
                    }
                    Text(
                        text = if (habit.goal.unit.isNotBlank()) {
                            "${item.progress} / ${habit.goal.target} ${habit.goal.unit}"
                        } else {
                            "${item.progress} / ${habit.goal.target}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    IconButton(
                        onClick = { onSetProgress((item.progress + 1).coerceAtMost(habit.goal.target)) },
                        enabled = item.progress < habit.goal.target,
                    ) {
                        Icon(
                            painter = painterResource(PulseIcons.Add),
                            contentDescription = stringResource(R.string.habit_increase_cd, habit.title),
                        )
                    }
                }
            }
        }
    }

    if (onClick != null && !isReordering) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth()) { cardContent() }
    } else {
        Card(modifier = modifier.fillMaxWidth()) { cardContent() }
    }
}

private fun progressLabel(item: HabitWithProgress): String = buildString {
    val goal = item.habit.goal
    if (goal.unit.isNotBlank()) append("${item.progress}/${goal.target} ${goal.unit}")
    else if (goal.target > 1) append("${item.progress}/${goal.target}")
    if (item.streak.current > 0) {
        if (isNotEmpty()) append(" · ")
        append("${item.streak.current}d streak")
    }
}
