package com.example.pulselog.feature.dashboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.HabitCategory
import com.example.pulselog.core.model.WeeklyInsight
import com.example.pulselog.core.ui.component.PulseCompletionRing
import com.example.pulselog.core.ui.component.PulseLogButton
import com.example.pulselog.core.ui.theme.PulseBlue
import com.example.pulselog.core.ui.theme.PulseCoral
import com.example.pulselog.core.ui.theme.PulsePurple
import com.example.pulselog.core.ui.theme.PulseSuccess
import com.example.pulselog.core.ui.theme.PulseTeal
import com.example.pulselog.core.ui.theme.PulseWarning
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
internal fun DashboardHeader(
    userName: String,
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val greeting = remember(userName) {
        val base = when (LocalTime.now().hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        if (userName.isNotBlank()) "$base, $userName" else base
    }

    val formattedDate = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        val isAllComplete = totalCount > 0 && completedCount >= totalCount
        val badgeColor by animateColorAsState(
            targetValue = if (isAllComplete) PulseSuccess else MaterialTheme.colorScheme.primary,
            animationSpec = tween(300),
            label = "HeaderBadgeColor"
        )

        Surface(
            shape = CircleShape,
            color = badgeColor.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.24f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Text(
                    text = if (totalCount > 0) "$completedCount/$totalCount" else "PulseLog",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = badgeColor
                )
            }
        }
    }
}

@Composable
internal fun DailyProgressCard(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = if (totalCount > 0) {
        (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "DailyProgressAnimation"
    )

    val isAllDone = totalCount > 0 && completedCount >= totalCount
    val accentColor by animateColorAsState(
        targetValue = if (isAllDone) PulseSuccess else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 350),
        label = "ProgressAccentColor"
    )

    val headlineText = when {
        totalCount == 0 -> "Ready to begin"
        isAllDone -> "All habits complete!"
        targetProgress >= 0.5f -> "Great momentum"
        completedCount > 0 -> "Off to a steady start"
        else -> "Today's rhythm awaits"
    }

    val subtitleText = when {
        totalCount == 0 -> "Add your first daily habit to start building consistency."
        isAllDone -> "Every habit checked off for today. Take a moment to reflect."
        else -> "$completedCount of $totalCount habits completed today"
    }

    val remainingCount = (totalCount - completedCount).coerceAtLeast(0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
        tonalElevation = 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TODAY'S PROGRESS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        ),
                        color = accentColor
                    )

                    Text(
                        text = headlineText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                    )

                    if (totalCount > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = if (isAllDone) {
                                    "100% completed"
                                } else {
                                    "$remainingCount ${if (remainingCount == 1) "habit" else "habits"} left"
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = accentColor
                            )
                        }
                    }
                }

                PulseCompletionRing(
                    progress = animatedProgress,
                    modifier = Modifier.size(84.dp),
                    strokeWidth = 8.dp,
                    progressColor = accentColor,
                    trackColor = accentColor.copy(alpha = 0.15f),
                    centerText = "${(animatedProgress * 100).roundToInt()}%"
                )
            }
        }
    }
}

@Composable
internal fun StreakStatsRow(
    currentStreak: Int,
    longestStreak: Int,
    streakSummary: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StreakStatCard(
            title = "Current Streak",
            days = currentStreak,
            subtitle = streakSummary.ifBlank {
                if (currentStreak > 0) "Keep the chain alive" else "Start your streak today"
            },
            icon = DashboardIcons.Flame,
            accentColor = PulseCoral,
            modifier = Modifier.weight(1f)
        )

        StreakStatCard(
            title = "Longest Streak",
            days = longestStreak,
            subtitle = if (longestStreak > 0) "Personal best" else "No record yet",
            icon = DashboardIcons.Trophy,
            accentColor = PulseTeal,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StreakStatCard(
    title: String,
    days: Int,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append(days.toString())
                    }
                    withStyle(
                        SpanStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    ) {
                        append(if (days == 1) " day" else " days")
                    }
                },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFeatureSettings = "tnum"
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun WeeklyReflectionCard(
    weeklyInsight: WeeklyInsight?,
    onNavigateToInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aiAccent = PulsePurple

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onNavigateToInsights),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, aiAccent.copy(alpha = 0.22f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            aiAccent.copy(alpha = 0.09f),
                            PulseBlue.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(15.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(aiAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = DashboardIcons.Sparkles,
                                contentDescription = null,
                                tint = aiAccent,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Weekly AI Reflection",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (weeklyInsight != null) {
                                val rangeText = remember(weeklyInsight.startDate, weeklyInsight.endDate) {
                                    val fmt = DateTimeFormatter.ofPattern("MMM d")
                                    "${weeklyInsight.startDate.format(fmt)} – ${weeklyInsight.endDate.format(fmt)}"
                                }
                                Text(
                                    text = rangeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = aiAccent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = when {
                                weeklyInsight == null -> "Offline AI"
                                weeklyInsight.generatedByAi -> "On-device AI"
                                else -> "Summary"
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = aiAccent
                        )
                    }
                }

                if (weeklyInsight != null) {
                    Text(
                        text = weeklyInsight.summaryText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (weeklyInsight.motivationalQuote.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(aiAccent.copy(alpha = 0.65f))
                            )
                            Text(
                                text = "“${weeklyInsight.motivationalQuote}”",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!weeklyInsight.topHabitName.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                            ) {
                                Text(
                                    text = "Top: ${weeklyInsight.topHabitName}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Read insights",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = aiAccent
                            )
                            Icon(
                                imageVector = DashboardIcons.ChevronRight,
                                contentDescription = null,
                                tint = aiAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Your weekly summary is generated privately on-device from your habit check-ins and micro-journal notes.",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore insights",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = aiAccent
                        )
                        Icon(
                            imageVector = DashboardIcons.ChevronRight,
                            contentDescription = null,
                            tint = aiAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TodayHabitsHeader(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Today's Habits",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        if (totalCount > 0) {
            Text(
                text = "$completedCount of $totalCount done",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
internal fun HabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = remember(habit.colorHex, habit.category) {
        resolveHabitColor(habit)
    }

    val containerColor by animateColorAsState(
        targetValue = if (habit.isCompletedToday) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(250),
        label = "HabitCardContainer"
    )

    val borderColor by animateColorAsState(
        targetValue = if (habit.isCompletedToday) {
            categoryColor.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        },
        animationSpec = tween(250),
        label = "HabitCardBorder"
    )

    val checkScale by animateFloatAsState(
        targetValue = if (habit.isCompletedToday) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "CheckButtonScale"
    )

    val checkBgColor by animateColorAsState(
        targetValue = if (habit.isCompletedToday) categoryColor else Color.Transparent,
        animationSpec = tween(220),
        label = "CheckBgColor"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                role = Role.Checkbox,
                onClickLabel = if (habit.isCompletedToday) {
                    "Mark ${habit.title} incomplete"
                } else {
                    "Check in ${habit.title}"
                },
                onClick = onToggle
            ),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Category Icon Badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(categoryColor.copy(alpha = if (habit.isCompletedToday) 0.10f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = DashboardIcons.forCategory(habit.category),
                    contentDescription = categoryDisplayName(habit.category),
                    tint = categoryColor.copy(alpha = if (habit.isCompletedToday) 0.75f else 1f),
                    modifier = Modifier.size(22.dp)
                )
            }

            // Habit Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (habit.isCompletedToday) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(
                        alpha = if (habit.isCompletedToday) 0.55f else 1f
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (habit.description.isNotBlank()) {
                    Text(
                        text = habit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(
                            alpha = if (habit.isCompletedToday) 0.45f else 0.65f
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(categoryColor)
                        )
                        Text(
                            text = categoryDisplayName(habit.category),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    if (habit.currentStreak > 0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PulseCoral.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = DashboardIcons.Flame,
                                    contentDescription = null,
                                    tint = PulseCoral,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${habit.currentStreak}d",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = PulseCoral
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Check-In Button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Checkbox,
                        onClick = onToggle
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .scale(checkScale)
                        .clip(CircleShape)
                        .background(checkBgColor)
                        .then(
                            if (!habit.isCompletedToday) {
                                Modifier.border(
                                    width = 1.8.dp,
                                    color = categoryColor.copy(alpha = 0.55f),
                                    shape = CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = habit.isCompletedToday,
                        transitionSpec = {
                            (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                                (scaleOut() + fadeOut())
                        },
                        label = "CheckmarkAnimation"
                    ) { completed ->
                        if (completed) {
                            Icon(
                                imageVector = DashboardIcons.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor.copy(alpha = 0.3f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EmptyHabitsCard(
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = DashboardIcons.Mindfulness,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = "Start your daily rhythm",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Create a simple daily habit to track your progress, build streaks, and unlock weekly insights.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            PulseLogButton(
                text = "Add First Habit",
                onClick = onAddHabitClick
            )
        }
    }
}

@Composable
internal fun DashboardBottomBar(
    onNavigateToJournal: () -> Unit,
    onNavigateToInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f)
            )

            NavigationBarItem(
                selected = true,
                onClick = {},
                icon = {
                    Icon(
                        imageVector = DashboardIcons.DashboardFilled,
                        contentDescription = "Dashboard",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                colors = itemColors
            )

            NavigationBarItem(
                selected = false,
                onClick = onNavigateToJournal,
                icon = {
                    Icon(
                        imageVector = DashboardIcons.JournalOutlined,
                        contentDescription = "Journal",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = "Journal",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = itemColors
            )

            NavigationBarItem(
                selected = false,
                onClick = onNavigateToInsights,
                icon = {
                    Icon(
                        imageVector = DashboardIcons.InsightsOutlined,
                        contentDescription = "Insights",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = "Insights",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = itemColors
            )
        }
    }
}

private fun resolveHabitColor(habit: Habit): Color {
    val defaultHex = "#4285F4"
    if (habit.colorHex.isNotBlank() && !habit.colorHex.equals(defaultHex, ignoreCase = true)) {
        val parsed = runCatching { Color(android.graphics.Color.parseColor(habit.colorHex)) }.getOrNull()
        if (parsed != null) return parsed
    }
    return when (habit.category) {
        HabitCategory.HEALTH -> PulseCoral
        HabitCategory.MINDFULNESS -> PulseTeal
        HabitCategory.PRODUCTIVITY -> PulseBlue
        HabitCategory.FITNESS -> PulseSuccess
        HabitCategory.LEARNING -> PulsePurple
        HabitCategory.OTHER -> PulseWarning
    }
}

private fun categoryDisplayName(category: HabitCategory): String = when (category) {
    HabitCategory.HEALTH -> "Health"
    HabitCategory.MINDFULNESS -> "Mindfulness"
    HabitCategory.PRODUCTIVITY -> "Productivity"
    HabitCategory.FITNESS -> "Fitness"
    HabitCategory.LEARNING -> "Learning"
    HabitCategory.OTHER -> "Other"
}
