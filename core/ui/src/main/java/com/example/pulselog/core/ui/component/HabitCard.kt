package com.example.pulselog.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.R
import com.example.pulselog.core.ui.glyphOf
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.theme.PulseTheme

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
    val tokens = PulseTheme.tokens
    val accent = Color(habit.accentColor)

    PulseCard(
        modifier = modifier.fillMaxWidth(),
        onClick = if (onClick != null && !isReordering) onClick else null,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PulseIconBadge(
                    iconRes = glyphOf(habit.iconKey).iconRes(),
                    tint = accent,
                    containerColor = accent.copy(alpha = 0.16f),
                    size = 44.dp,
                    iconSize = 21.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isCompleted && !isReordering) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (item.isCompleted && !isReordering) TextDecoration.LineThrough else null,
                    )
                    val goal = habit.goal
                    val goalText = when {
                        goal.unit.isNotBlank() -> "${item.progress}/${goal.target} ${goal.unit}"
                        goal.target > 1 -> "${item.progress}/${goal.target}"
                        else -> ""
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (goalText.isNotEmpty()) {
                            Text(
                                text = goalText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.isCompleted) tokens.sky else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (item.streak.current > 0) {
                            if (goalText.isNotEmpty()) {
                                Text("•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                painter = painterResource(PulseIcons.Streak),
                                contentDescription = null,
                                tint = tokens.amber,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${item.streak.current}d streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.amber,
                            )
                        }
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
                    val cd = if (item.isCompleted) {
                        stringResource(R.string.habit_mark_not_done_cd, habit.title)
                    } else {
                        stringResource(R.string.habit_mark_done_cd, habit.title)
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Checkbox, onClick = onToggle)
                            .semantics { contentDescription = cd },
                        shape = CircleShape,
                        color = Color.Transparent,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = if (item.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent,
                                border = if (item.isCompleted) null else BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                if (item.isCompleted) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(PulseIcons.Check),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isReordering && habit.goal.target > 1 && onSetProgress != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = tokens.recessedSurface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            IconButton(
                                onClick = { onSetProgress((item.progress - 1).coerceAtLeast(0)) },
                                enabled = item.progress > 0,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    painter = painterResource(PulseIcons.Remove),
                                    contentDescription = stringResource(R.string.habit_decrease_cd, habit.title),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "${item.progress}/${habit.goal.target}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                            IconButton(
                                onClick = { onSetProgress((item.progress + 1).coerceAtMost(habit.goal.target)) },
                                enabled = item.progress < habit.goal.target,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    painter = painterResource(PulseIcons.Add),
                                    contentDescription = stringResource(R.string.habit_increase_cd, habit.title),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
